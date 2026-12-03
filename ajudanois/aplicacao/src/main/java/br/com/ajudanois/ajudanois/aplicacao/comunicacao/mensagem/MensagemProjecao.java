package br.com.ajudanois.ajudanois.aplicacao.comunicacao.mensagem;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.Optional;

import org.jspecify.annotations.Nullable;

import br.com.ajudanois.ajudanois.dominio.Email;
import br.com.ajudanois.ajudanois.dominio.comunicacao.mensagem.Mensagem;
import br.com.ajudanois.ajudanois.dominio.comunicacao.mensagem.MensagemIdentificador;
import br.com.ajudanois.ajudanois.dominio.comunicacao.mensagem.SituacaoMensagem;
import dev.sauloaraujo.d5.framework.aplicacao.IProjecao;

/** Uma mensagem da conversa, sem o conteúdo do anexo, que é baixado à parte. */
public final class MensagemProjecao implements IProjecao<Mensagem> {
	private final MensagemIdentificador identificador;
	private final Email autor;
	private final Optional<String> texto;
	private final Optional<AnexoResumo> anexo;
	private final Optional<MensagemIdentificador> respostaA;
	private final LocalDateTime enviadaEm;
	private final Optional<LocalDateTime> editadaEm;
	private final SituacaoMensagem situacao;

	public MensagemProjecao(Long identificador, String autor, @Nullable String texto, @Nullable String anexoNome,
			@Nullable String anexoTipo, @Nullable Integer anexoTamanho, @Nullable Long respostaA,
			LocalDateTime enviadaEm, @Nullable LocalDateTime editadaEm, SituacaoMensagem situacao) {
		this.identificador = new MensagemIdentificador(Objects.requireNonNull(identificador).toString());
		this.autor = new Email(autor);
		this.texto = Optional.ofNullable(texto);
		this.anexo = Optional.ofNullable(anexoNome).map(nome -> new AnexoResumo(nome, Objects.requireNonNull(anexoTipo),
				anexoTamanho == null ? 0 : anexoTamanho));
		this.respostaA = Optional.ofNullable(respostaA).map(valor -> new MensagemIdentificador(valor.toString()));
		this.enviadaEm = Objects.requireNonNull(enviadaEm);
		this.editadaEm = Optional.ofNullable(editadaEm);
		this.situacao = Objects.requireNonNull(situacao);
	}

	public MensagemIdentificador getIdentificador() {
		return identificador;
	}

	public Email getAutor() {
		return autor;
	}

	public Optional<String> getTexto() {
		return texto;
	}

	public Optional<AnexoResumo> getAnexo() {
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

	/** O começo do texto, para mostrar na resposta (RN006). */
	public String trecho() {
		var valor = texto.orElseGet(() -> anexo.map(arquivo -> "Anexo: " + arquivo.nome()).orElse(""));
		return valor.length() <= Mensagem.TRECHO_TAMANHO ? valor : valor.substring(0, Mensagem.TRECHO_TAMANHO) + "…";
	}
}
