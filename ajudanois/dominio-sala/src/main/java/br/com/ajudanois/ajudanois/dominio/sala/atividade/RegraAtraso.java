package br.com.ajudanois.ajudanois.dominio.sala.atividade;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.Optional;

import org.apache.commons.lang3.Validate;

import dev.sauloaraujo.d5.framework.dominio.IObjetoValor;

/**
 * Regras de atraso da atividade (RN005, RN015 e RN016): se aceita entregas atrasadas, a penalidade
 * escolhida e, conforme ela, o percentual por dia ou a nota máxima, além do prazo final opcional.
 */
public record RegraAtraso(boolean aceita, TipoPenalidade penalidade, Optional<Integer> percentualPorDia,
		Optional<BigDecimal> notaMaxima, Optional<LocalDateTime> prazoFinal) implements IObjetoValor {
	public static final int PERCENTUAL_MINIMO = 1;
	public static final int PERCENTUAL_MAXIMO = 100;
	public static final BigDecimal NOTA_MAXIMA_LIMITE = BigDecimal.TEN;

	public static final String NAO_ACEITA_COM_REGRAS = "Sem aceitar atrasos, a atividade não tem penalidade nem prazo final";
	public static final String PERCENTUAL_OBRIGATORIO = "Informe o percentual por dia de atraso, de 1 a 100";
	public static final String PERCENTUAL_FORA = "O percentual por dia de atraso é um número inteiro de 1 a 100";
	public static final String NOTA_MAXIMA_OBRIGATORIA = "Informe a nota máxima com atraso, de 0 a 10";
	public static final String NOTA_MAXIMA_FORA = "A nota máxima com atraso vai de 0 a 10";
	public static final String PERCENTUAL_INDEVIDO = "Só a penalidade por dia tem percentual";
	public static final String NOTA_MAXIMA_INDEVIDA = "Só a penalidade de nota máxima tem nota máxima";

	public RegraAtraso {
		Objects.requireNonNull(penalidade);
		Objects.requireNonNull(percentualPorDia);
		Objects.requireNonNull(notaMaxima);
		Objects.requireNonNull(prazoFinal);
		if (!aceita) {
			Validate.isTrue(penalidade == TipoPenalidade.NENHUMA && percentualPorDia.isEmpty()
					&& notaMaxima.isEmpty() && prazoFinal.isEmpty(), NAO_ACEITA_COM_REGRAS);
		}
		if (penalidade == TipoPenalidade.PERCENTUAL_POR_DIA) {
			Validate.isTrue(percentualPorDia.isPresent(), PERCENTUAL_OBRIGATORIO);
			Validate.isTrue(percentualPorDia.get() >= PERCENTUAL_MINIMO && percentualPorDia.get() <= PERCENTUAL_MAXIMO,
					PERCENTUAL_FORA);
		} else {
			Validate.isTrue(percentualPorDia.isEmpty(), PERCENTUAL_INDEVIDO);
		}
		if (penalidade == TipoPenalidade.NOTA_MAXIMA) {
			Validate.isTrue(notaMaxima.isPresent(), NOTA_MAXIMA_OBRIGATORIA);
			Validate.isTrue(notaMaxima.get().signum() >= 0 && notaMaxima.get().compareTo(NOTA_MAXIMA_LIMITE) <= 0
					&& notaMaxima.get().stripTrailingZeros().scale() <= 2, NOTA_MAXIMA_FORA);
		} else {
			Validate.isTrue(notaMaxima.isEmpty(), NOTA_MAXIMA_INDEVIDA);
		}
		prazoFinal = prazoFinal.map(momento -> momento.withSecond(0).withNano(0));
	}

	/** RN005: a atividade não recebe entregas depois do prazo. */
	public static RegraAtraso naoAceita() {
		return new RegraAtraso(false, TipoPenalidade.NENHUMA, Optional.empty(), Optional.empty(), Optional.empty());
	}

	/**
	 * RN015: a nota final da entrega atrasada, de 0 a 10. Sem penalidade vale a nota normal; por dia, a
	 * nota perde o percentual a cada dia de atraso, nunca abaixo de zero; com nota máxima, vale no
	 * máximo a nota fixa.
	 */
	public BigDecimal aplicar(BigDecimal nota, long diasAtraso) {
		Objects.requireNonNull(nota);
		Validate.isTrue(diasAtraso > 0, "A penalidade só vale para entregas atrasadas");
		return switch (penalidade) {
			case NENHUMA -> nota;
			case PERCENTUAL_POR_DIA -> {
				var perda = BigDecimal.valueOf(percentualPorDia.orElseThrow()).multiply(BigDecimal.valueOf(diasAtraso));
				var fator = BigDecimal.valueOf(100).subtract(perda).max(BigDecimal.ZERO);
				yield nota.multiply(fator).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
			}
			case NOTA_MAXIMA -> nota.min(notaMaxima.orElseThrow());
		};
	}

	/** RN017: as regras que ficam bloqueadas depois da primeira entrega atrasada (todas, menos o prazo final). */
	public boolean mesmasRegras(RegraAtraso outra) {
		Objects.requireNonNull(outra);
		return aceita == outra.aceita && penalidade == outra.penalidade
				&& percentualPorDia.equals(outra.percentualPorDia)
				&& notaMaxima.map(BigDecimal::stripTrailingZeros).equals(outra.notaMaxima.map(BigDecimal::stripTrailingZeros));
	}

	/** RN017: o prazo final novo não antecipa o atual (sem prazo final, os atrasos não têm limite). */
	public boolean prorrogaOuMantemPrazoFinal(RegraAtraso nova) {
		Objects.requireNonNull(nova);
		if (nova.prazoFinal.isEmpty()) {
			return true;
		}
		return prazoFinal.isPresent() && !nova.prazoFinal.get().isBefore(prazoFinal.get());
	}
}
