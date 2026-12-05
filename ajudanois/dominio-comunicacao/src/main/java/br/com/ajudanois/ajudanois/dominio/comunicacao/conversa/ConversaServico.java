package br.com.ajudanois.ajudanois.dominio.comunicacao.conversa;

import java.util.Objects;
import java.util.Optional;

import org.apache.commons.lang3.Validate;

import br.com.ajudanois.ajudanois.dominio.Autorizacao;
import br.com.ajudanois.ajudanois.dominio.Email;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.Sala;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.SalaIdentificador;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.SituacaoSala;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.spi.ISalaRepositorio;
import br.com.ajudanois.ajudanois.dominio.comunicacao.conversa.spi.IConversaRepositorio;
import br.com.ajudanois.ajudanois.dominio.comunicacao.conversa.spi.IPostagensDoMural;
import dev.sauloaraujo.d5.framework.dominio.impl.AgregadoServicoAbstrato;
import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;

/**
 * Regras das conversas da F07: quem abre cada canal e o que cada pessoa pode fazer nele. O acesso
 * ao chat e aos comentários vem da sala (F04): participar dela, e a situação dela (RN012, RN013).
 */
public final class ConversaServico
		extends AgregadoServicoAbstrato<ConversaIdentificador, Conversa, ConversaAutorizacoes> {
	public static final String IDENTIFICADOR_INEXISTENTE_MODELO = "Não existe conversa com o identificador %s";
	public static final String IDENTIFICADOR_EXISTENTE_MODELO = "Já existe uma conversa com o identificador %s";
	public static final String SALA_INEXISTENTE_MODELO = "Não existe sala com o identificador %s";
	public static final String SEM_SALA_EM_COMUM = "Vocês precisam participar de uma mesma sala ativa para conversar";
	public static final String NAO_PARTICIPA_DA_SALA = "Você não participa desta sala";
	public static final String SALA_EXCLUIDA = "A sala foi excluída";
	public static final String CONVERSA_EXISTENTE = "Esta conversa já existe";
	public static final String INCLUSAO_INDEVIDA = "Você só abre conversas de que participa";
	public static final String POSTAGEM_INEXISTENTE = "A postagem não existe nesta sala";
	public static final String POSTAGEM_NAO_VISIVEL = "Só comenta quem pode ver a postagem";

	private final IConversaRepositorio repositorio;
	private final ISalaRepositorio salaRepositorio;
	private final IPostagensDoMural postagens;

	public ConversaServico(ISegurancaServico segurancaServico, IConversaRepositorio repositorio,
			ISalaRepositorio salaRepositorio, IPostagensDoMural postagens) {
		super(segurancaServico, repositorio, IDENTIFICADOR_EXISTENTE_MODELO, IDENTIFICADOR_INEXISTENTE_MODELO);
		this.repositorio = Objects.requireNonNull(repositorio);
		this.salaRepositorio = Objects.requireNonNull(salaRepositorio);
		this.postagens = Objects.requireNonNull(postagens);
	}

	private boolean possui(Autorizacao autorizacao) {
		return getSegurancaServico().possuiAutorizacao(autorizacao.name());
	}

	private boolean logado() {
		return possui(Autorizacao.COORDENADOR) || possui(Autorizacao.PROFESSOR) || possui(Autorizacao.ALUNO);
	}

	private Email usuario() {
		return new Email(getSegurancaServico().getUsuario());
	}

	/**
	 * RN002, RN004, RN011, RN012 e RN013. Na individual: lê quem está nela e escreve enquanto as duas
	 * pessoas tiverem uma sala ativa em comum. No chat e nos comentários: lê quem participa da sala (e
	 * o coordenador, para moderar), escreve quem participa da sala ativa, modera o professor da sala
	 * e o coordenador; na sala excluída ninguém entra.
	 */
	public AcessoConversa acesso(Conversa conversa) {
		Objects.requireNonNull(conversa);
		var eu = usuario();
		if (conversa.individual()) {
			if (!conversa.envolve(eu)) {
				return AcessoConversa.NENHUM;
			}
			return new AcessoConversa(true, repositorio.compartilhamSalaAtiva(eu, conversa.outraPessoa(eu)), false);
		}
		var identificadorSala = conversa.getSala().orElseThrow();
		if (!salaRepositorio.existePorIdentificador(identificadorSala)) {
			return AcessoConversa.NENHUM;
		}
		var sala = salaRepositorio.buscarPorIdentificador(identificadorSala);
		if (sala.getSituacao() == SituacaoSala.EXCLUIDA) {
			return AcessoConversa.NENHUM;
		}
		var coordenador = possui(Autorizacao.COORDENADOR);
		var participa = sala.participa(eu);
		if (!participa && !coordenador) {
			return AcessoConversa.NENHUM;
		}
		// RN003: nos comentários, só entra quem pode ver a postagem, que precisa continuar na sala.
		var postagem = conversa.getPostagem();
		if (postagem.isPresent() && !postagemVisivel(sala, postagem.get())) {
			return AcessoConversa.NENHUM;
		}
		var ativa = sala.getSituacao() == SituacaoSala.ATIVA;
		var moderador = coordenador || (possui(Autorizacao.PROFESSOR) && sala.ehProfessor(eu));
		return new AcessoConversa(true, participa && ativa, moderador && ativa);
	}

	@Override
	public ConversaAutorizacoes criarAutorizacoes(Optional<ConversaIdentificador> identificador) {
		Objects.requireNonNull(identificador);
		var logado = logado();
		var conversa = identificador.filter(repositorio::existePorIdentificador)
				.map(repositorio::buscarPorIdentificador);
		if (conversa.isEmpty()) {
			// Sem conversa: vale estar logado; a existência é conferida depois, com a mensagem própria.
			return new ConversaAutorizacoes(logado, logado, false, false);
		}
		var acesso = acesso(conversa.get());
		return new ConversaAutorizacoes(logado, acesso.ler(), acesso.escrever(), acesso.moderar());
	}

	/** Sala existente, não excluída, de que quem está logado participa (ou é coordenador). */
	private Sala validarSala(SalaIdentificador identificador) {
		validarExistencia(salaRepositorio::existePorIdentificador, identificador, SALA_INEXISTENTE_MODELO);
		var sala = salaRepositorio.buscarPorIdentificador(identificador);
		Validate.validState(sala.getSituacao() != SituacaoSala.EXCLUIDA, SALA_EXCLUIDA);
		Validate.validState(sala.participa(usuario()) || possui(Autorizacao.COORDENADOR), NAO_PARTICIPA_DA_SALA);
		return sala;
	}

	/**
	 * RN003: os comentários são de uma postagem que existe na sala e que quem está logado pode ver. Num
	 * comunicado para alunos específicos (F06, RN006), comentam só esses alunos e a equipe da sala.
	 */
	private void validarPostagem(Sala sala, PostagemReferencia referencia) {
		var postagem = postagens.buscar(referencia);
		Validate.validState(postagem.filter(achada -> achada.sala().equals(sala.getIdentificador().orElseThrow()))
				.isPresent(), POSTAGEM_INEXISTENTE);
		Validate.validState(postagemVisivel(sala, referencia), POSTAGEM_NAO_VISIVEL);
	}

	private boolean postagemVisivel(Sala sala, PostagemReferencia referencia) {
		var eu = usuario();
		return postagens.buscar(referencia)
				.filter(postagem -> postagem.sala().equals(sala.getIdentificador().orElseThrow()))
				.filter(postagem -> possui(Autorizacao.COORDENADOR) || !sala.ehAluno(eu) || postagem.visivelPara(eu))
				.isPresent();
	}

	/** Toda conversa nova passa por aqui, inclusive a do incluir padrão do D5. */
	@Override
	protected void validarInclusao(Conversa agregado) {
		Objects.requireNonNull(agregado);
		var eu = usuario();
		switch (agregado.getTipo()) {
		case INDIVIDUAL -> {
			Validate.isTrue(agregado.envolve(eu), INCLUSAO_INDEVIDA);
			var outra = agregado.outraPessoa(eu);
			Validate.validState(!repositorio.existeIndividual(eu, outra), CONVERSA_EXISTENTE);
			Validate.validState(repositorio.compartilhamSalaAtiva(eu, outra), SEM_SALA_EM_COMUM);
		}
		case CHAT_DA_SALA -> {
			var sala = agregado.getSala().orElseThrow();
			validarSala(sala);
			Validate.validState(!repositorio.existeChatDaSala(sala), CONVERSA_EXISTENTE);
		}
		case COMENTARIOS -> {
			validarPostagem(validarSala(agregado.getSala().orElseThrow()), agregado.getPostagem().orElseThrow());
			Validate.validState(!repositorio.existeComentarios(agregado.getPostagem().orElseThrow()),
					CONVERSA_EXISTENTE);
		}
		}
	}

	/**
	 * RN001 e RN002: abre a conversa com a pessoa clicada. Se o par já conversou, é a mesma conversa,
	 * mesmo que agora esteja somente para leitura; senão, nasce uma nova, se tiverem uma sala ativa em
	 * comum.
	 */
	public Conversa iniciarIndividual(Email pessoa) {
		Objects.requireNonNull(pessoa);
		var eu = usuario();
		Validate.isTrue(!pessoa.equals(eu), Conversa.CONSIGO_MESMO);
		if (repositorio.existeIndividual(eu, pessoa)) {
			var conversa = repositorio.buscarIndividual(eu, pessoa);
			return buscar(conversa.getIdentificador().orElseThrow());
		}
		return incluir(Conversa.individual(eu, pessoa));
	}

	/** RN004: o chat da sala, criado na primeira vez que alguém o abre. */
	public Conversa abrirChatDaSala(SalaIdentificador sala) {
		Objects.requireNonNull(sala);
		validarSala(sala);
		if (repositorio.existeChatDaSala(sala)) {
			return buscar(repositorio.buscarChatDaSala(sala).getIdentificador().orElseThrow());
		}
		return incluir(Conversa.chatDaSala(sala));
	}

	/** RN003: os comentários da postagem, criados na primeira vez que alguém os abre. */
	public Conversa abrirComentarios(SalaIdentificador sala, PostagemReferencia postagem) {
		Objects.requireNonNull(sala);
		Objects.requireNonNull(postagem);
		validarPostagem(validarSala(sala), postagem);
		if (repositorio.existeComentarios(postagem)) {
			return buscar(repositorio.buscarComentarios(postagem).getIdentificador().orElseThrow());
		}
		return incluir(Conversa.comentarios(sala, postagem));
	}
}
