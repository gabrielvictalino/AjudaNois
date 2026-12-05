package br.com.ajudanois.ajudanois.dominio.selecao.processoseletivo;

/**
 * Situação do processo seletivo (RN003): as inscrições ficam abertas até o fim do prazo ou até serem
 * finalizadas por quem gerencia o processo; depois, o processo fica em avaliação.
 */
public enum SituacaoProcesso {
	INSCRICOES_ABERTAS, EM_AVALIACAO, FINALIZADO, CANCELADO;

	/** Inscrições abertas ou em avaliação: o processo está em andamento (F04, RN013). */
	public boolean isEmAndamento() {
		return this == INSCRICOES_ABERTAS || this == EM_AVALIACAO;
	}

	/** Finalizado ou cancelado: o processo não muda mais. */
	public boolean isEncerrado() {
		return this == FINALIZADO || this == CANCELADO;
	}
}
