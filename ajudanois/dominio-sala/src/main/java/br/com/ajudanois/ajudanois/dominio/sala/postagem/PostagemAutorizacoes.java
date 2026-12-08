package br.com.ajudanois.ajudanois.dominio.sala.postagem;

import dev.sauloaraujo.d5.framework.dominio.impl.AgregadoAutorizacoes;

/** O que quem está logado pode fazer com uma postagem do mural. */
public final class PostagemAutorizacoes extends AgregadoAutorizacoes<Postagem> {
	private final boolean fixar;
	private final boolean desafixar;

	public PostagemAutorizacoes(boolean incluir, boolean buscar, boolean alterar, boolean excluir, boolean fixar,
			boolean desafixar) {
		super(incluir, buscar, alterar, excluir);
		this.fixar = fixar;
		this.desafixar = desafixar;
	}

	public boolean getFixar() {
		return fixar;
	}

	public boolean getDesafixar() {
		return desafixar;
	}
}
