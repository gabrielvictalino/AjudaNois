package br.com.ajudanois.ajudanois.aplicacao.selecao.historico;

import br.com.ajudanois.ajudanois.aplicacao.selecao.historico.spi.IHistoricoAcademicoAplicacaoRepositorio;
import br.com.ajudanois.ajudanois.dominio.Email;
import br.com.ajudanois.ajudanois.dominio.selecao.historico.HistoricoAcademico;
import br.com.ajudanois.ajudanois.dominio.selecao.historico.HistoricoAcademicoAutorizacoes;
import br.com.ajudanois.ajudanois.dominio.selecao.historico.HistoricoAcademicoServico;
import dev.sauloaraujo.d5.framework.aplicacao.impl.AgregadoAplicacaoServicoAbstrato;

/**
 * Pesquisa dos históricos. Hoje ninguém tem autorização para ela (o aluno só vê o próprio histórico,
 * RN013); ela fica pronta para a avaliação dos candidatos pelo professor (F02).
 */
public final class HistoricoAcademicoAplicacaoServico extends
		AgregadoAplicacaoServicoAbstrato<Email, HistoricoAcademico, HistoricoAcademicoAutorizacoes, HistoricoAcademicoProjecao, HistoricoAcademicoConsulta> {
	public HistoricoAcademicoAplicacaoServico(IHistoricoAcademicoAplicacaoRepositorio repositorio,
			HistoricoAcademicoServico servico) {
		super(repositorio, servico);
	}
}
