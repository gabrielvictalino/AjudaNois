package br.com.ajudanois.ajudanois.ui.backend.seguranca;

import java.util.List;
import java.util.Objects;

import dev.sauloaraujo.d5.framework.ui.seguranca.AutenticacaoRecursoAbstrato;

public class AutenticacaoRecurso extends AutenticacaoRecursoAbstrato {
	private final List<String> autorizacoes;

	public AutenticacaoRecurso(String usuario, List<String> autorizacoes) {
		super(usuario);
		this.autorizacoes = List.copyOf(Objects.requireNonNull(autorizacoes));
	}

	/** Papéis do usuário (COORDENADOR, PROFESSOR ou ALUNO), usados pelo frontend para montar o menu. */
	public List<String> getAutorizacoes() {
		return autorizacoes;
	}
}
