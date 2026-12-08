package br.com.ajudanois.ajudanois.aplicacao.sala.postagem;

import java.util.Objects;

import br.com.ajudanois.ajudanois.dominio.sala.postagem.PostagemAutorizacoes;

/** Página de uma postagem: a postagem como no mural e o que quem está logado pode fazer com ela. */
public record PostagemVisualizacao(PostagemProjecao postagem, PostagemAutorizacoes autorizacoes) {
	public PostagemVisualizacao {
		Objects.requireNonNull(postagem);
		Objects.requireNonNull(autorizacoes);
	}
}
