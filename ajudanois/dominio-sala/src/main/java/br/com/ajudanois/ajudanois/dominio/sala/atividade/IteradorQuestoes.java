package br.com.ajudanois.ajudanois.dominio.sala.atividade;

import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;

/**
 * Iterator das questões da atividade (RN002): percorre as questões na ordem, dando também o número
 * de cada uma, sem expor a lista. A entrega usa o número para casar cada resposta com a sua questão.
 */
public final class IteradorQuestoes implements Iterator<IteradorQuestoes.QuestaoNumerada> {
	/** A questão e a posição dela na atividade, começando em 0. */
	public record QuestaoNumerada(int indice, Questao questao) {
		/** O número que a pessoa vê, começando em 1. */
		public int numero() {
			return indice + 1;
		}
	}

	private final List<Questao> questoes;
	private int proxima;

	IteradorQuestoes(List<Questao> questoes) {
		this.questoes = Objects.requireNonNull(questoes);
	}

	@Override
	public boolean hasNext() {
		return proxima < questoes.size();
	}

	@Override
	public QuestaoNumerada next() {
		if (!hasNext()) {
			throw new NoSuchElementException("Não há mais questões na atividade");
		}
		var atual = new QuestaoNumerada(proxima, questoes.get(proxima));
		proxima++;
		return atual;
	}
}
