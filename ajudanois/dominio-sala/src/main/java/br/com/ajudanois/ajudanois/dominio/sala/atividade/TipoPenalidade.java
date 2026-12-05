package br.com.ajudanois.ajudanois.dominio.sala.atividade;

/** Penalidade escolhida para as entregas atrasadas (RN015). Cada uma tem a sua estratégia de cálculo ({@link IPenalidadeAtraso}), escolhida por {@link RegraAtraso#estrategia()}. */
public enum TipoPenalidade {
	NENHUMA, PERCENTUAL_POR_DIA, NOTA_MAXIMA
}
