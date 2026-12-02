package br.com.ajudanois.ajudanois.aplicacao.administrativo.materia;

import java.util.Objects;
import java.util.Optional;

import dev.sauloaraujo.d5.framework.aplicacao.impl.Consulta;

/** Pesquisa de matérias por código ou nome e por situação (ativas ou arquivadas). */
public final class MateriaConsulta extends Consulta<MateriaOrdenacao> {
	private final Optional<String> termo;
	private final Optional<Boolean> arquivada;

	public MateriaConsulta(Optional<MateriaOrdenacao> ordenacao, Optional<Boolean> descendente,
			Optional<Integer> indicePagina, Optional<Integer> tamanhoPagina, Optional<String> termo,
			Optional<Boolean> arquivada) {
		super(ordenacao, descendente, indicePagina, tamanhoPagina);
		this.termo = Objects.requireNonNull(termo);
		this.arquivada = Objects.requireNonNull(arquivada);
	}

	public Optional<String> getTermo() {
		return termo;
	}

	public Optional<Boolean> getArquivada() {
		return arquivada;
	}
}
