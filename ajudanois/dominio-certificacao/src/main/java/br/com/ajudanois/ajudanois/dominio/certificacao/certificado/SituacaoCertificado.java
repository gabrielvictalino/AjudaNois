package br.com.ajudanois.ajudanois.dominio.certificacao.certificado;

/** Ciclo de vida do certificado (F08). */
public enum SituacaoCertificado {
	/** Gerado no fim do semestre, esperando o professor da matéria ou a coordenação (RN006 e RN007). */
	AGUARDANDO_AVAL,
	/** Aprovado: tem código, horas, assinatura e pode ser baixado (RN008). */
	DISPONIVEL,
	/** Recusado com justificativa; pode ser reaberto (RN009). */
	RECUSADO,
	/** Cancelado pela coordenação ou substituído por uma reemissão (RN011 e RN012). */
	CANCELADO
}
