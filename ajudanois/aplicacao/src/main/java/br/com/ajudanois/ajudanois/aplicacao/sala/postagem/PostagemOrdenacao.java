package br.com.ajudanois.ajudanois.aplicacao.sala.postagem;

import dev.sauloaraujo.d5.framework.aplicacao.IOrdenacao;

/**
 * Ordenações do mural. Sem ordenação informada, vale a do mural (RN013): os comunicados fixados
 * primeiro e, depois, da mais recente para a mais antiga.
 */
public enum PostagemOrdenacao implements IOrdenacao<PostagemProjecao> {
	PUBLICACAO, TITULO
}
