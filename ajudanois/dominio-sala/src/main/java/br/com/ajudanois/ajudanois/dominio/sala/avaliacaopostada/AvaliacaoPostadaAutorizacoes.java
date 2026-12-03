package br.com.ajudanois.ajudanois.dominio.sala.avaliacaopostada;

import dev.sauloaraujo.d5.framework.dominio.impl.AgregadoAutorizacoes;

/**
 * Autorizações da avaliação postada. Ninguém busca a avaliação inteira, que guarda os autores das
 * respostas: o professor e a coordenação acompanham pela leitura anônima (RN007 e RN008).
 */
public final class AvaliacaoPostadaAutorizacoes extends AgregadoAutorizacoes<AvaliacaoPostada> {
	private final boolean acompanhar;
	private final boolean responder;

	public AvaliacaoPostadaAutorizacoes(boolean incluir, boolean buscar, boolean alterar, boolean excluir,
			boolean acompanhar, boolean responder) {
		super(incluir, buscar, alterar, excluir);
		this.acompanhar = acompanhar;
		this.responder = responder;
	}

	public boolean getAcompanhar() {
		return acompanhar;
	}

	public boolean getResponder() {
		return responder;
	}
}
