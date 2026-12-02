package br.com.ajudanois.ajudanois.dominio.administrativo.usuario;

import dev.sauloaraujo.d5.framework.dominio.impl.AgregadoAutorizacoes;

/**
 * Inclusão, alteração e exclusão genéricas ficam sempre negadas: o usuário só muda pelas ações da
 * F09 (autorizar, reenviar e cancelar convite, remover e alterar matérias).
 */
public final class UsuarioAutorizacoes extends AgregadoAutorizacoes<Usuario> {
	private final boolean autorizar;
	private final boolean gerenciarConvite;
	private final boolean remover;
	private final boolean alterarMaterias;

	public UsuarioAutorizacoes(boolean buscar, boolean autorizar, boolean gerenciarConvite, boolean remover,
			boolean alterarMaterias) {
		super(false, buscar, false, false);

		this.autorizar = autorizar;
		this.gerenciarConvite = gerenciarConvite;
		this.remover = remover;
		this.alterarMaterias = alterarMaterias;
	}

	public boolean getAutorizar() {
		return autorizar;
	}

	public boolean getGerenciarConvite() {
		return gerenciarConvite;
	}

	public boolean getRemover() {
		return remover;
	}

	public boolean getAlterarMaterias() {
		return alterarMaterias;
	}
}
