package br.com.ajudanois.ajudanois.dominio.certificacao.certificado;

import java.util.List;
import java.util.Objects;

import br.com.ajudanois.ajudanois.dominio.Email;
import br.com.ajudanois.ajudanois.dominio.evento.IEventoComEmail;

/** RN017: o monitor é avisado quando o certificado é recusado, com a justificativa. */
public record CertificadoRecusado(CertificadoIdentificador certificado, Email monitor, String materia, String semestre, String justificativa)
		implements IEventoComEmail {
	public CertificadoRecusado {
		Objects.requireNonNull(certificado);
		Objects.requireNonNull(monitor);
		Objects.requireNonNull(materia);
		Objects.requireNonNull(semestre);
		Objects.requireNonNull(justificativa);
	}

	@Override
	public List<Email> getDestinatarios() {
		return List.of(monitor);
	}

	@Override
	public String getAssunto() {
		return "Certificado de monitoria recusado";
	}

	@Override
	public String getTexto() {
		return "Seu certificado da monitoria de " + materia + " (" + semestre + ") foi recusado. Justificativa: "
				+ justificativa;
	}

	@Override
	public String getLink() {
		return "/certificacao/certificado/" + certificado + "/visualizacao";
	}
}
