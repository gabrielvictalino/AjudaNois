package br.com.ajudanois.ajudanois.aplicacao.administrativo.usuario;

import java.util.Objects;
import java.util.Optional;

import org.jspecify.annotations.Nullable;

import br.com.ajudanois.ajudanois.dominio.Autorizacao;
import br.com.ajudanois.ajudanois.dominio.Email;
import br.com.ajudanois.ajudanois.dominio.administrativo.usuario.SituacaoUsuario;
import br.com.ajudanois.ajudanois.dominio.administrativo.usuario.Usuario;

import dev.sauloaraujo.d5.framework.aplicacao.IProjecao;

public final class UsuarioProjecao implements IProjecao<Usuario> {
	private final Email identificador;
	private final Optional<String> nome;
	private final Autorizacao papel;
	private final SituacaoUsuario situacao;
	private final Optional<String> matricula;

	public UsuarioProjecao(String identificador, @Nullable String nome, Autorizacao papel, SituacaoUsuario situacao,
			@Nullable String matricula) {
		this.identificador = new Email(identificador);
		this.nome = Optional.ofNullable(nome);
		this.papel = Objects.requireNonNull(papel);
		this.situacao = Objects.requireNonNull(situacao);
		this.matricula = Optional.ofNullable(matricula);
	}

	public Email getIdentificador() {
		return identificador;
	}

	public Optional<String> getNome() {
		return nome;
	}

	public Autorizacao getPapel() {
		return papel;
	}

	public SituacaoUsuario getSituacao() {
		return situacao;
	}

	public Optional<String> getMatricula() {
		return matricula;
	}
}
