package br.com.ajudanois.ajudanois.dominio.sala.avaliacaopostada;

import java.util.Objects;

import org.apache.commons.lang3.Validate;

import br.com.ajudanois.ajudanois.dominio.Email;
import br.com.ajudanois.ajudanois.dominio.sala.avaliacao.IAvaliacao;
import dev.sauloaraujo.d5.framework.dominio.IObjetoValor;

/**
 * O que o aluno diz sobre um monitor ao responder à avaliação postada (RN006): de 1 a 5 estrelas e um
 * texto, os dois obrigatórios.
 */
public record NotaMonitor(Email monitor, int estrelas, String texto) implements IObjetoValor {
	public static final int ESTRELAS_MINIMO = 1;
	public static final int ESTRELAS_MAXIMO = 5;
	public static final String ESTRELAS_INVALIDAS = "Dê de " + ESTRELAS_MINIMO + " a " + ESTRELAS_MAXIMO
			+ " estrelas";

	public NotaMonitor {
		Objects.requireNonNull(monitor);
		Validate.isTrue(estrelas >= ESTRELAS_MINIMO && estrelas <= ESTRELAS_MAXIMO, ESTRELAS_INVALIDAS);
		texto = IAvaliacao.validarTexto(texto);
	}
}
