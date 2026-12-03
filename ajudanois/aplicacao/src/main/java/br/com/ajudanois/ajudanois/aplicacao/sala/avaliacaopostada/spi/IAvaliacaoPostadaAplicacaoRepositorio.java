package br.com.ajudanois.ajudanois.aplicacao.sala.avaliacaopostada.spi;

import br.com.ajudanois.ajudanois.aplicacao.sala.avaliacaopostada.AvaliacaoPostadaConsulta;
import br.com.ajudanois.ajudanois.aplicacao.sala.avaliacaopostada.AvaliacaoPostadaProjecao;
import dev.sauloaraujo.d5.framework.aplicacao.spi.IAgregadoAplicacaoRepositorio;

public interface IAvaliacaoPostadaAplicacaoRepositorio
		extends IAgregadoAplicacaoRepositorio<AvaliacaoPostadaProjecao, AvaliacaoPostadaConsulta> {
}
