package br.com.ajudanois.ajudanois.aplicacao.sala.atividade.spi;

import br.com.ajudanois.ajudanois.aplicacao.sala.atividade.AtividadeConsulta;
import br.com.ajudanois.ajudanois.aplicacao.sala.atividade.AtividadeProjecao;
import dev.sauloaraujo.d5.framework.aplicacao.spi.IAgregadoAplicacaoRepositorio;

public interface IAtividadeAplicacaoRepositorio
		extends IAgregadoAplicacaoRepositorio<AtividadeProjecao, AtividadeConsulta> {
}
