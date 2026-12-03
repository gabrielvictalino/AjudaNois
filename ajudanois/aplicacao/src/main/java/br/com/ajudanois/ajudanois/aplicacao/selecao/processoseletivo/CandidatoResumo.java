package br.com.ajudanois.ajudanois.aplicacao.selecao.processoseletivo;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import br.com.ajudanois.ajudanois.aplicacao.administrativo.sala.Pessoa;
import br.com.ajudanois.ajudanois.dominio.selecao.inscricao.InscricaoIdentificador;
import br.com.ajudanois.ajudanois.dominio.selecao.inscricao.SituacaoInscricao;

/** Linha da lista de candidatos; os reprovados formam a lista de espera (RN014). */
public record CandidatoResumo(InscricaoIdentificador inscricao, Pessoa aluno, Optional<String> matricula,
		LocalDateTime inscritaEm, SituacaoInscricao situacao, List<String> salas) {
}
