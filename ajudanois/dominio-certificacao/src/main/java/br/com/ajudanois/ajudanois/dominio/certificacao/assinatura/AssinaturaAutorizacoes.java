package br.com.ajudanois.ajudanois.dominio.certificacao.assinatura;

import dev.sauloaraujo.d5.framework.dominio.impl.AgregadoAutorizacoes;

/** O que quem está logado pode fazer com a assinatura: tudo é da coordenação (RN001 e RN002). */
public final class AssinaturaAutorizacoes extends AgregadoAutorizacoes<Assinatura> {
	private final boolean removerImagem;

	public AssinaturaAutorizacoes(boolean incluir, boolean buscar, boolean alterar, boolean excluir,
			boolean removerImagem) {
		super(incluir, buscar, alterar, excluir);
		this.removerImagem = removerImagem;
	}

	public boolean getRemoverImagem() {
		return removerImagem;
	}
}
