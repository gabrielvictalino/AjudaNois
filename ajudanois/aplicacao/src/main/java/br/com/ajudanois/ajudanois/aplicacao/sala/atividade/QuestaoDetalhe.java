package br.com.ajudanois.ajudanois.aplicacao.sala.atividade;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;

import br.com.ajudanois.ajudanois.dominio.sala.atividade.TipoQuestao;

/** Questão como aparece na tela; o gabarito vai vazio para o aluno (RN013). */
public record QuestaoDetalhe(int numero, String enunciado, TipoQuestao tipo, BigDecimal pontos, List<String> opcoes,
		Set<Integer> gabarito) {
}
