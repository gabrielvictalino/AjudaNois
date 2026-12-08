package br.com.ajudanois.ajudanois.aplicacao.sala.avaliacao;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;

import br.com.ajudanois.ajudanois.dominio.sala.avaliacaopostada.SituacaoAvaliacaoPostada;

/** RN005: a avaliação postada como o aluno a vê, com a indicação de que já respondeu. */
public record PostadaParaAluno(String identificador, String titulo, LocalDateTime postadaEm, LocalDate prazo,
		Optional<String> instrucoes, SituacaoAvaliacaoPostada situacao, boolean respondida) {
}
