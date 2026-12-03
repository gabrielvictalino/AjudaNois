package br.com.ajudanois.ajudanois.dominio.certificacao.certificado;

import dev.sauloaraujo.d5.framework.dominio.impl.AgregadoAutorizacoes;

/**
 * O que quem está logado pode fazer com um certificado. Ninguém inclui, altera nem exclui: o
 * certificado nasce da geração (RN006) e muda só pelas ações abaixo.
 */
public final class CertificadoAutorizacoes extends AgregadoAutorizacoes<Certificado> {
	private final boolean gerar;
	private final boolean aprovar;
	private final boolean recusar;
	private final boolean reabrir;
	private final boolean reemitir;
	private final boolean cancelar;
	private final boolean baixar;
	private final boolean verHistorico;

	public CertificadoAutorizacoes(boolean buscar, boolean gerar, boolean aprovar, boolean recusar,
			boolean reabrir, boolean reemitir, boolean cancelar, boolean baixar, boolean verHistorico) {
		super(false, buscar, false, false);
		this.gerar = gerar;
		this.aprovar = aprovar;
		this.recusar = recusar;
		this.reabrir = reabrir;
		this.reemitir = reemitir;
		this.cancelar = cancelar;
		this.baixar = baixar;
		this.verHistorico = verHistorico;
	}

	public boolean getGerar() {
		return gerar;
	}

	public boolean getAprovar() {
		return aprovar;
	}

	public boolean getRecusar() {
		return recusar;
	}

	public boolean getReabrir() {
		return reabrir;
	}

	public boolean getReemitir() {
		return reemitir;
	}

	public boolean getCancelar() {
		return cancelar;
	}

	public boolean getBaixar() {
		return baixar;
	}

	public boolean getVerHistorico() {
		return verHistorico;
	}
}
