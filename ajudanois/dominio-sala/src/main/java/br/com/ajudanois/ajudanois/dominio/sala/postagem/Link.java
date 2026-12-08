package br.com.ajudanois.ajudanois.dominio.sala.postagem;

import org.apache.commons.lang3.Validate;

import dev.sauloaraujo.d5.framework.dominio.impl.ObjetoValorRegexAbstrato;

/** Endereço externo informado numa postagem (RN009): começa com http:// ou https://. */
public final class Link extends ObjetoValorRegexAbstrato {
	public static final int TAMANHO = 500;
	public static final String INVALIDO = "O link precisa começar com http:// ou https://";
	public static final String LONGO = "O link tem no máximo " + TAMANHO + " caracteres";

	private static final String FORMATO = "(?i)https?://.+";

	public Link(String valor) {
		super(normalizar(valor), FORMATO, INVALIDO);
		Validate.isTrue(toString().length() <= TAMANHO, LONGO);
	}

	private static String normalizar(String valor) {
		return valor == null ? "" : valor.strip();
	}
}
