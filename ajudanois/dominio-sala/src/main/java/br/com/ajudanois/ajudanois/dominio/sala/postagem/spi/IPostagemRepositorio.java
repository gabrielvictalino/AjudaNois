package br.com.ajudanois.ajudanois.dominio.sala.postagem.spi;

import br.com.ajudanois.ajudanois.dominio.sala.postagem.Postagem;
import br.com.ajudanois.ajudanois.dominio.sala.postagem.PostagemIdentificador;
import dev.sauloaraujo.d5.framework.dominio.spi.IAgregadoRepositorio;

/** Repositório das postagens do mural. As pesquisas do mural ficam no repositório de aplicação. */
public interface IPostagemRepositorio extends IAgregadoRepositorio<PostagemIdentificador, Postagem> {
}
