package br.com.ajudanois.ajudanois.dominio.sala.atividade;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

import org.apache.commons.lang3.Validate;

/**
 * Estratégia (padrão Strategy, ver {@link IPenalidadeAtraso}) "Percentual por dia": a nota perde o
 * percentual a cada dia de atraso, e a nota final nunca fica abaixo de zero.
 */
public record PenalidadePorDia(int percentual) implements IPenalidadeAtraso {
	private static final BigDecimal CEM = BigDecimal.valueOf(100);

	public PenalidadePorDia {
		Validate.isTrue(percentual >= RegraAtraso.PERCENTUAL_MINIMO && percentual <= RegraAtraso.PERCENTUAL_MAXIMO,
				RegraAtraso.PERCENTUAL_FORA);
	}

	/** Nota calculada × (1 − percentual × dias de atraso), com duas casas e nunca abaixo de zero. */
	@Override
	public BigDecimal aplicar(BigDecimal nota, long diasAtraso) {
		Objects.requireNonNull(nota);
		Validate.isTrue(diasAtraso > 0, RegraAtraso.SO_ATRASADAS);
		var perda = BigDecimal.valueOf(percentual).multiply(BigDecimal.valueOf(diasAtraso));
		var fator = CEM.subtract(perda).max(BigDecimal.ZERO);
		return nota.multiply(fator).divide(CEM, 2, RoundingMode.HALF_UP);
	}
}
