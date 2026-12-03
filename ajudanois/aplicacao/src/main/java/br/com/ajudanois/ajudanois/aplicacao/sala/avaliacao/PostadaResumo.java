package br.com.ajudanois.ajudanois.aplicacao.sala.avaliacao;

import java.time.LocalDate;
import java.util.List;

import br.com.ajudanois.ajudanois.dominio.sala.avaliacaopostada.SituacaoAvaliacaoPostada;

/** RN007: resumo do acompanhamento de uma avaliação postada. */
public record PostadaResumo(String identificador, String sala, String salaNome, String titulo, LocalDate prazo,
		SituacaoAvaliacaoPostada situacao, long respondentes, int alunosAtivos, List<MediaLida> medias) {
}
