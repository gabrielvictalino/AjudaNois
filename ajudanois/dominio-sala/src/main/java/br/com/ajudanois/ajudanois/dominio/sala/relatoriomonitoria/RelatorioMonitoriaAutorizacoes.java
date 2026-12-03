package br.com.ajudanois.ajudanois.dominio.sala.relatoriomonitoria;

import dev.sauloaraujo.d5.framework.dominio.impl.AgregadoAutorizacoes;

/**
 * O que quem está logado pode fazer com um relatório. "Visualizar" é ver o relatório na lista,
 * inclusive o excluído, que aparece só como excluído (RN008); "buscar" é ler o conteúdo dele.
 */
public final class RelatorioMonitoriaAutorizacoes extends AgregadoAutorizacoes<RelatorioMonitoria> {
	private final boolean visualizar;
	private final boolean enviar;

	public RelatorioMonitoriaAutorizacoes(boolean incluir, boolean buscar, boolean alterar, boolean excluir,
			boolean visualizar, boolean enviar) {
		super(incluir, buscar, alterar, excluir);
		this.visualizar = visualizar;
		this.enviar = enviar;
	}

	public boolean getVisualizar() {
		return visualizar;
	}

	public boolean getEnviar() {
		return enviar;
	}
}
