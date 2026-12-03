package br.com.ajudanois.ajudanois.aplicacao.sala.avaliacao;

import java.util.List;
import java.util.Optional;

/** RN007 e RN008: acompanhamento da avaliação postada, com as respostas anônimas. */
public record AcompanhamentoLido(PostadaResumo resumo, Optional<String> instrucoes, List<AvaliacaoLida> respostas) {
}
