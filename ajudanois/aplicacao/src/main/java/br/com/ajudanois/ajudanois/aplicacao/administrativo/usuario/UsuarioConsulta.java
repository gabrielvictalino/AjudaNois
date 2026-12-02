package br.com.ajudanois.ajudanois.aplicacao.administrativo.usuario;

import java.util.Objects;
import java.util.Optional;

import br.com.ajudanois.ajudanois.dominio.Autorizacao;
import br.com.ajudanois.ajudanois.dominio.administrativo.usuario.SituacaoUsuario;

import dev.sauloaraujo.d5.framework.aplicacao.impl.Consulta;

/** Busca por nome, e-mail ou matrícula e filtros por papel e situação (F09, RN009). */
public final class UsuarioConsulta extends Consulta<UsuarioOrdenacao> {
	private final Optional<String> termo;
	private final Optional<Autorizacao> papel;
	private final Optional<SituacaoUsuario> situacao;

	public UsuarioConsulta(Optional<UsuarioOrdenacao> ordenacao, Optional<Boolean> descendente,
			Optional<Integer> indicePagina, Optional<Integer> tamanhoPagina, Optional<String> termo,
			Optional<Autorizacao> papel, Optional<SituacaoUsuario> situacao) {
		super(ordenacao, descendente, indicePagina, tamanhoPagina);

		this.termo = Objects.requireNonNull(termo);
		this.papel = Objects.requireNonNull(papel);
		this.situacao = Objects.requireNonNull(situacao);
	}

	public Optional<String> getTermo() {
		return termo;
	}

	public Optional<Autorizacao> getPapel() {
		return papel;
	}

	public Optional<SituacaoUsuario> getSituacao() {
		return situacao;
	}
}
