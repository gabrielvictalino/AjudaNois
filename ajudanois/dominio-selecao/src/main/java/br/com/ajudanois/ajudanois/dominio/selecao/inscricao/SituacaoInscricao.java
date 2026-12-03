package br.com.ajudanois.ajudanois.dominio.selecao.inscricao;

/**
 * Situação da inscrição. "Aguardando avaliação" é a inscrição INSCRITA de um processo em avaliação
 * (F03, RN013). A CANCELADA não conta como candidato (F02, RN009).
 */
public enum SituacaoInscricao {
	INSCRITA, APROVADA, REPROVADA, CANCELADA
}
