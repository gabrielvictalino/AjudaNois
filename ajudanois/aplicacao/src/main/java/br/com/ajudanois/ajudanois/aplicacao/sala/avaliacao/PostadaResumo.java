package br.com.ajudanois.ajudanois.aplicacao.sala.avaliacao;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import br.com.ajudanois.ajudanois.dominio.sala.avaliacaopostada.SituacaoAvaliacaoPostada;

/** RN007: resumo do acompanhamento de uma avaliação postada. */
public record PostadaResumo(String identificador, String sala, String salaNome, String titulo,
		LocalDateTime postadaEm, LocalDate prazo, SituacaoAvaliacaoPostada situacao, long respondentes, int alunosAtivos,
		List<MediaLida> medias) {
}
