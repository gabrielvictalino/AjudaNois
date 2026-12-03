package br.com.ajudanois.ajudanois.aplicacao.sala.postagem.spi;

import br.com.ajudanois.ajudanois.aplicacao.sala.postagem.PostagemConsulta;
import br.com.ajudanois.ajudanois.aplicacao.sala.postagem.PostagemProjecao;
import br.com.ajudanois.ajudanois.dominio.sala.postagem.PostagemIdentificador;
import dev.sauloaraujo.d5.framework.aplicacao.spi.IAgregadoAplicacaoRepositorio;

public interface IPostagemAplicacaoRepositorio
		extends IAgregadoAplicacaoRepositorio<PostagemProjecao, PostagemConsulta> {
	/** A postagem como no mural, vista por quem está logado (o leitor). */
	PostagemProjecao buscarProjecao(PostagemIdentificador identificador, String leitor);
}
