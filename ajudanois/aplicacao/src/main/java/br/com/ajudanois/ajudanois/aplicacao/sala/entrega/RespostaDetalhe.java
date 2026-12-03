package br.com.ajudanois.ajudanois.aplicacao.sala.entrega;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import br.com.ajudanois.ajudanois.dominio.sala.atividade.TipoQuestao;

/**
 * Uma questão com a resposta do aluno e os pontos (RN007 e RN013). O gabarito vai vazio para o
 * aluno; o PDF é baixado pelo endereço do arquivo.
 */
public record RespostaDetalhe(int numero, String enunciado, TipoQuestao tipo, BigDecimal valor, List<String> opcoes,
		Set<Integer> gabarito, Set<Integer> marcadas, Optional<String> texto, Optional<String> arquivoNome,
		Optional<Long> arquivoTamanho, Optional<BigDecimal> pontos) {
}
