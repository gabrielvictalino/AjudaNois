package br.com.ajudanois.ajudanois.aplicacao.sala.entrega.spi;

import br.com.ajudanois.ajudanois.aplicacao.sala.entrega.EntregaConsulta;
import br.com.ajudanois.ajudanois.aplicacao.sala.entrega.EntregaProjecao;
import dev.sauloaraujo.d5.framework.aplicacao.spi.IAgregadoAplicacaoRepositorio;

public interface IEntregaAplicacaoRepositorio extends IAgregadoAplicacaoRepositorio<EntregaProjecao, EntregaConsulta> {
}
