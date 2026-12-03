package br.com.ajudanois.ajudanois.dominio.administrativo.sala;

import java.security.SecureRandom;
import java.util.Locale;
import java.util.random.RandomGenerator;

import dev.sauloaraujo.d5.framework.dominio.impl.ObjetoValorRegexAbstrato;

/**
 * Código de convite da sala (RN006), no formato {@code ALG-7K2Q}. É o mesmo código que o QR Code
 * leva (RN007). Guardado em maiúsculas, para que "alg-7k2q" e "ALG-7K2Q" sejam o mesmo código.
 */
public final class CodigoConvite extends ObjetoValorRegexAbstrato {
	public static final int TAMANHO = 8;
	public static final String MENSAGEM = "O código de convite tem o formato ABC-1234, com letras e números";

	/** Sem 0, O, 1 e I, que se confundem quando o código é ditado ou copiado. */
	private static final String SIMBOLOS = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
	private static final String FORMATO = "[A-Z0-9]{3}-[A-Z0-9]{4}";
	private static final RandomGenerator ALEATORIO = new SecureRandom();

	public CodigoConvite(String valor) {
		super(valor == null ? "" : valor.strip().toUpperCase(Locale.ROOT), FORMATO, MENSAGEM);
	}

	/** Gera um código novo; quem chama confere se ele já foi usado. */
	public static CodigoConvite gerar() {
		var texto = new StringBuilder(TAMANHO);
		for (var posicao = 0; posicao < TAMANHO - 1; posicao++) {
			if (posicao == 3) {
				texto.append('-');
			}
			texto.append(SIMBOLOS.charAt(ALEATORIO.nextInt(SIMBOLOS.length())));
		}
		return new CodigoConvite(texto.toString());
	}
}
