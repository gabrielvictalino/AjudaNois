package br.com.ajudanois.ajudanois.dominio.sala.tipopostagem;

import dev.sauloaraujo.d5.framework.dominio.impl.AgregadoAutorizacoes;

public final class TipoPostagemAutorizacoes extends AgregadoAutorizacoes<TipoPostagem> {
	private final boolean desativar;
	private final boolean reativar;

	public TipoPostagemAutorizacoes(boolean incluir, boolean buscar, boolean alterar, boolean excluir,
			boolean desativar, boolean reativar) {
		super(incluir, buscar, alterar, excluir);
		this.desativar = desativar;
		this.reativar = reativar;
	}

	public boolean getDesativar() {
		return desativar;
	}

	public boolean getReativar() {
		return reativar;
	}
}
