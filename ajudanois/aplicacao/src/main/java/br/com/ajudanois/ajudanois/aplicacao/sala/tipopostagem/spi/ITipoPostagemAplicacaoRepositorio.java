package br.com.ajudanois.ajudanois.aplicacao.sala.tipopostagem.spi;

import br.com.ajudanois.ajudanois.aplicacao.sala.tipopostagem.TipoPostagemConsulta;
import br.com.ajudanois.ajudanois.aplicacao.sala.tipopostagem.TipoPostagemProjecao;

import dev.sauloaraujo.d5.framework.aplicacao.spi.IAgregadoAplicacaoRepositorio;

public interface ITipoPostagemAplicacaoRepositorio
		extends IAgregadoAplicacaoRepositorio<TipoPostagemProjecao, TipoPostagemConsulta> {
}
