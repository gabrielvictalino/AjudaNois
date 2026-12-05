package br.com.ajudanois.ajudanois.dominio.sala.atividade;

import java.math.BigDecimal;
import java.util.Objects;

import org.apache.commons.lang3.Validate;

/** Estratégia (padrão Strategy, ver {@link IPenalidadeAtraso}) "Nenhuma": a entrega atrasada vale a nota normal. */
public record SemPenalidade() implements IPenalidadeAtraso {
	@Override
	public BigDecimal aplicar(BigDecimal nota, long diasAtraso) {
		Objects.requireNonNull(nota);
		Validate.isTrue(diasAtraso > 0, RegraAtraso.SO_ATRASADAS);
		return nota;
	}
}
