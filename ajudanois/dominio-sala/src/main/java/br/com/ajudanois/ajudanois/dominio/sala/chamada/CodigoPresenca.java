package br.com.ajudanois.ajudanois.dominio.sala.chamada;

import java.security.SecureRandom;
import java.util.Locale;
import java.util.random.RandomGenerator;

import dev.sauloaraujo.d5.framework.dominio.impl.ObjetoValorRegexAbstrato;

/**
 * Parte final do link de presença da chamada pelo link (RN003), por exemplo {@code K7P2QX}. Guardado
 * em maiúsculas, para que "k7p2qx" e "K7P2QX" sejam o mesmo código.
 */
public final class CodigoPresenca extends ObjetoValorRegexAbstrato {
	public static final int TAMANHO = 6;
	public static final String MENSAGEM = "O código de presença tem 6 letras e números";

	/** Sem 0, O, 1 e I, que se confundem quando o código é ditado ou copiado. */
	private static final String SIMBOLOS = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
	private static final String FORMATO = "[A-Z0-9]{" + TAMANHO + "}";
	private static final RandomGenerator ALEATORIO = new SecureRandom();

	public CodigoPresenca(String valor) {
		super(valor == null ? "" : valor.strip().toUpperCase(Locale.ROOT), FORMATO, MENSAGEM);
	}

	/** Gera um código novo; quem chama confere se ele já foi usado. */
	public static CodigoPresenca gerar() {
		var texto = new StringBuilder(TAMANHO);
		for (var posicao = 0; posicao < TAMANHO; posicao++) {
			texto.append(SIMBOLOS.charAt(ALEATORIO.nextInt(SIMBOLOS.length())));
		}
		return new CodigoPresenca(texto.toString());
	}
}
