package br.com.ajudanois.ajudanois.aplicacao.sala.chamada;

import java.util.Objects;
import java.util.Optional;

import dev.sauloaraujo.d5.framework.aplicacao.impl.Consulta;

/** Chamadas de uma sala (RN011), pelo identificador da sala, que é obrigatório. */
public final class ChamadaConsulta extends Consulta<ChamadaOrdenacao> {
	private final Optional<String> sala;

	public ChamadaConsulta(Optional<ChamadaOrdenacao> ordenacao, Optional<Boolean> descendente,
			Optional<Integer> indicePagina, Optional<Integer> tamanhoPagina, Optional<String> sala) {
		super(ordenacao, descendente, indicePagina, tamanhoPagina);
		this.sala = Objects.requireNonNull(sala);
	}

	public Optional<String> getSala() {
		return sala;
	}
}
