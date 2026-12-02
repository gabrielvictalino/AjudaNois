package br.com.ajudanois.ajudanois.aplicacao.sala.tipopostagem;

import br.com.ajudanois.ajudanois.aplicacao.sala.tipopostagem.spi.ITipoPostagemAplicacaoRepositorio;
import br.com.ajudanois.ajudanois.dominio.sala.tipopostagem.TipoPostagem;
import br.com.ajudanois.ajudanois.dominio.sala.tipopostagem.TipoPostagemAutorizacoes;
import br.com.ajudanois.ajudanois.dominio.sala.tipopostagem.TipoPostagemIdentificador;
import br.com.ajudanois.ajudanois.dominio.sala.tipopostagem.TipoPostagemServico;

import dev.sauloaraujo.d5.framework.aplicacao.impl.AgregadoAplicacaoServicoAbstrato;

public final class TipoPostagemAplicacaoServico extends
		AgregadoAplicacaoServicoAbstrato<TipoPostagemIdentificador, TipoPostagem, TipoPostagemAutorizacoes, TipoPostagemProjecao, TipoPostagemConsulta> {
	public TipoPostagemAplicacaoServico(ITipoPostagemAplicacaoRepositorio repositorio, TipoPostagemServico servico) {
		super(repositorio, servico);
	}
}
