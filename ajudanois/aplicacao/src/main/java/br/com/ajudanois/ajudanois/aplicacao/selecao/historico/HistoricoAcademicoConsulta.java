package br.com.ajudanois.ajudanois.aplicacao.selecao.historico;

import java.util.Objects;
import java.util.Optional;

import dev.sauloaraujo.d5.framework.aplicacao.impl.Consulta;

/** Pesquisa dos históricos confirmados, opcionalmente de um semestre ("2026.2"). */
public final class HistoricoAcademicoConsulta extends Consulta<HistoricoAcademicoOrdenacao> {
	private final Optional<String> semestre;

	public HistoricoAcademicoConsulta(Optional<HistoricoAcademicoOrdenacao> ordenacao, Optional<Boolean> descendente,
			Optional<Integer> indicePagina, Optional<Integer> tamanhoPagina, Optional<String> semestre) {
		super(ordenacao, descendente, indicePagina, tamanhoPagina);
		this.semestre = Objects.requireNonNull(semestre);
	}

	public Optional<String> getSemestre() {
		return semestre;
	}
}
