package br.com.ajudanois.ajudanois.dominio.sala.entrega;

/**
 * Situação de um aluno numa atividade. "Pendente" e "Não entregue" valem para quem ainda não tem
 * entrega; "Atrasada" é uma marcação à parte, calculada pela atividade (RN005).
 */
public enum SituacaoEntrega {
	PENDENTE, AGUARDANDO_CORRECAO, CORRIGIDA, NAO_ENTREGUE
}
