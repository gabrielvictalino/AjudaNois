package br.com.ajudanois.ajudanois.dominio.certificacao.certificado;

import java.util.List;
import java.util.Objects;

import br.com.ajudanois.ajudanois.dominio.Email;
import br.com.ajudanois.ajudanois.dominio.evento.IEventoComEmail;

/** RN017: o monitor é avisado quando o certificado é reemitido. */
public record CertificadoReemitido(CertificadoIdentificador certificado, Email monitor, String materia, String semestre, String codigo)
		implements IEventoComEmail {
	public CertificadoReemitido {
		Objects.requireNonNull(certificado);
		Objects.requireNonNull(monitor);
		Objects.requireNonNull(materia);
		Objects.requireNonNull(semestre);
		Objects.requireNonNull(codigo);
	}

	@Override
	public List<Email> getDestinatarios() {
		return List.of(monitor);
	}

	@Override
	public String getAssunto() {
		return "Certificado de monitoria reemitido";
	}

	@Override
	public String getTexto() {
		return "Seu certificado da monitoria de " + materia + " (" + semestre
				+ ") foi reemitido. A versão anterior foi cancelada e o novo código de verificação é " + codigo + ".";
	}

	@Override
	public String getLink() {
		return "/certificacao/certificado/" + certificado + "/visualizacao";
	}
}
