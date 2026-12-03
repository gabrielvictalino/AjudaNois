package br.com.ajudanois.ajudanois.dominio.selecao.processoseletivo;

/** Situação do processo seletivo (RN003): as três primeiras são calculadas pelas datas. */
public enum SituacaoProcesso {
	AGENDADO, INSCRICOES_ABERTAS, EM_AVALIACAO, FINALIZADO, CANCELADO;

	/** Inscrições abertas ou em avaliação: o processo está em andamento (F04, RN013). */
	public boolean isEmAndamento() {
		return this == INSCRICOES_ABERTAS || this == EM_AVALIACAO;
	}

	/** Finalizado ou cancelado: o processo não muda mais. */
	public boolean isEncerrado() {
		return this == FINALIZADO || this == CANCELADO;
	}
}
