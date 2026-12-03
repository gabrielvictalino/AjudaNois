package br.com.ajudanois.ajudanois.infraestrutura.certificacao.certificado;

import java.time.LocalDateTime;

import br.com.ajudanois.ajudanois.dominio.Email;
import br.com.ajudanois.ajudanois.dominio.certificacao.certificado.TipoEventoCertificado;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Uma linha do histórico do certificado (RN016). */
@Embeddable
public class EventoCertificadoJpa {
	@Column(name = "CER_EVE_TIPO")
	@Enumerated(EnumType.STRING)
	@NotNull
	private TipoEventoCertificado tipo;

	@Column(name = "CER_EVE_DATA")
	@NotNull
	private LocalDateTime data;

	@Column(name = "CER_EVE_RESPONSAVEL")
	@NotNull
	@Size(max = Email.TAMANHO)
	private String responsavel;

	protected EventoCertificadoJpa() {
	}

	public EventoCertificadoJpa(TipoEventoCertificado tipo, LocalDateTime data, String responsavel) {
		this.tipo = tipo;
		this.data = data;
		this.responsavel = responsavel;
	}

	public TipoEventoCertificado getTipo() {
		return tipo;
	}

	public LocalDateTime getData() {
		return data;
	}

	public String getResponsavel() {
		return responsavel;
	}
}
