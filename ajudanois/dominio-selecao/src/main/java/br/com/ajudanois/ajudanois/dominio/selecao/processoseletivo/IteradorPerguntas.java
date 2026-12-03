package br.com.ajudanois.ajudanois.dominio.selecao.processoseletivo;

import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;

import org.apache.commons.lang3.Validate;

/**
 * Padrão Iterator: percorre as perguntas do formulário na ordem em que o aluno as responde, sem
 * expor a lista guardada pelo {@link Formulario}. Também diz o número (a partir de 1) da pergunta
 * devolvida por último, que é como as respostas da inscrição (F03) apontam para a pergunta.
 */
public final class IteradorPerguntas implements Iterator<Pergunta> {
	public static final String SEM_PERGUNTA_ATUAL = "Nenhuma pergunta foi percorrida ainda";

	private final List<Pergunta> perguntas;
	private int proxima;

	IteradorPerguntas(List<Pergunta> perguntas) {
		this.perguntas = Objects.requireNonNull(perguntas);
	}

	@Override
	public boolean hasNext() {
		return proxima < perguntas.size();
	}

	@Override
	public Pergunta next() {
		if (!hasNext()) {
			throw new NoSuchElementException("O formulário não tem mais perguntas");
		}
		return perguntas.get(proxima++);
	}

	/** Número da pergunta devolvida pelo último {@link #next()}, a partir de 1. */
	public int getNumero() {
		Validate.validState(proxima > 0, SEM_PERGUNTA_ATUAL);
		return proxima;
	}
}
