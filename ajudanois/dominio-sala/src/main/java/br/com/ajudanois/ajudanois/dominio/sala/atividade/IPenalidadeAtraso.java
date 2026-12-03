package br.com.ajudanois.ajudanois.dominio.sala.atividade;

import java.math.BigDecimal;

/**
 * Strategy da penalidade por atraso (RN015): cada penalidade calcula a nota final da entrega
 * atrasada a partir da nota calculada pelos pontos, sem {@code if} espalhado pela atividade.
 */
public interface IPenalidadeAtraso {
	/**
	 * A nota final, de 0 a 10, com duas casas.
	 *
	 * @param nota       a nota calculada pelos pontos (RN002)
	 * @param diasAtraso dias de atraso, pelo menos 1
	 * @param regra      a regra de atraso da atividade, com o percentual ou a nota máxima
	 */
	BigDecimal aplicar(BigDecimal nota, long diasAtraso, RegraAtraso regra);
}
