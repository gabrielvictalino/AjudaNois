package br.com.ajudanois.ajudanois.dominio.sala.atividade;

import java.util.Objects;

/** A questão e a posição dela na atividade, começando em 0 (RN002). */
public record QuestaoNumerada(int indice, Questao questao) {
	public QuestaoNumerada {
		Objects.requireNonNull(questao);
	}

	/** O número que a pessoa vê, começando em 1. */
	public int numero() {
		return indice + 1;
	}
}
