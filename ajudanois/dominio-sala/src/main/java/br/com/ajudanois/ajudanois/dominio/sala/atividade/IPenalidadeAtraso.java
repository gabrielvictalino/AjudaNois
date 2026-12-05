package br.com.ajudanois.ajudanois.dominio.sala.atividade;

import java.math.BigDecimal;

/**
 * Padrão de projeto Strategy (RN015 da F05): cada penalidade por atraso é uma estratégia de cálculo
 * da nota final. A {@link RegraAtraso} escolhe a estratégia pela penalidade que o professor ou o
 * monitor marcou e só pede a ela o cálculo, sem saber como cada uma desconta a nota. Uma penalidade
 * nova é só uma implementação nova desta interface.
 */
public interface IPenalidadeAtraso {
	/**
	 * A nota final da entrega atrasada, de 0 a 10, a partir da nota calculada pelos pontos.
	 *
	 * @param nota a nota calculada pelos pontos, de 0 a 10.
	 * @param diasAtraso os dias de atraso, contando cada período de 24 horas iniciado depois do prazo.
	 */
	BigDecimal aplicar(BigDecimal nota, long diasAtraso);
}
