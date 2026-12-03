package br.com.ajudanois.ajudanois.dominio.sala.chamada;

import java.util.Objects;
import java.util.Optional;

import org.apache.commons.lang3.Validate;

import br.com.ajudanois.ajudanois.dominio.Email;

/**
 * Presença de um aluno numa sala: presenças sobre chamadas encerradas que contam para ele (RN009 e
 * RN010). Sem chamadas encerradas, não há percentual.
 */
public record Frequencia(Email aluno, int presencas, int chamadas) {
	public Frequencia {
		Objects.requireNonNull(aluno);
		Validate.isTrue(presencas >= 0 && chamadas >= 0 && presencas <= chamadas,
				"As presenças vão de zero ao número de chamadas encerradas");
	}

	/** Percentual arredondado para o inteiro mais próximo. */
	public Optional<Integer> percentual() {
		return chamadas == 0 ? Optional.empty() : Optional.of(Math.round(presencas * 100f / chamadas));
	}
}
