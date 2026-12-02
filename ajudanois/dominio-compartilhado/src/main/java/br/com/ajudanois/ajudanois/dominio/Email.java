package br.com.ajudanois.ajudanois.dominio;

import java.util.Locale;

import dev.sauloaraujo.d5.framework.dominio.IIdentificador;
import dev.sauloaraujo.d5.framework.dominio.impl.ObjetoValorRegexAbstrato;

/**
 * E-mail de um usuário. É por ele que coordenadores, professores e alunos são identificados em todo
 * o sistema (F09). É guardado em minúsculas, para que "Ana@Aluno.edu" e "ana@aluno.edu" sejam o
 * mesmo e-mail.
 */
public final class Email extends ObjetoValorRegexAbstrato implements IIdentificador {
	public static final int TAMANHO = 254;

	private static final String FORMATO = "[^@\\s]{1,64}@[^@\\s]+\\.[^@\\s]+";
	private static final String MENSAGEM = "E-mail inválido";

	public Email(String valor) {
		super(normalizar(valor), FORMATO, MENSAGEM);
	}

	private static String normalizar(String valor) {
		return valor == null ? "" : valor.strip().toLowerCase(Locale.ROOT);
	}
}
