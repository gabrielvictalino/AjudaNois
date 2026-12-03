package br.com.ajudanois.ajudanois.aplicacao.sala.postagem;

import java.util.List;
import java.util.Objects;

import br.com.ajudanois.ajudanois.aplicacao.administrativo.sala.Pessoa;
import br.com.ajudanois.ajudanois.dominio.sala.postagem.PostagemAutorizacoes;

/**
 * Página de uma postagem: a postagem como no mural, o que quem está logado pode fazer com ela e, para
 * quem vê as leituras do comunicado (RN006), os alunos escolhidos e quem já leu.
 */
public record PostagemVisualizacao(PostagemProjecao postagem, PostagemAutorizacoes autorizacoes,
		List<Pessoa> destinatarios, List<Pessoa> leitores) {
	public PostagemVisualizacao {
		Objects.requireNonNull(postagem);
		Objects.requireNonNull(autorizacoes);
		destinatarios = List.copyOf(destinatarios);
		leitores = List.copyOf(leitores);
	}
}
