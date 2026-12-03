package br.com.ajudanois.ajudanois.aplicacao.selecao.inscricao.spi;

import br.com.ajudanois.ajudanois.aplicacao.selecao.inscricao.InscricaoConsulta;
import br.com.ajudanois.ajudanois.aplicacao.selecao.inscricao.InscricaoProjecao;
import dev.sauloaraujo.d5.framework.aplicacao.spi.IAgregadoAplicacaoRepositorio;

public interface IInscricaoAplicacaoRepositorio
		extends IAgregadoAplicacaoRepositorio<InscricaoProjecao, InscricaoConsulta> {
}
