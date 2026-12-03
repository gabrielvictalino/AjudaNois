package br.com.ajudanois.ajudanois.dominio.sala.avaliacaoavulsa;

import dev.sauloaraujo.d5.framework.dominio.impl.AgregadoAutorizacoes;

public final class AvaliacaoAvulsaAutorizacoes extends AgregadoAutorizacoes<AvaliacaoAvulsa> {
	private final boolean ocultar;

	public AvaliacaoAvulsaAutorizacoes(boolean incluir, boolean buscar, boolean alterar, boolean excluir,
			boolean ocultar) {
		super(incluir, buscar, alterar, excluir);
		this.ocultar = ocultar;
	}

	public boolean getOcultar() {
		return ocultar;
	}
}
