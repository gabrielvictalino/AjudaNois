package br.com.ajudanois.ajudanois.dominio.sala.atividade;

import java.math.BigDecimal;
import java.util.Objects;

import org.apache.commons.lang3.Validate;

/**
 * Estratégia (padrão Strategy, ver {@link IPenalidadeAtraso}) "Nota máxima": a entrega atrasada vale
 * no máximo a nota fixa, qualquer que seja o atraso; uma nota calculada menor continua igual.
 */
public record PenalidadeNotaMaxima(BigDecimal limite) implements IPenalidadeAtraso {
	public PenalidadeNotaMaxima {
		Objects.requireNonNull(limite);
		Validate.isTrue(limite.signum() >= 0 && limite.compareTo(RegraAtraso.NOTA_MAXIMA_LIMITE) <= 0,
				RegraAtraso.NOTA_MAXIMA_FORA);
	}

	@Override
	public BigDecimal aplicar(BigDecimal nota, long diasAtraso) {
		Objects.requireNonNull(nota);
		Validate.isTrue(diasAtraso > 0, RegraAtraso.SO_ATRASADAS);
		return nota.min(limite);
	}
}
