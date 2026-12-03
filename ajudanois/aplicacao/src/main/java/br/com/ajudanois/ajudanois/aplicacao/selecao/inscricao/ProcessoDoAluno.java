package br.com.ajudanois.ajudanois.aplicacao.selecao.inscricao;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import br.com.ajudanois.ajudanois.dominio.selecao.processoseletivo.ProcessoSeletivoIdentificador;
import br.com.ajudanois.ajudanois.dominio.selecao.processoseletivo.SituacaoProcesso;

/** Linha da página "Processos abertos": o processo e a inscrição do aluno nele, se houver (F03, RN007). */
public record ProcessoDoAluno(ProcessoSeletivoIdentificador identificador, String titulo, String materiaCodigo,
		String materiaNome, String semestre, int vagas, LocalDate inicio, LocalDate fim, Optional<BigDecimal> notaMinima,
		SituacaoProcesso situacao, Optional<MinhaInscricao> minhaInscricao) {
}
