package br.com.ajudanois.ajudanois.aplicacao.selecao.processoseletivo;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import br.com.ajudanois.ajudanois.aplicacao.administrativo.sala.Pessoa;
import br.com.ajudanois.ajudanois.dominio.selecao.inscricao.InscricaoIdentificador;
import br.com.ajudanois.ajudanois.dominio.selecao.inscricao.SituacaoInscricao;
import br.com.ajudanois.ajudanois.dominio.selecao.processoseletivo.ProcessoSeletivoAutorizacoes;
import br.com.ajudanois.ajudanois.dominio.selecao.processoseletivo.ProcessoSeletivoIdentificador;
import br.com.ajudanois.ajudanois.dominio.selecao.processoseletivo.SituacaoProcesso;

/** Página de avaliação do candidato: respostas, histórico e salas do processo (RN010 a RN013). */
public record CandidatoDetalhes(ProcessoSeletivoIdentificador processo, String titulo, SituacaoProcesso situacao,
		int vagas, int vagasPreenchidas, InscricaoIdentificador inscricao, Pessoa aluno, Optional<String> matricula,
		LocalDateTime inscritaEm, SituacaoInscricao situacaoInscricao, int versaoFormulario,
		List<RespostaDetalhe> respostas, Optional<HistoricoDetalhe> historico, List<SalaDoProcesso> salas,
		List<String> salasAlocadas, ProcessoSeletivoAutorizacoes autorizacoes) {
}
