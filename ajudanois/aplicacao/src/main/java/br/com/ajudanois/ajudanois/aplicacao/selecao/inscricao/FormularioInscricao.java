package br.com.ajudanois.ajudanois.aplicacao.selecao.inscricao;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import br.com.ajudanois.ajudanois.aplicacao.selecao.processoseletivo.PerguntaNumerada;
import br.com.ajudanois.ajudanois.dominio.selecao.processoseletivo.ProcessoSeletivoIdentificador;
import br.com.ajudanois.ajudanois.dominio.selecao.processoseletivo.SituacaoProcesso;

/**
 * Página do formulário de inscrição: o processo, a versão e as perguntas do formulário (RN010, RN012)
 * e os requisitos do aluno, com o motivo que o impede de se inscrever, se houver (RN001, RN008, RN009).
 */
public record FormularioInscricao(ProcessoSeletivoIdentificador processo, String titulo, String materiaCodigo,
		String materiaNome, String semestre, LocalDate inicio, LocalDate fim, SituacaoProcesso situacao,
		Optional<BigDecimal> notaMinima, Optional<String> descricao, int versaoFormulario,
		List<PerguntaNumerada> perguntas, boolean historicoValido, Optional<BigDecimal> media,
		Optional<String> impedimento, long tamanhoMaximoArquivo) {
}
