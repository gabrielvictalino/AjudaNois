package br.com.ajudanois.ajudanois.dominio.sala.postagem;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.Objects;
import java.util.Optional;

import org.apache.commons.lang3.Validate;

import br.com.ajudanois.ajudanois.dominio.Autorizacao;
import br.com.ajudanois.ajudanois.dominio.Email;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.Sala;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.SalaIdentificador;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.SituacaoSala;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.spi.ISalaRepositorio;
import br.com.ajudanois.ajudanois.dominio.evento.IPublicadorEventos;
import br.com.ajudanois.ajudanois.dominio.sala.postagem.spi.IPostagemRepositorio;
import br.com.ajudanois.ajudanois.dominio.sala.tipopostagem.TipoPostagemSistema;
import br.com.ajudanois.ajudanois.dominio.sala.tipopostagem.spi.ITipoPostagemRepositorio;
import dev.sauloaraujo.d5.framework.dominio.impl.AgregadoServicoAbstrato;
import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;
import dev.sauloaraujo.d5.framework.dominio.spi.NaoAutorizadoExcecao;

/** Regras da F06 - Publicação de postagens. */
public final class PostagemServico
		extends AgregadoServicoAbstrato<PostagemIdentificador, Postagem, PostagemAutorizacoes> {
	public static final String IDENTIFICADOR_INEXISTENTE_MODELO = "Não existe postagem com o identificador %s";
	public static final String IDENTIFICADOR_EXISTENTE_MODELO = "Já existe uma postagem com o identificador %s";
	public static final String SALA_INEXISTENTE_MODELO = "Não existe sala com o identificador %s";
	public static final String TIPO_INEXISTENTE_MODELO = "Não existe tipo de postagem com o identificador %s";
	public static final String SOMENTE_EQUIPE = "Somente coordenadores, professores e monitores da sala publicam no mural";
	public static final String TIPO_INATIVO_MODELO = "O tipo de postagem %s está desativado: escolha um tipo ativo";
	public static final String MODELO_INDEVIDO = "Os campos da postagem não são os do tipo escolhido";
	public static final String ATIVIDADE_RESERVADA = "A atividade é publicada pela página de atividades da sala";
	public static final String CHAMADA_RESERVADA = "A chamada é publicada pela página de presença da sala";
	public static final String AVALIACAO_RESERVADA = "A avaliação é publicada pela página de avaliações da sala";
	public static final String NAO_E_ALUNO_MODELO = "%s não é aluno da sala";
	public static final String IMUTAVEIS = "O tipo, a sala e o autor da postagem não mudam na edição";
	public static final String FIXACAO_INDEVIDA = "Para fixar ou desafixar o comunicado, use as ações próprias";
	public static final String SEM_ACESSO_MURAL = "Somente os participantes da sala veem o mural";

	private final IPostagemRepositorio repositorio;
	private final ISalaRepositorio salaRepositorio;
	private final ITipoPostagemRepositorio tipoRepositorio;
	private final IPublicadorEventos publicador;

	public PostagemServico(ISegurancaServico segurancaServico, IPostagemRepositorio repositorio,
			ISalaRepositorio salaRepositorio, ITipoPostagemRepositorio tipoRepositorio,
			IPublicadorEventos publicador) {
		super(segurancaServico, repositorio, IDENTIFICADOR_EXISTENTE_MODELO, IDENTIFICADOR_INEXISTENTE_MODELO);
		this.repositorio = Objects.requireNonNull(repositorio);
		this.salaRepositorio = Objects.requireNonNull(salaRepositorio);
		this.tipoRepositorio = Objects.requireNonNull(tipoRepositorio);
		this.publicador = Objects.requireNonNull(publicador);
	}

	private boolean possui(Autorizacao autorizacao) {
		return getSegurancaServico().possuiAutorizacao(autorizacao.name());
	}

	private Email usuario() {
		return new Email(getSegurancaServico().getUsuario());
	}

	private static LocalDateTime agora() {
		return LocalDateTime.now();
	}

	/** Professores e monitores da sala, e o coordenador em qualquer sala (RN001). */
	private boolean equipe(Sala sala, Email pessoa) {
		return possui(Autorizacao.COORDENADOR) || sala.ehProfessor(pessoa) || sala.getMonitores().contains(pessoa);
	}

	/** RN001, RN005, RN006 e RN010 a RN013. */
	@Override
	public PostagemAutorizacoes criarAutorizacoes(Optional<PostagemIdentificador> identificador) {
		Objects.requireNonNull(identificador);
		var coordenador = possui(Autorizacao.COORDENADOR);
		// O aluno pode ser monitor de alguma sala: a sala é conferida na publicação.
		var publica = coordenador || possui(Autorizacao.PROFESSOR) || possui(Autorizacao.ALUNO);

		var postagem = identificador.filter(repositorio::existePorIdentificador)
				.map(repositorio::buscarPorIdentificador);
		if (postagem.isEmpty()) {
			// Sem postagem: vale o papel; a existência é conferida depois, com a mensagem própria.
			return new PostagemAutorizacoes(publica, true, publica, publica, publica, publica, publica, false);
		}

		var atual = postagem.get();
		var sala = salaRepositorio.buscarPorIdentificador(atual.getSala());
		var eu = usuario();
		var situacao = sala.getSituacao();
		var ativa = situacao == SituacaoSala.ATIVA;
		var naoExcluida = situacao != SituacaoSala.EXCLUIDA;
		var daEquipe = equipe(sala, eu);
		var autor = atual.getAutor().equals(eu);
		var gerencia = coordenador || sala.ehProfessor(eu);
		var comunicado = atual.ehComunicado();

		var buscar = coordenador || naoExcluida && sala.participa(eu) && (daEquipe || atual.visivelPara(eu));
		var alterar = ativa && autor && daEquipe;
		var excluir = ativa && (autor && daEquipe || gerencia);
		var fixa = ativa && comunicado && (autor && daEquipe || gerencia);
		var marcar = naoExcluida && comunicado && sala.ehAluno(eu) && atual.visivelPara(eu) && !atual.lidoPor(eu);
		var verLeituras = comunicado && (autor || gerencia);
		return new PostagemAutorizacoes(publica, buscar, alterar, excluir, fixa && !atual.fixada(),
				fixa && atual.fixada(), marcar, verLeituras);
	}

	/**
	 * RN013: quem vê o mural da sala. Responde se quem está logado é da equipe da sala, que vê também
	 * os comunicados enviados a outros alunos (RN005).
	 */
	public boolean validarLeituraMural(SalaIdentificador identificador) {
		Objects.requireNonNull(identificador);
		validarExistencia(salaRepositorio::existePorIdentificador, identificador, SALA_INEXISTENTE_MODELO);
		var sala = salaRepositorio.buscarPorIdentificador(identificador);
		var eu = usuario();
		if (possui(Autorizacao.COORDENADOR)) {
			return true;
		}
		if (sala.getSituacao() == SituacaoSala.EXCLUIDA || !sala.participa(eu)) {
			throw new NaoAutorizadoExcecao(SEM_ACESSO_MURAL);
		}
		return equipe(sala, eu);
	}

	/** A postagem é publicada agora, por quem está logado (RN001), e avisa quem precisa saber. */
	@Override
	public Postagem incluir(Postagem agregado) {
		Objects.requireNonNull(agregado);
		var publicada = super.incluir(agregado.publicadaPor(usuario(), agora()));
		var identificador = publicada.getIdentificador().orElseThrow();
		publicador.publicar(new PostagemPublicada(identificador, publicada.getSala()));
		if (publicada.ehComunicado()) {
			avisarDestinatarios(publicada, identificador);
		}
		return publicada;
	}

	/** RN005 e EX01: o comunicado vai por e-mail aos alunos destinatários. */
	private void avisarDestinatarios(Postagem comunicado, PostagemIdentificador identificador) {
		var sala = salaRepositorio.buscarPorIdentificador(comunicado.getSala());
		var escolhidos = comunicado.destinatariosEscolhidos();
		var destinatarios = (escolhidos.isEmpty() ? sala.getAlunos() : escolhidos).stream()
				.sorted(Comparator.comparing(Email::toString)).toList();
		if (!destinatarios.isEmpty()) {
			var dados = comunicado.getComunicado().orElseThrow();
			publicador.publicar(new ComunicadoPublicado(identificador, sala.getNome(), comunicado.getTitulo(),
					comunicado.getTexto().orElseThrow(), dados.urgente(), destinatarios));
		}
	}

	/** RN011: a edição registra o momento e zera as leituras do comunicado. */
	@Override
	public void alterar(Postagem agregado) {
		Objects.requireNonNull(agregado);
		super.alterar(agregado.editada(agora()));
	}

	@Override
	protected void validarInclusao(Postagem agregado) {
		Objects.requireNonNull(agregado);
		validarExistencia(salaRepositorio::existePorIdentificador, agregado.getSala(), SALA_INEXISTENTE_MODELO);
		var sala = salaRepositorio.buscarPorIdentificador(agregado.getSala());
		// RN001: só a equipe da sala publica, e só em sala ativa.
		Validate.validState(equipe(sala, agregado.getAutor()), SOMENTE_EQUIPE);
		Validate.validState(sala.getSituacao() != SituacaoSala.EXCLUIDA, Sala.SALA_EXCLUIDA);
		Validate.validState(sala.getSituacao() == SituacaoSala.ATIVA, Sala.SOMENTE_LEITURA);

		// RN002: um tipo ativo, com os campos dele; atividade, chamada e avaliação não vêm pelo mural.
		validarExistencia(tipoRepositorio::existePorIdentificador, agregado.getTipo(), TIPO_INEXISTENTE_MODELO);
		var tipo = tipoRepositorio.buscarPorIdentificador(agregado.getTipo());
		Validate.validState(tipo.isAtivo(), TIPO_INATIVO_MODELO, tipo.getNome());
		Validate.isTrue(agregado.getModelo() == tipo.getSistema().orElse(TipoPostagemSistema.EXTRA), MODELO_INDEVIDO);
		switch (agregado.getModelo()) {
		case ATIVIDADE -> throw new IllegalStateException(ATIVIDADE_RESERVADA);
		case CHAMADA -> throw new IllegalStateException(CHAMADA_RESERVADA);
		case AVALIACAO -> throw new IllegalStateException(AVALIACAO_RESERVADA);
		default -> {
		}
		}
	}

	@Override
	protected void validarAlteracao(Postagem agregado) {
		Objects.requireNonNull(agregado);
		var atual = repositorio.buscarPorIdentificador(agregado.getIdentificador().orElseThrow());
		// RN011: o tipo, a sala, o autor e a publicação não mudam.
		var mesmos = agregado.getTipo().equals(atual.getTipo()) && agregado.getSala().equals(atual.getSala())
				&& agregado.getAutor().equals(atual.getAutor()) && agregado.getModelo() == atual.getModelo()
				&& agregado.getPublicadaEm().equals(atual.getPublicadaEm());
		Validate.isTrue(mesmos, IMUTAVEIS);
		Validate.isTrue(agregado.fixada() == atual.fixada(), FIXACAO_INDEVIDA);
	}

	/** RN005: os destinatários escolhidos são alunos da sala. */
	@Override
	protected void validarInclusaoAlteracao(Postagem agregado) {
		Objects.requireNonNull(agregado);
		var sala = salaRepositorio.buscarPorIdentificador(agregado.getSala());
		for (var destinatario : agregado.destinatariosEscolhidos()) {
			Validate.validState(sala.ehAluno(destinatario), NAO_E_ALUNO_MODELO, destinatario);
		}
	}

	/** RN010. */
	public void fixar(PostagemIdentificador identificador) {
		Objects.requireNonNull(identificador);
		validarAutorizacao(Optional.of(identificador), PostagemAutorizacoes::getFixar);
		validarExistencia(identificador);
		repositorio.alterar(repositorio.buscarPorIdentificador(identificador).fixar());
	}

	/** RN010. */
	public void desafixar(PostagemIdentificador identificador) {
		Objects.requireNonNull(identificador);
		validarAutorizacao(Optional.of(identificador), PostagemAutorizacoes::getDesafixar);
		validarExistencia(identificador);
		repositorio.alterar(repositorio.buscarPorIdentificador(identificador).desafixar());
	}

	/** RN006. */
	public void marcarComoLido(PostagemIdentificador identificador) {
		Objects.requireNonNull(identificador);
		validarAutorizacao(Optional.of(identificador), PostagemAutorizacoes::getMarcarComoLido);
		validarExistencia(identificador);
		repositorio.alterar(repositorio.buscarPorIdentificador(identificador).marcarComoLido(usuario(), agora()));
	}
}
