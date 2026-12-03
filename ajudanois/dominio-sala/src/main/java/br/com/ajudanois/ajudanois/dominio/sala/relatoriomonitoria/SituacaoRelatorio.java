package br.com.ajudanois.ajudanois.dominio.sala.relatoriomonitoria;

/** Situação do relatório (RN006 a RN008). */
public enum SituacaoRelatorio {
	/** Só o autor vê e pode editar, enviar ou excluir. */
	RASCUNHO,
	/** Lido pelos professores da sala e pela coordenação; não muda mais. */
	ENVIADO,
	/** Enviado e depois excluído pelo autor: aparece só como "Relatório excluído pelo monitor em [data]". */
	EXCLUIDO
}
