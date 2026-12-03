package br.com.ajudanois.ajudanois.infraestrutura.comunicacao.notificacao;

import java.time.LocalDateTime;

import org.jspecify.annotations.Nullable;

import br.com.ajudanois.ajudanois.dominio.Email;
import br.com.ajudanois.ajudanois.dominio.comunicacao.notificacao.Notificacao;
import dev.sauloaraujo.d5.framework.infraestrutura.IAgregadoJpa;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Caixa de saída simulada: cada linha é um e-mail "enviado" (EX01). */
@Entity
@Table(name = "COM_NOTIFICACAO")
public class NotificacaoJpa implements IAgregadoJpa<Notificacao> {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "NOT_ID", updatable = false)
	private @Nullable Long identificador;

	@Column(name = "USU_EMAIL", updatable = false)
	@NotNull
	@Size(max = Email.TAMANHO)
	private String destinatario;

	@Column(name = "NOT_ASSUNTO", updatable = false)
	@NotNull
	@Size(max = Notificacao.ASSUNTO_TAMANHO)
	private String assunto;

	@Column(name = "NOT_TEXTO", updatable = false)
	@NotNull
	@Size(max = Notificacao.TEXTO_TAMANHO)
	private String texto;

	@Column(name = "NOT_LINK", updatable = false)
	@NotNull
	@Size(max = Notificacao.LINK_TAMANHO)
	private String link;

	@Column(name = "NOT_ENVIADA_EM", updatable = false)
	@NotNull
	private LocalDateTime enviadaEm;

	protected NotificacaoJpa() {
	}

	public NotificacaoJpa(@Nullable Long identificador, String destinatario, String assunto, String texto, String link,
			LocalDateTime enviadaEm) {
		this.identificador = identificador;
		this.destinatario = destinatario;
		this.assunto = assunto;
		this.texto = texto;
		this.link = link;
		this.enviadaEm = enviadaEm;
	}

	public @Nullable Long getIdentificador() {
		return identificador;
	}

	public String getDestinatario() {
		return destinatario;
	}

	public String getAssunto() {
		return assunto;
	}

	public String getTexto() {
		return texto;
	}

	public String getLink() {
		return link;
	}

	public LocalDateTime getEnviadaEm() {
		return enviadaEm;
	}
}
