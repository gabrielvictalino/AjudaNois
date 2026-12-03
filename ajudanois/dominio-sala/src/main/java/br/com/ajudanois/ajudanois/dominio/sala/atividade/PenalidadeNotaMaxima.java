package br.com.ajudanois.ajudanois.dominio.sala.atividade;

import java.math.BigDecimal;

/** A entrega atrasada vale no máximo uma nota fixa, não importa quantos dias (RN015). */
final class PenalidadeNotaMaxima implements IPenalidadeAtraso {
	@Override
	public BigDecimal aplicar(BigDecimal nota, long diasAtraso, RegraAtraso regra) {
		return nota.min(regra.notaMaxima().orElseThrow());
	}
}
