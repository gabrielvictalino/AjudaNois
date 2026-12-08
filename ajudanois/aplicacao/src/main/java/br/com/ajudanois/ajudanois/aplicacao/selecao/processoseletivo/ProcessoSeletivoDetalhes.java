package br.com.ajudanois.ajudanois.aplicacao.selecao.processoseletivo;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import br.com.ajudanois.ajudanois.aplicacao.administrativo.sala.Pessoa;
import br.com.ajudanois.ajudanois.aplicacao.selecao.inscricao.MinhaInscricao;
import br.com.ajudanois.ajudanois.dominio.administrativo.materia.MateriaIdentificador;
import br.com.ajudanois.ajudanois.dominio.selecao.processoseletivo.ProcessoSeletivoAutorizacoes;
import br.com.ajudanois.ajudanois.dominio.selecao.processoseletivo.ProcessoSeletivoIdentificador;
import br.com.ajudanois.ajudanois.dominio.selecao.processoseletivo.SituacaoProcesso;

/** Página do processo seletivo; para o aluno, traz a inscrição dele, se houver (F03, RN013). */
public record ProcessoSeletivoDetalhes(ProcessoSeletivoIdentificador identificador, String titulo,
		MateriaIdentificador materia, String materiaCodigo, String materiaNome, String semestre, int vagas,
		LocalDate inicio, LocalDate fim, List<SalaDoProcesso> salas, Optional<BigDecimal> notaMinima,
		Optional<String> descricao, Pessoa responsavel, SituacaoProcesso situacao, int versaoFormulario,
		List<PerguntaNumerada> perguntas, long candidatos, int vagasPreenchidas, long aguardando,
		Optional<MinhaInscricao> minhaInscricao, ProcessoSeletivoAutorizacoes autorizacoes) {
}
