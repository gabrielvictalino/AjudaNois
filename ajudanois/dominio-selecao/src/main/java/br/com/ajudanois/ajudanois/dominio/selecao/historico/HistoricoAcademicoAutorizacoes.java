package br.com.ajudanois.ajudanois.dominio.selecao.historico;

import dev.sauloaraujo.d5.framework.dominio.impl.AgregadoAutorizacoes;

public final class HistoricoAcademicoAutorizacoes extends AgregadoAutorizacoes<HistoricoAcademico> {
	private final boolean enviar;
	private final boolean conferir;

	public HistoricoAcademicoAutorizacoes(boolean buscar, boolean enviar, boolean conferir) {
		// O histórico não é incluído, alterado nem excluído diretamente: só pelo envio e pela conferência.
		super(false, buscar, false, false);
		this.enviar = enviar;
		this.conferir = conferir;
	}

	/** Enviar o PDF do histórico (RN001). */
	public boolean getEnviar() {
		return enviar;
	}

	/** Confirmar ou descartar as disciplinas extraídas (RN005). */
	public boolean getConferir() {
		return conferir;
	}
}
