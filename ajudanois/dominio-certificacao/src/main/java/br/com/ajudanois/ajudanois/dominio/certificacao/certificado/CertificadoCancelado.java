package br.com.ajudanois.ajudanois.dominio.certificacao.certificado;

import java.util.List;
import java.util.Objects;

import br.com.ajudanois.ajudanois.dominio.Email;
import br.com.ajudanois.ajudanois.dominio.evento.IEventoComEmail;

/** RN017: o monitor é avisado quando o certificado é cancelado. */
public record CertificadoCancelado(CertificadoIdentificador certificado, Email monitor, String materia, String semestre)
		implements IEventoComEmail {
	public CertificadoCancelado {
		Objects.requireNonNull(certificado);
		Objects.requireNonNull(monitor);
		Objects.requireNonNull(materia);
		Objects.requireNonNull(semestre);
	}

	@Override
	public List<Email> getDestinatarios() {
		return List.of(monitor);
	}

	@Override
	public String getAssunto() {
		return "Certificado de monitoria cancelado";
	}

	@Override
	public String getTexto() {
		return "Seu certificado da monitoria de " + materia + " (" + semestre
				+ ") foi cancelado pela coordenação. O download foi bloqueado.";
	}

	@Override
	public String getLink() {
		return "/certificacao/certificado/" + certificado + "/visualizacao";
	}
}
