package br.com.ajudanois.ajudanois.aplicacao.sala.tipopostagem;

import java.util.Objects;
import java.util.Optional;

import dev.sauloaraujo.d5.framework.aplicacao.impl.Consulta;

/** Pesquisa de tipos de postagem por parte do nome e por situação (ativos ou desativados). */
public final class TipoPostagemConsulta extends Consulta<TipoPostagemOrdenacao> {
	private final Optional<String> nome;
	private final Optional<Boolean> ativo;

	public TipoPostagemConsulta(Optional<TipoPostagemOrdenacao> ordenacao, Optional<Boolean> descendente,
			Optional<Integer> indicePagina, Optional<Integer> tamanhoPagina, Optional<String> nome,
			Optional<Boolean> ativo) {
		super(ordenacao, descendente, indicePagina, tamanhoPagina);
		this.nome = Objects.requireNonNull(nome);
		this.ativo = Objects.requireNonNull(ativo);
	}

	public Optional<String> getNome() {
		return nome;
	}

	public Optional<Boolean> getAtivo() {
		return ativo;
	}
}
