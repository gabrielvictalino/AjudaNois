package br.com.ajudanois.ajudanois.dominio.comunicacao.conversa.spi;

import java.util.Optional;

import br.com.ajudanois.ajudanois.dominio.comunicacao.conversa.PostagemDoMural;
import br.com.ajudanois.ajudanois.dominio.comunicacao.conversa.PostagemReferencia;

/** As postagens do mural (F06) a que os comentários se referem (RN003). */
public interface IPostagensDoMural {
	/** A postagem, a atividade, a chamada ou a avaliação postada da referência, se ela existe. */
	Optional<PostagemDoMural> buscar(PostagemReferencia referencia);
}
