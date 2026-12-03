package br.com.ajudanois.ajudanois.dominio.administrativo.sala;

import dev.sauloaraujo.d5.framework.dominio.impl.AgregadoAutorizacoes;

/** O que quem está logado pode fazer numa sala. "Gerenciar" é ser professor da sala ou coordenador. */
public final class SalaAutorizacoes extends AgregadoAutorizacoes<Sala> {
	private final boolean gerenciar;
	private final boolean arquivar;
	private final boolean desarquivar;
	private final boolean gerarCodigo;
	private final boolean convidar;
	private final boolean removerAluno;
	private final boolean restaurar;
	private final boolean sair;

	public SalaAutorizacoes(boolean incluir, boolean buscar, boolean alterar, boolean excluir, boolean gerenciar,
			boolean arquivar, boolean desarquivar, boolean gerarCodigo, boolean convidar, boolean removerAluno,
			boolean restaurar, boolean sair) {
		super(incluir, buscar, alterar, excluir);
		this.gerenciar = gerenciar;
		this.arquivar = arquivar;
		this.desarquivar = desarquivar;
		this.gerarCodigo = gerarCodigo;
		this.convidar = convidar;
		this.removerAluno = removerAluno;
		this.restaurar = restaurar;
		this.sair = sair;
	}

	/** RN005: o máximo de monitores, a ocupação, o código e os convites só aparecem para quem gerencia. */
	public boolean getGerenciar() {
		return gerenciar;
	}

	public boolean getArquivar() {
		return arquivar;
	}

	public boolean getDesarquivar() {
		return desarquivar;
	}

	public boolean getGerarCodigo() {
		return gerarCodigo;
	}

	public boolean getConvidar() {
		return convidar;
	}

	public boolean getRemoverAluno() {
		return removerAluno;
	}

	public boolean getRestaurar() {
		return restaurar;
	}

	public boolean getSair() {
		return sair;
	}
}
