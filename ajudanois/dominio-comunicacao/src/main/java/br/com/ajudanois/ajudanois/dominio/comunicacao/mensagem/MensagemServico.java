package br.com.ajudanois.ajudanois.dominio.comunicacao.mensagem;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.Optional;

import org.apache.commons.lang3.Validate;

import br.com.ajudanois.ajudanois.dominio.Autorizacao;
import br.com.ajudanois.ajudanois.dominio.Email;
import br.com.ajudanois.ajudanois.dominio.comunicacao.conversa.AcessoConversa;
import br.com.ajudanois.ajudanois.dominio.comunicacao.conversa.Conversa;
import br.com.ajudanois.ajudanois.dominio.comunicacao.conversa.ConversaIdentificador;
import br.com.ajudanois.ajudanois.dominio.comunicacao.conversa.ConversaServico;
import br.com.ajudanois.ajudanois.dominio.comunicacao.conversa.spi.IConversaRepositorio;
import br.com.ajudanois.ajudanois.dominio.comunicacao.mensagem.spi.IMensagemRepositorio;
import br.com.ajudanois.ajudanois.dominio.evento.IPublicadorEventos;
import dev.sauloaraujo.d5.framework.dominio.impl.AgregadoServicoAbstrato;
import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;

/**
 * Regras das mensagens da F07. O que cada pessoa pode fazer depende da conversa
 * ({@link ConversaServico#acesso(Conversa)}); quem é o autor e se a mensagem ainda está visível, da
 * própria mensagem.
 */
public final class MensagemServico extends AgregadoServicoAbstrato<MensagemIdentificador, Mensagem, MensagemAutorizacoes> {
	public static final String IDENTIFICADOR_INEXISTENTE_MODELO = "Não existe mensagem com o identificador %s";
	public static final String IDENTIFICADOR_EXISTENTE_MODELO = "Já existe uma mensagem com o identificador %s";
	public static final String CONVERSA_INEXISTENTE_MODELO = "Não existe conversa com o identificador %s";
	public static final String RESPOSTA_INEXISTENTE_MODELO = "Não existe a mensagem %s para responder";
	public static final String SEM_ACESSO = "Você não participa desta conversa";
	public static final String SOMENTE_LEITURA = "A conversa está somente para leitura";
	public static final String RESPOSTA_OUTRA_CONVERSA = "A resposta precisa ser a uma mensagem da mesma conversa";
	public static final String INCLUSAO_INDEVIDA = "A mensagem nova é sua, visível, sem edição e sem leituras";
	public static final String ALTERACAO_INDEVIDA = "A mensagem muda só ao editar, excluir, ocultar ou ler";
	public static final String INDIVIDUAL_NAO_MODERADA = "Conversas individuais não são moderadas";
	public static final String SOMENTE_MODERADORES = "Só professores e coordenadores ocultam mensagens";

	private final IMensagemRepositorio repositorio;
	private final IConversaRepositorio conversaRepositorio;
	private final ConversaServico conversaServico;
	private final IPublicadorEventos publicador;

	public MensagemServico(ISegurancaServico segurancaServico, IMensagemRepositorio repositorio,
			IConversaRepositorio conversaRepositorio, ConversaServico conversaServico, IPublicadorEventos publicador) {
		super(segurancaServico, repositorio, IDENTIFICADOR_EXISTENTE_MODELO, IDENTIFICADOR_INEXISTENTE_MODELO);
		this.repositorio = Objects.requireNonNull(repositorio);
		this.conversaRepositorio = Objects.requireNonNull(conversaRepositorio);
		this.conversaServico = Objects.requireNonNull(conversaServico);
		this.publicador = Objects.requireNonNull(publicador);
	}

	/** Caminho da conversa no site, para o link do e-mail (EX01, R004). */
	public static String linkConversa(ConversaIdentificador conversa) {
		return "/comunicacao/conversa/" + conversa + "/visualizacao";
	}

	private Email usuario() {
		return new Email(getSegurancaServico().getUsuario());
	}

	private boolean logado() {
		var seguranca = getSegurancaServico();
		return seguranca.possuiAutorizacao(Autorizacao.COORDENADOR.name())
				|| seguranca.possuiAutorizacao(Autorizacao.PROFESSOR.name())
				|| seguranca.possuiAutorizacao(Autorizacao.ALUNO.name());
	}

	private Conversa conversa(ConversaIdentificador identificador) {
		validarExistencia(conversaRepositorio::existePorIdentificador, identificador, CONVERSA_INEXISTENTE_MODELO);
		return conversaRepositorio.buscarPorIdentificador(identificador);
	}

	private AcessoConversa acesso(ConversaIdentificador identificador) {
		return conversaServico.acesso(conversa(identificador));
	}

	@Override
	public MensagemAutorizacoes criarAutorizacoes(Optional<MensagemIdentificador> identificador) {
		Objects.requireNonNull(identificador);
		var logado = logado();
		var mensagem = identificador.filter(repositorio::existePorIdentificador).map(repositorio::buscarPorIdentificador);
		if (mensagem.isEmpty()) {
			// Sem mensagem: vale estar logado; a existência é conferida depois, com a mensagem própria.
			return new MensagemAutorizacoes(logado, logado, false, false, false);
		}
		var atual = mensagem.get();
		var conversa = conversa(atual.getConversa());
		var acesso = conversaServico.acesso(conversa);
		var minhaVisivel = atual.isVisivel() && atual.getAutor().equals(usuario());
		return new MensagemAutorizacoes(logado, acesso.ler(), acesso.escrever() && minhaVisivel,
				acesso.escrever() && minhaVisivel, acesso.moderar() && !conversa.individual() && atual.isVisivel());
	}

	/** Toda mensagem nova passa por aqui, inclusive a do incluir padrão do D5 (RN005, RN006, RN012). */
	@Override
	protected void validarInclusao(Mensagem agregado) {
		Objects.requireNonNull(agregado);
		var nova = agregado.isVisivel() && agregado.getEditadaEm().isEmpty() && agregado.getLeituras().isEmpty()
				&& agregado.getAutor().equals(usuario());
		Validate.isTrue(nova, INCLUSAO_INDEVIDA);
		var acesso = acesso(agregado.getConversa());
		Validate.validState(acesso.ler(), SEM_ACESSO);
		Validate.validState(acesso.escrever(), SOMENTE_LEITURA);
		agregado.getRespostaA().ifPresent(original -> {
			validarExistencia(repositorio::existePorIdentificador, original, RESPOSTA_INEXISTENTE_MODELO);
			Validate.isTrue(repositorio.buscarPorIdentificador(original).getConversa().equals(agregado.getConversa()),
					RESPOSTA_OUTRA_CONVERSA);
		});
	}

	/** A alteração padrão do D5 não serve: a mensagem muda só pelas ações próprias. */
	@Override
	protected void validarAlteracao(Mensagem agregado) {
		throw new IllegalArgumentException(ALTERACAO_INDEVIDA);
	}

	/**
	 * Envia a mensagem (RN005, RN006) e avisa por e-mail (RN014): na individual, a outra pessoa; no
	 * chat e nos comentários, o autor da mensagem respondida, se não for quem respondeu.
	 */
	public Mensagem enviar(ConversaIdentificador conversa, Optional<String> texto, Optional<AnexoMensagem> anexo,
			Optional<MensagemIdentificador> respostaA) {
		Objects.requireNonNull(conversa);
		var eu = usuario();
		var enviada = incluir(Mensagem.nova(conversa, eu, texto, anexo, respostaA, LocalDateTime.now()));
		var atual = conversaRepositorio.buscarPorIdentificador(conversa);
		if (atual.individual()) {
			publicador.publicar(new MensagemEnviada(atual.outraPessoa(eu), eu, conversa, enviada.trecho()));
		} else if (respostaA.isPresent()) {
			var autorDaOriginal = repositorio.buscarPorIdentificador(respostaA.get()).getAutor();
			if (!autorDaOriginal.equals(eu)) {
				publicador.publicar(new MensagemRespondida(autorDaOriginal, eu, conversa, enviada.trecho()));
			}
		}
		return enviada;
	}

	/** RN007 e RN012. */
	public void editar(MensagemIdentificador identificador, Optional<String> texto, Optional<AnexoMensagem> anexo) {
		Objects.requireNonNull(identificador);
		validarAutorizacao(Optional.of(identificador), MensagemAutorizacoes::getBuscar);
		validarExistencia(identificador);
		var atual = repositorio.buscarPorIdentificador(identificador);
		var editada = atual.editar(usuario(), texto, anexo, LocalDateTime.now());
		Validate.validState(acesso(atual.getConversa()).escrever(), SOMENTE_LEITURA);
		repositorio.alterar(editada);
	}

	/** RN008 e RN012: excluir não apaga o registro; deixa "Mensagem apagada" no lugar. */
	@Override
	public void excluir(MensagemIdentificador identificador) {
		Objects.requireNonNull(identificador);
		validarAutorizacao(Optional.of(identificador), MensagemAutorizacoes::getBuscar);
		validarExistencia(identificador);
		var atual = repositorio.buscarPorIdentificador(identificador);
		var apagada = atual.apagar(usuario());
		Validate.validState(acesso(atual.getConversa()).escrever(), SOMENTE_LEITURA);
		repositorio.alterar(apagada);
	}

	/** RN011. */
	public void ocultar(MensagemIdentificador identificador) {
		Objects.requireNonNull(identificador);
		validarAutorizacao(Optional.of(identificador), MensagemAutorizacoes::getBuscar);
		validarExistencia(identificador);
		var atual = repositorio.buscarPorIdentificador(identificador);
		var conversa = conversa(atual.getConversa());
		Validate.validState(!conversa.individual(), INDIVIDUAL_NAO_MODERADA);
		Validate.validState(conversaServico.acesso(conversa).moderar(), SOMENTE_MODERADORES);
		repositorio.alterar(atual.ocultar());
	}

	/** RN009 e RN010: quem abre a conversa lê as mensagens dos outros. */
	public void marcarConversaComoLida(ConversaIdentificador conversa) {
		Objects.requireNonNull(conversa);
		conversaServico.buscar(conversa);
		var eu = usuario();
		var agora = LocalDateTime.now();
		for (var identificador : repositorio.naoLidas(conversa, eu)) {
			repositorio.alterar(repositorio.buscarPorIdentificador(identificador).marcarComoLida(eu, agora));
		}
	}
}
