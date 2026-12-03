package br.com.ajudanois.ajudanois.aplicacao.selecao.processoseletivo;

import java.util.List;
import java.util.Objects;

import br.com.ajudanois.ajudanois.dominio.selecao.processoseletivo.TipoPergunta;

/** Pergunta do formulário com o número dado pelo iterador (RN007). */
public record PerguntaNumerada(int numero, String enunciado, TipoPergunta tipo, boolean obrigatoria,
		List<String> opcoes) {
	public PerguntaNumerada {
		Objects.requireNonNull(enunciado);
		Objects.requireNonNull(tipo);
		opcoes = List.copyOf(opcoes);
	}
}
