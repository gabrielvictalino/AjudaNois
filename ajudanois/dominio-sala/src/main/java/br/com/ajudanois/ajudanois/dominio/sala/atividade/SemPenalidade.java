package br.com.ajudanois.ajudanois.dominio.sala.atividade;

import java.math.BigDecimal;

/** A entrega atrasada vale a nota normal (RN015). */
final class SemPenalidade implements IPenalidadeAtraso {
	@Override
	public BigDecimal aplicar(BigDecimal nota, long diasAtraso, RegraAtraso regra) {
		return nota;
	}
}
