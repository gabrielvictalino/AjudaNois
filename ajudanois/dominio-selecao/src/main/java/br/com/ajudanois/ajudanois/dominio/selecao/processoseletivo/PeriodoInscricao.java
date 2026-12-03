package br.com.ajudanois.ajudanois.dominio.selecao.processoseletivo;

import java.time.LocalDate;
import java.util.Objects;

import org.apache.commons.lang3.Validate;
import org.jspecify.annotations.Nullable;

import dev.sauloaraujo.d5.framework.dominio.IObjetoValor;

/** Datas de início e de fim das inscrições, inclusive (RN002, RN003). */
public final class PeriodoInscricao implements IObjetoValor {
	public static final String FIM_ANTES_DO_INICIO = "O fim das inscrições não pode ser anterior ao início";

	private final LocalDate inicio;
	private final LocalDate fim;

	public PeriodoInscricao(LocalDate inicio, LocalDate fim) {
		this.inicio = Objects.requireNonNull(inicio);
		this.fim = Objects.requireNonNull(fim);
		Validate.isTrue(!fim.isBefore(inicio), FIM_ANTES_DO_INICIO);
	}

	public boolean contem(LocalDate data) {
		Objects.requireNonNull(data);
		return !data.isBefore(inicio) && !data.isAfter(fim);
	}

	public boolean comecaDepoisDe(LocalDate data) {
		return inicio.isAfter(Objects.requireNonNull(data));
	}

	public LocalDate getInicio() {
		return inicio;
	}

	public LocalDate getFim() {
		return fim;
	}

	@Override
	public boolean equals(@Nullable Object outro) {
		return outro instanceof PeriodoInscricao periodo && periodo.inicio.equals(inicio) && periodo.fim.equals(fim);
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
