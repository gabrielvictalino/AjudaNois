package br.com.ajudanois.ajudanois.dominio.sala.postagem;

import dev.sauloaraujo.d5.framework.dominio.impl.AgregadoAutorizacoes;

/** O que quem está logado pode fazer com uma postagem do mural. */
public final class PostagemAutorizacoes extends AgregadoAutorizacoes<Postagem> {
	private final boolean fixar;
	private final boolean desafixar;
	private final boolean marcarComoLido;
	private final boolean verLeituras;

	public PostagemAutorizacoes(boolean incluir, boolean buscar, boolean alterar, boolean excluir, boolean fixar,
			boolean desafixar, boolean marcarComoLido, boolean verLeituras) {
		super(incluir, buscar, alterar, excluir);
		this.fixar = fixar;
		this.desafixar = desafixar;
		this.marcarComoLido = marcarComoLido;
		this.verLeituras = verLeituras;
	}

	public boolean getFixar() {
		return fixar;
	}

	public boolean getDesafixar() {
		return desafixar;
	}

	public boolean getMarcarComoLido() {
		return marcarComoLido;
	}

	/** RN006: o autor, os professores da sala e o coordenador veem quantas leituras o comunicado teve. */
	public boolean getVerLeituras() {
		return verLeituras;
	}
}
