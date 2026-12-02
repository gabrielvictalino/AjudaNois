package br.com.ajudanois.ajudanois.dominio.administrativo.materia;

import dev.sauloaraujo.d5.framework.dominio.impl.AgregadoAutorizacoes;

public final class MateriaAutorizacoes extends AgregadoAutorizacoes<Materia> {
	private final boolean arquivar;
	private final boolean desarquivar;

	public MateriaAutorizacoes(boolean incluir, boolean buscar, boolean alterar, boolean excluir, boolean arquivar,
			boolean desarquivar) {
		super(incluir, buscar, alterar, excluir);
		this.arquivar = arquivar;
		this.desarquivar = desarquivar;
	}

	public boolean getArquivar() {
		return arquivar;
	}

	public boolean getDesarquivar() {
		return desarquivar;
	}
}
