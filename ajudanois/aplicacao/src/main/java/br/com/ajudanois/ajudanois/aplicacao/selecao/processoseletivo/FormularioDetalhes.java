package br.com.ajudanois.ajudanois.aplicacao.selecao.processoseletivo;

import java.util.List;

import br.com.ajudanois.ajudanois.dominio.selecao.processoseletivo.ProcessoSeletivoAutorizacoes;
import br.com.ajudanois.ajudanois.dominio.selecao.processoseletivo.ProcessoSeletivoIdentificador;
import br.com.ajudanois.ajudanois.dominio.selecao.processoseletivo.SituacaoProcesso;

/** Página de montagem do formulário: bloqueado enquanto houver inscritos (RN009). */
public record FormularioDetalhes(ProcessoSeletivoIdentificador identificador, String titulo,
		SituacaoProcesso situacao, int versao, List<PerguntaNumerada> perguntas, boolean bloqueado,
		ProcessoSeletivoAutorizacoes autorizacoes) {
}
