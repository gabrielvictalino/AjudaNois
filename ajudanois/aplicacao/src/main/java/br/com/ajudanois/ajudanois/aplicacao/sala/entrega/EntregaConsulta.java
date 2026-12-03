package br.com.ajudanois.ajudanois.aplicacao.sala.entrega;

import java.util.Objects;
import java.util.Optional;

import dev.sauloaraujo.d5.framework.aplicacao.impl.Consulta;

/** Entregas de uma atividade, pelo identificador da atividade, que é obrigatório. */
public final class EntregaConsulta extends Consulta<EntregaOrdenacao> {
	private final Optional<String> atividade;

	public EntregaConsulta(Optional<EntregaOrdenacao> ordenacao, Optional<Boolean> descendente,
			Optional<Integer> indicePagina, Optional<Integer> tamanhoPagina, Optional<String> atividade) {
		super(ordenacao, descendente, indicePagina, tamanhoPagina);
		this.atividade = Objects.requireNonNull(atividade);
	}

	public Optional<String> getAtividade() {
		return atividade;
	}
}
