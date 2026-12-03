package br.com.ajudanois.ajudanois.dominio.comunicacao.mensagem;

import dev.sauloaraujo.d5.framework.dominio.impl.AgregadoAutorizacoes;

/**
 * O que quem está logado pode fazer com uma mensagem: alterar é editar (RN007), excluir é apagar
 * (RN008) e ocultar é a moderação (RN011).
 */
public final class MensagemAutorizacoes extends AgregadoAutorizacoes<Mensagem> {
	private final boolean ocultar;

	public MensagemAutorizacoes(boolean incluir, boolean buscar, boolean alterar, boolean excluir, boolean ocultar) {
		super(incluir, buscar, alterar, excluir);
		this.ocultar = ocultar;
	}

	public boolean getOcultar() {
		return ocultar;
	}
}
