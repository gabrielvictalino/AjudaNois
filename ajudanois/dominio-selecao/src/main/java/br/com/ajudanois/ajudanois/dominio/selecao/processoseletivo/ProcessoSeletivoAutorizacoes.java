package br.com.ajudanois.ajudanois.dominio.selecao.processoseletivo;

import dev.sauloaraujo.d5.framework.dominio.impl.AgregadoAutorizacoes;

/**
 * Autorizações do processo seletivo. Todas dependem de quem gerencia o processo (RN001); a situação em
 * que cada ação vale é conferida pela própria ação, com a mensagem da regra.
 */
public final class ProcessoSeletivoAutorizacoes extends AgregadoAutorizacoes<ProcessoSeletivo> {
	private final boolean cancelar;
	private final boolean montarFormulario;
	private final boolean avaliar;
	private final boolean finalizar;

	public ProcessoSeletivoAutorizacoes(boolean incluir, boolean buscar, boolean alterar, boolean excluir,
			boolean cancelar, boolean montarFormulario, boolean avaliar, boolean finalizar) {
		super(incluir, buscar, alterar, excluir);
		this.cancelar = cancelar;
		this.montarFormulario = montarFormulario;
		this.avaliar = avaliar;
		this.finalizar = finalizar;
	}

	public boolean getCancelar() {
		return cancelar;
	}

	public boolean getMontarFormulario() {
		return montarFormulario;
	}

	public boolean getAvaliar() {
		return avaliar;
	}

	public boolean getFinalizar() {
		return finalizar;
	}
}
