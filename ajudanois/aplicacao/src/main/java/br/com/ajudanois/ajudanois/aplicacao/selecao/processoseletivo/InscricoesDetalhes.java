package br.com.ajudanois.ajudanois.aplicacao.selecao.processoseletivo;

import java.util.List;

import br.com.ajudanois.ajudanois.dominio.selecao.processoseletivo.ProcessoSeletivoAutorizacoes;
import br.com.ajudanois.ajudanois.dominio.selecao.processoseletivo.ProcessoSeletivoIdentificador;
import br.com.ajudanois.ajudanois.dominio.selecao.processoseletivo.SituacaoProcesso;

/** Página dos candidatos do processo (RN010, RN014, RN015). */
public record InscricoesDetalhes(ProcessoSeletivoIdentificador identificador, String titulo,
		SituacaoProcesso situacao, int vagas, int vagasPreenchidas, List<CandidatoResumo> candidatos,
		ProcessoSeletivoAutorizacoes autorizacoes) {
}
