package br.com.ajudanois.ajudanois.aplicacao.selecao.historico.spi;

import br.com.ajudanois.ajudanois.aplicacao.selecao.historico.HistoricoAcademicoConsulta;
import br.com.ajudanois.ajudanois.aplicacao.selecao.historico.HistoricoAcademicoProjecao;
import dev.sauloaraujo.d5.framework.aplicacao.spi.IAgregadoAplicacaoRepositorio;

public interface IHistoricoAcademicoAplicacaoRepositorio
		extends IAgregadoAplicacaoRepositorio<HistoricoAcademicoProjecao, HistoricoAcademicoConsulta> {
}
