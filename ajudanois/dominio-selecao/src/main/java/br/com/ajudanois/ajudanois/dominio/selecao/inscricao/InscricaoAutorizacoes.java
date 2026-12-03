package br.com.ajudanois.ajudanois.dominio.selecao.inscricao;

import dev.sauloaraujo.d5.framework.dominio.impl.AgregadoAutorizacoes;

/**
 * Autorizações da inscrição (F03). Inclusão, alteração e exclusão genéricas ficam fechadas: a
 * inscrição só muda por inscrever e cancelar, e pela avaliação da F02.
 */
public final class InscricaoAutorizacoes extends AgregadoAutorizacoes<Inscricao> {
	private final boolean inscrever;
	private final boolean cancelar;

	public InscricaoAutorizacoes(boolean buscar, boolean inscrever, boolean cancelar) {
		super(false, buscar, false, false);
		this.inscrever = inscrever;
		this.cancelar = cancelar;
	}

	public boolean getInscrever() {
		return inscrever;
	}

	public boolean getCancelar() {
		return cancelar;
	}
}
