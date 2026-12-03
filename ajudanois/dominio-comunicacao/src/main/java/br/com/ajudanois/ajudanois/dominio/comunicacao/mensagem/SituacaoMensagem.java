package br.com.ajudanois.ajudanois.dominio.comunicacao.mensagem;

public enum SituacaoMensagem {
	VISIVEL,
	/** Excluída pelo autor: aparece "Mensagem apagada" (RN008). */
	APAGADA,
	/** Ocultada por professor ou coordenador: aparece "Mensagem ocultada pela moderação" (RN011). */
	OCULTADA
}
