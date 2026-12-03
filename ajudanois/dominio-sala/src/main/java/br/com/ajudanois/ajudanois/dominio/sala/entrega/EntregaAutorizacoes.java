package br.com.ajudanois.ajudanois.dominio.sala.entrega;

import dev.sauloaraujo.d5.framework.dominio.impl.AgregadoAutorizacoes;

/**
 * O que quem está logado pode fazer com uma entrega. Só o próprio aluno e quem gerencia a sala a veem
 * (RN013); só quem gerencia corrige (RN007 e RN008). A entrega não é alterada nem excluída (RN004).
 */
public final class EntregaAutorizacoes extends AgregadoAutorizacoes<Entrega> {
	private final boolean corrigir;

	public EntregaAutorizacoes(boolean incluir, boolean buscar, boolean corrigir) {
		super(incluir, buscar, false, false);
		this.corrigir = corrigir;
	}

	/** Dar ou revisar os pontos das questões escritas e de PDF (RN007 e RN008). */
	public boolean getCorrigir() {
		return corrigir;
	}
}
