package br.com.ajudanois.ajudanois.aplicacao.comunicacao.notificacao;

import java.time.LocalDateTime;
import java.util.Objects;

import br.com.ajudanois.ajudanois.dominio.comunicacao.notificacao.Notificacao;
import br.com.ajudanois.ajudanois.dominio.comunicacao.notificacao.NotificacaoIdentificador;
import dev.sauloaraujo.d5.framework.aplicacao.IProjecao;

/** Linha da caixa de saída. */
public final class NotificacaoProjecao implements IProjecao<Notificacao> {
	private final NotificacaoIdentificador identificador;
	private final String destinatario;
	private final String assunto;
	private final String link;
	private final LocalDateTime enviadaEm;

	public NotificacaoProjecao(Long identificador, String destinatario, String assunto, String link,
			LocalDateTime enviadaEm) {
		this.identificador = new NotificacaoIdentificador(Objects.requireNonNull(identificador).toString());
		this.destinatario = Objects.requireNonNull(destinatario);
		this.assunto = Objects.requireNonNull(assunto);
		this.link = Objects.requireNonNull(link);
		this.enviadaEm = Objects.requireNonNull(enviadaEm);
	}

	public NotificacaoIdentificador getIdentificador() {
		return identificador;
	}

	public String getDestinatario() {
		return destinatario;
	}

	public String getAssunto() {
		return assunto;
	}

	public String getLink() {
		return link;
	}

	public LocalDateTime getEnviadaEm() {
		return enviadaEm;
	}
}
