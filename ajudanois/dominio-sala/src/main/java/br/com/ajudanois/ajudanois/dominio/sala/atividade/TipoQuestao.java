package br.com.ajudanois.ajudanois.dominio.sala.atividade;

/** Tipos de questão, os mesmos do formulário de inscrição (F02). */
public enum TipoQuestao {
	MULTIPLA_ESCOLHA, CAIXAS_SELECAO, TEXTO_CURTO, TEXTO_LONGO, ENVIO_PDF;

	/** Questões corrigidas pelo gabarito (RN003 e RN006). */
	public boolean isDeMarcar() {
		return this == MULTIPLA_ESCOLHA || this == CAIXAS_SELECAO;
	}

	/** Tamanho máximo da resposta escrita (texto curto ou longo). */
	public int tamanhoResposta() {
		return this == TEXTO_CURTO ? 300 : 5000;
	}
}
