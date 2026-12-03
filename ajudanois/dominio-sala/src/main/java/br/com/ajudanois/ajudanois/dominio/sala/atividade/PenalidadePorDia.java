package br.com.ajudanois.ajudanois.dominio.sala.atividade;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * A nota perde um percentual por dia de atraso (RN015): nota × (1 − percentual × dias), nunca
 * abaixo de zero.
 */
final class PenalidadePorDia implements IPenalidadeAtraso {
	@Override
	public BigDecimal aplicar(BigDecimal nota, long diasAtraso, RegraAtraso regra) {
		var percentual = regra.percentualPorDia().orElseThrow();
		var perda = BigDecimal.valueOf(percentual).multiply(BigDecimal.valueOf(diasAtraso));
		var fator = BigDecimal.valueOf(100).subtract(perda).max(BigDecimal.ZERO);
		return nota.multiply(fator).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
	}
}
