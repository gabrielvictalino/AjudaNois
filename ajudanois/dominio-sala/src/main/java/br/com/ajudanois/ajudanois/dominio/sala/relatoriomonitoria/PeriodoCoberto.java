package br.com.ajudanois.ajudanois.dominio.sala.relatoriomonitoria;

import java.time.LocalDate;
import java.util.Objects;

import org.apache.commons.lang3.Validate;
import org.jspecify.annotations.Nullable;

import dev.sauloaraujo.d5.framework.dominio.IObjetoValor;

/** Período que o relatório cobre (RN004). Períodos de relatórios diferentes podem se sobrepor. */
public final class PeriodoCoberto implements IObjetoValor {
	public static final String INICIO_EM_BRANCO = "Informe a data de início do período";
	public static final String FIM_EM_BRANCO = "Informe a data de fim do período";
	public static final String INICIO_DEPOIS_DO_FIM = "A data de início do período não pode ser depois da data de fim";

	private final LocalDate inicio;
	private final LocalDate fim;

	public PeriodoCoberto(LocalDate inicio, LocalDate fim) {
		this.inicio = Objects.requireNonNull(inicio, INICIO_EM_BRANCO);
		this.fim = Objects.requireNonNull(fim, FIM_EM_BRANCO);
		Validate.isTrue(!inicio.isAfter(fim), INICIO_DEPOIS_DO_FIM);
	}

	/** RN004: o fim do período não está depois do dia informado (o dia de hoje). */
	public boolean terminaAte(LocalDate dia) {
		Objects.requireNonNull(dia);
		return !fim.isAfter(dia);
	}

	public LocalDate getInicio() {
		return inicio;
	}

	public LocalDate getFim() {
		return fim;
	}

	@Override
	public boolean equals(@Nullable Object objeto) {
		return objeto instanceof PeriodoCoberto outro && inicio.equals(outro.inicio) && fim.equals(outro.fim);
	}

	@Override
	public int hashCode() {
		return Objects.hash(inicio, fim);
	}

	@Override
	public String toString() {
		return inicio + " a " + fim;
	}
}
