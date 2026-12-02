package br.com.ajudanois.ajudanois.dominio.sala.tipopostagem;

import java.util.Locale;

import dev.sauloaraujo.d5.framework.dominio.impl.ObjetoValorRegexAbstrato;

/** Cor em hexadecimal, no formato {@code #RRGGBB} (RN003), guardada em maiúsculas. */
public final class Cor extends ObjetoValorRegexAbstrato {
	public static final int TAMANHO = 7;
	public static final String PRETO = "#000000";
	public static final String BRANCO = "#FFFFFF";

	private static final String FORMATO = "#[0-9A-F]{6}";
	private static final String MENSAGEM = "A cor deve estar no formato #RRGGBB";

	/** Luminância relativa a partir da qual o texto preto contrasta mais que o branco. */
	private static final double LIMITE_LUMINANCIA = 0.179;

	public Cor(String valor) {
		super(normalizar(valor), FORMATO, MENSAGEM);
	}

	private static String normalizar(String valor) {
		return valor == null ? "" : valor.strip().toUpperCase(Locale.ROOT);
	}

	/**
	 * Cor do texto (preto ou branco) sobre uma etiqueta desta cor, escolhida pelo contraste (RN004),
	 * com a luminância relativa da WCAG.
	 */
	public String corDoTexto() {
		var valor = toString();
		var luminancia = 0.2126 * canal(valor, 1) + 0.7152 * canal(valor, 3) + 0.0722 * canal(valor, 5);
		return luminancia > LIMITE_LUMINANCIA ? PRETO : BRANCO;
	}

	private static double canal(String valor, int inicio) {
		var c = Integer.parseInt(valor.substring(inicio, inicio + 2), 16) / 255.0;
		return c <= 0.03928 ? c / 12.92 : Math.pow((c + 0.055) / 1.055, 2.4);
	}
}
