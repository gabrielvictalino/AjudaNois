package br.com.ajudanois.ajudanois.dominio.sala.atividade;

import java.math.BigDecimal;
import java.util.Objects;

import org.apache.commons.lang3.Validate;

import dev.sauloaraujo.d5.framework.dominio.IObjetoValor;

/**
 * Nota de uma entrega corrigida (RN002 e RN015): a nota calculada pelos pontos, o desconto da
 * penalidade de atraso e a nota final, todas de 0 a 10 com duas casas.
 */
public record Nota(BigDecimal calculada, BigDecimal desconto, BigDecimal valor, long diasAtraso)
		implements IObjetoValor {
	public Nota {
		Objects.requireNonNull(calculada);
		Objects.requireNonNull(desconto);
		Objects.requireNonNull(valor);
		Validate.isTrue(diasAtraso >= 0, "Dias de atraso negativos");
		Validate.isTrue(valor.signum() >= 0 && valor.compareTo(BigDecimal.TEN) <= 0, "A nota vai de 0 a 10");
	}

	public boolean atrasada() {
		return diasAtraso > 0;
	}
}
