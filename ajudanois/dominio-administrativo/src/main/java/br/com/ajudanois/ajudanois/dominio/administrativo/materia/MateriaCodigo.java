package br.com.ajudanois.ajudanois.dominio.administrativo.materia;

import dev.sauloaraujo.d5.framework.dominio.impl.ObjetoValorRegexAbstrato;

/**
 * Código da matéria no formato do histórico acadêmico, só com números (RN002). É ele que liga a
 * matéria às disciplinas aprovadas do histórico (F03).
 */
public final class MateriaCodigo extends ObjetoValorRegexAbstrato {
	public static final int TAMANHO = 10;

	private static final String FORMATO = "\\d{1," + TAMANHO + "}";
	private static final String MENSAGEM = "O código da matéria deve ter só números, com até " + TAMANHO
			+ " dígitos";

	public MateriaCodigo(String valor) {
		super(valor.strip(), FORMATO, MENSAGEM);
	}
}
