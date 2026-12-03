package br.com.ajudanois.ajudanois.aplicacao.sala.avaliacaoavulsa.spi;

import br.com.ajudanois.ajudanois.aplicacao.sala.avaliacaoavulsa.AvaliacaoAvulsaConsulta;
import br.com.ajudanois.ajudanois.aplicacao.sala.avaliacaoavulsa.AvaliacaoAvulsaProjecao;
import dev.sauloaraujo.d5.framework.aplicacao.spi.IAgregadoAplicacaoRepositorio;

public interface IAvaliacaoAvulsaAplicacaoRepositorio
		extends IAgregadoAplicacaoRepositorio<AvaliacaoAvulsaProjecao, AvaliacaoAvulsaConsulta> {
}
