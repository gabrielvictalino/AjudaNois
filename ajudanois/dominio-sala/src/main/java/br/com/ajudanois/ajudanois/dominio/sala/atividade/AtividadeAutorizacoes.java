package br.com.ajudanois.ajudanois.dominio.sala.atividade;

import dev.sauloaraujo.d5.framework.dominio.impl.AgregadoAutorizacoes;

/**
 * O que quem está logado pode fazer com uma atividade. "Gerenciar" é ser monitor da sala, professor da
 * sala ou coordenador (RN001): quem gerencia acompanha e corrige as entregas (RN007 e RN012), e, com a
 * sala ativa, edita e exclui. "Entregar" é do aluno da sala que ainda não entregou, enquanto a
 * atividade recebe entregas (RN004, RN005 e RN016).
 */
public final class AtividadeAutorizacoes extends AgregadoAutorizacoes<Atividade> {
	private final boolean gerenciar;
	private final boolean entregar;

	public AtividadeAutorizacoes(boolean incluir, boolean buscar, boolean alterar, boolean excluir, boolean gerenciar,
			boolean entregar) {
		super(incluir, buscar, alterar, excluir);
		this.gerenciar = gerenciar;
		this.entregar = entregar;
	}

	/** Acompanhar as entregas e corrigi-las (RN007, RN008 e RN012). */
	public boolean getGerenciar() {
		return gerenciar;
	}

	/** O botão "Responder" do aluno (RN004). */
	public boolean getEntregar() {
		return entregar;
	}
}
