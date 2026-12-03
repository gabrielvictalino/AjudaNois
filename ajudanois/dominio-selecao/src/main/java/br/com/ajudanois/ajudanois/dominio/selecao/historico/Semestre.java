package br.com.ajudanois.ajudanois.dominio.selecao.historico;

import java.time.LocalDate;
import java.time.Month;
import java.util.Objects;

import org.apache.commons.lang3.Validate;
import org.jspecify.annotations.Nullable;

import dev.sauloaraujo.d5.framework.dominio.IObjetoValor;

/**
 * Semestre letivo (F03, "Semestres"): o 1º vai de 1º de janeiro a 31 de julho e o 2º, de 1º de agosto
 * a 31 de dezembro. Escrito como "2026.2".
 */
public final class Semestre implements IObjetoValor {
	public static final String NUMERO_INVALIDO = "O semestre deve ser 1 ou 2";
	public static final String FORMATO_INVALIDO = "O semestre deve ser escrito como 2026.2";

	private final int ano;
	private final int numero;

	public Semestre(int ano, int numero) {
		Validate.isTrue(numero == 1 || numero == 2, NUMERO_INVALIDO);
		Validate.isTrue(ano > 0, FORMATO_INVALIDO);
		this.ano = ano;
		this.numero = numero;
	}

	/** O semestre em que a data cai. */
	public static Semestre de(LocalDate data) {
		Objects.requireNonNull(data);
		return new Semestre(data.getYear(), data.getMonth().compareTo(Month.AUGUST) < 0 ? 1 : 2);
	}

	/** Lê o semestre escrito como "2026.2". */
	public static Semestre ler(String texto) {
		Objects.requireNonNull(texto);
		Validate.isTrue(texto.strip().matches("\\d{4}\\.[12]"), FORMATO_INVALIDO);
		var partes = texto.strip().split("\\.");
		return new Semestre(Integer.parseInt(partes[0]), Integer.parseInt(partes[1]));
	}

	public int getAno() {
		return ano;
	}

	public int getNumero() {
		return numero;
	}

	@Override
	public boolean equals(@Nullable Object outro) {
		return outro instanceof Semestre semestre && semestre.ano == ano && semestre.numero == numero;
	}

	@Override
	public int hashCode() {
		return Objects.hash(ano, numero);
	}

	@Override
	public String toString() {
		return ano + "." + numero;
	}
}
