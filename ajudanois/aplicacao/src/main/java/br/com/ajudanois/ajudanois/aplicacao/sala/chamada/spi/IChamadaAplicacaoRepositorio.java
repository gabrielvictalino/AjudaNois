package br.com.ajudanois.ajudanois.aplicacao.sala.chamada.spi;

import br.com.ajudanois.ajudanois.aplicacao.sala.chamada.ChamadaConsulta;
import br.com.ajudanois.ajudanois.aplicacao.sala.chamada.ChamadaProjecao;
import dev.sauloaraujo.d5.framework.aplicacao.spi.IAgregadoAplicacaoRepositorio;

public interface IChamadaAplicacaoRepositorio extends IAgregadoAplicacaoRepositorio<ChamadaProjecao, ChamadaConsulta> {
}
