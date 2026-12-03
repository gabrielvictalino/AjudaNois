package br.com.ajudanois.ajudanois.dominio.selecao.processoseletivo;

/** Tipos de pergunta do formulário de inscrição. */
public enum TipoPergunta {
	TEXTO_CURTO, TEXTO_LONGO, MULTIPLA_ESCOLHA, CAIXAS_SELECAO, ENVIO_ARQUIVO;

	/** Perguntas em que o aluno marca opções (RN008). */
	public boolean isDeMarcar() {
		return this == MULTIPLA_ESCOLHA || this == CAIXAS_SELECAO;
	}
}
