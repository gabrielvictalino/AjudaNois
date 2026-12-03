package br.com.ajudanois.ajudanois.dominio.comunicacao.mensagem;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import org.apache.commons.lang3.Validate;

import br.com.ajudanois.ajudanois.dominio.Email;
import br.com.ajudanois.ajudanois.dominio.comunicacao.conversa.ConversaIdentificador;
import dev.sauloaraujo.d5.framework.dominio.IAgregado;

/**
 * Mensagem de uma conversa da F07, com texto, anexo ou os dois (RN005), que pode responder outra
 * mensagem da mesma conversa (RN006). A mensagem apagada (RN008) ou ocultada (RN011) perde o texto e
 * o anexo, e fica no lugar só para as respostas continuarem fazendo sentido.
 */
public final class Mensagem implements IAgregado<MensagemIdentificador> {
	public static final int TEXTO_TAMANHO = 2000;
	public static final int TRECHO_TAMANHO = 100;

	public static final String SEM_CONTEUDO = "A mensagem precisa ter texto ou anexo";
	public static final String TEXTO_LONGO = "O texto da mensagem tem no máximo 2.000 caracteres";
	public static final String CONTEUDO_REMOVIDO = "A mensagem apagada ou ocultada não tem texto nem anexo";
	public static final String SOMENTE_AUTOR_EDITA = "Só o autor edita a mensagem";
	public static final String SOMENTE_AUTOR_EXCLUI = "Só o autor exclui a mensagem";
	public static final String NAO_VISIVEL = "A mensagem já foi apagada ou ocultada";
	public static final String EDICAO_ANTES_DO_ENVIO = "A edição não pode ser anterior ao envio";

	private final Optional<MensagemIdentificador> identificador;
	private final ConversaIdentificador conversa;
	private final Email autor;
	private final Optional<String> texto;
	private final Optional<AnexoMensagem> anexo;
	private final Optional<MensagemIdentificador> respostaA;
	private final LocalDateTime enviadaEm;
	private final Optional<LocalDateTime> editadaEm;
	private final SituacaoMensagem situacao;
	private final List<LeituraMensagem> leituras;

	public Mensagem(Optional<MensagemIdentificador> identificador, ConversaIdentificador conversa, Email autor,
			Optional<String> texto, Optional<AnexoMensagem> anexo, Optional<MensagemIdentificador> respostaA,
			LocalDateTime enviadaEm, Optional<LocalDateTime> editadaEm, SituacaoMensagem situacao,
			List<LeituraMensagem> leituras) {
		this.identificador = Objects.requireNonNull(identificador);
		this.conversa = Objects.requireNonNull(conversa);
		this.autor = Objects.requireNonNull(autor);
		// RN005: os espaços no começo e no fim são ignorados.
		this.texto = Objects.requireNonNull(texto).map(String::strip).filter(valor -> !valor.isEmpty());
		this.texto.ifPresent(valor -> Validate.isTrue(valor.length() <= TEXTO_TAMANHO, TEXTO_LONGO));
		this.anexo = Objects.requireNonNull(anexo);
		this.respostaA = Objects.requireNonNull(respostaA);
		this.enviadaEm = Objects.requireNonNull(enviadaEm);
		this.editadaEm = Objects.requireNonNull(editadaEm);
		this.editadaEm.ifPresent(momento -> Validate.isTrue(!momento.isBefore(enviadaEm), EDICAO_ANTES_DO_ENVIO));
		this.situacao = Objects.requireNonNull(situacao);
		if (situacao == SituacaoMensagem.VISIVEL) {
			Validate.isTrue(this.texto.isPresent() || anexo.isPresent(), SEM_CONTEUDO);
		} else {
			Validate.isTrue(this.texto.isEmpty() && anexo.isEmpty(), CONTEUDO_REMOVIDO);
		}
		this.leituras = List.copyOf(Objects.requireNonNull(leituras));
	}

	/** Mensagem recém-enviada: visível, sem edição e sem leituras. */
	public static Mensagem nova(ConversaIdentificador conversa, Email autor, Optional<String> texto,
			Optional<AnexoMensagem> anexo, Optional<MensagemIdentificador> respostaA, LocalDateTime momento) {
		return new Mensagem(Optional.empty(), conversa, autor, texto, anexo, respostaA, momento, Optional.empty(),
				SituacaoMensagem.VISIVEL, List.of());
	}

	public boolean isVisivel() {
		return situacao == SituacaoMensagem.VISIVEL;
	}

	/** RN007: só o autor, na mensagem visível; a mensagem fica "editada" e as leituras são zeradas. */
	public Mensagem editar(Email editor, Optional<String> novoTexto, Optional<AnexoMensagem> novoAnexo,
			LocalDateTime momento) {
		Objects.requireNonNull(editor);
		Validate.validState(autor.equals(editor), SOMENTE_AUTOR_EDITA);
		Validate.validState(isVisivel(), NAO_VISIVEL);
		return new Mensagem(identificador, conversa, autor, novoTexto, novoAnexo, respostaA, enviadaEm,
				Optional.of(momento), situacao, List.of());
	}

	/** RN008: só o autor, na mensagem visível. */
	public Mensagem apagar(Email quem) {
		Objects.requireNonNull(quem);
		Validate.validState(autor.equals(quem), SOMENTE_AUTOR_EXCLUI);
		Validate.validState(isVisivel(), NAO_VISIVEL);
		return semConteudo(SituacaoMensagem.APAGADA);
	}

	/** RN011: quem pode ocultar é conferido pelo serviço, que conhece a conversa e a sala. */
	public Mensagem ocultar() {
		Validate.validState(isVisivel(), NAO_VISIVEL);
		return semConteudo(SituacaoMensagem.OCULTADA);
	}

	private Mensagem semConteudo(SituacaoMensagem novaSituacao) {
		return new Mensagem(identificador, conversa, autor, Optional.empty(), Optional.empty(), respostaA, enviadaEm,
				editadaEm, novaSituacao, leituras);
	}

	/** RN009: o autor não "lê" a própria mensagem, e cada pessoa lê uma vez. */
	public Mensagem marcarComoLida(Email leitor, LocalDateTime momento) {
		Objects.requireNonNull(leitor);
		Objects.requireNonNull(momento);
		if (autor.equals(leitor) || lidaPor(leitor)) {
			return this;
		}
		var novas = new ArrayList<>(leituras);
		novas.add(new LeituraMensagem(leitor, momento));
		return new Mensagem(identificador, conversa, autor, texto, anexo, respostaA, enviadaEm, editadaEm, situacao,
				novas);
	}

	public boolean lidaPor(Email leitor) {
		return leituras.stream().anyMatch(leitura -> leitura.leitor().equals(leitor));
	}

	/** O começo do texto, mostrado na resposta (RN006) e no e-mail (RN014). */
	public String trecho() {
		if (texto.isPresent()) {
			var valor = texto.get();
			return valor.length() <= TRECHO_TAMANHO ? valor : valor.substring(0, TRECHO_TAMANHO) + "…";
		}
		return anexo.map(arquivo -> "Anexo: " + arquivo.getNome()).orElse("");
	}

	@Override
	public Optional<MensagemIdentificador> getIdentificador() {
		return identificador;
	}

	public ConversaIdentificador getConversa() {
		return conversa;
	}

	public Email getAutor() {
		return autor;
	}

	public Optional<String> getTexto() {
		return texto;
	}

	public Optional<AnexoMensagem> getAnexo() {
		return anexo;
	}

	public Optional<MensagemIdentificador> getRespostaA() {
		return respostaA;
	}

	public LocalDateTime getEnviadaEm() {
		return enviadaEm;
	}

	public Optional<LocalDateTime> getEditadaEm() {
		return editadaEm;
	}

	public SituacaoMensagem getSituacao() {
		return situacao;
	}

	public List<LeituraMensagem> getLeituras() {
		return leituras;
	}
}
