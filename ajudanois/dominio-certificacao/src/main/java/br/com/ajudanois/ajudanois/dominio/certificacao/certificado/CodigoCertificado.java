package br.com.ajudanois.ajudanois.dominio.certificacao.certificado;

import java.util.Locale;

import dev.sauloaraujo.d5.framework.dominio.impl.ObjetoValorStringAbstrato;

import org.apache.commons.lang3.Validate;

/** Código público de verificação (RN008 e RN015), no formato AN-ano-número, por exemplo AN-2027-004. */
public final class CodigoCertificado extends ObjetoValorStringAbstrato {
	public static final String FORMATO = "AN-\\d{4}-\\d{3,}";
	public static final String CODIGO_INVALIDO = "O código do certificado tem o formato AN-2027-004";

	public CodigoCertificado(String valor) {
		super(normalizar(valor));
		Validate.isTrue(toString().matches(FORMATO), CODIGO_INVALIDO);
	}

	private static String normalizar(String valor) {
		return valor == null ? "" : valor.strip().toUpperCase(Locale.ROOT);
	}

	/** O número-ésimo código emitido no ano. */
	public static CodigoCertificado de(int ano, long numero) {
		Validate.isTrue(numero > 0);
		return new CodigoCertificado("AN-%04d-%03d".formatted(ano, numero));
	}
}
