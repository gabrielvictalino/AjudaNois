package br.com.ajudanois.ajudanois.aplicacao.sala.atividade;

import java.util.Objects;
import java.util.Optional;

import dev.sauloaraujo.d5.framework.aplicacao.impl.Consulta;

/** Atividades de uma sala, pelo identificador da sala, que é obrigatório. */
public final class AtividadeConsulta extends Consulta<AtividadeOrdenacao> {
	private final Optional<String> sala;

	public AtividadeConsulta(Optional<AtividadeOrdenacao> ordenacao, Optional<Boolean> descendente,
			Optional<Integer> indicePagina, Optional<Integer> tamanhoPagina, Optional<String> sala) {
		super(ordenacao, descendente, indicePagina, tamanhoPagina);
		this.sala = Objects.requireNonNull(sala);
	}

	public Optional<String> getSala() {
		return sala;
	}
}
