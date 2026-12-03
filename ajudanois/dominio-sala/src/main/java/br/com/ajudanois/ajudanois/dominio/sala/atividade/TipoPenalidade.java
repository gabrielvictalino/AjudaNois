package br.com.ajudanois.ajudanois.dominio.sala.atividade;

/**
 * Penalidade escolhida para as entregas atrasadas (RN015). Cada uma entrega a sua estratégia
 * ({@link IPenalidadeAtraso}).
 */
public enum TipoPenalidade {
	NENHUMA(new SemPenalidade()), PERCENTUAL_POR_DIA(new PenalidadePorDia()), NOTA_MAXIMA(new PenalidadeNotaMaxima());

	private final IPenalidadeAtraso estrategia;

	TipoPenalidade(IPenalidadeAtraso estrategia) {
		this.estrategia = estrategia;
	}

	public IPenalidadeAtraso estrategia() {
		return estrategia;
	}
}
