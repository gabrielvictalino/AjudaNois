package br.com.ajudanois.ajudanois.dominio.sala.chamada;

import dev.sauloaraujo.d5.framework.dominio.impl.AgregadoAutorizacoes;

/**
 * O que quem está logado pode fazer com uma chamada. "Gerenciar" é ser monitor da sala, professor da
 * sala ou coordenador (RN001): quem gerencia abre, edita, encerra, cancela e marca ou retira
 * presenças. A situação da chamada (aberta, encerrada ou cancelada) é conferida por cada ação, com a
 * mensagem própria. Sem chamada, {@code buscar} é a autorização do painel "Minha presença", que é
 * dos alunos.
 */
public final class ChamadaAutorizacoes extends AgregadoAutorizacoes<Chamada> {
	private final boolean gerenciar;
	private final boolean marcarPresenca;

	public ChamadaAutorizacoes(boolean incluir, boolean buscar, boolean alterar, boolean excluir, boolean gerenciar,
			boolean marcarPresenca) {
		super(incluir, buscar, alterar, excluir);
		this.gerenciar = gerenciar;
		this.marcarPresenca = marcarPresenca;
	}

	/** Encerrar, cancelar e marcar ou retirar presenças à mão (RN001 e RN007). */
	public boolean getGerenciar() {
		return gerenciar;
	}

	/** O botão "Estou presente" do aluno da sala (RN004, RN005 e RN014). */
	public boolean getMarcarPresenca() {
		return marcarPresenca;
	}
}
