package br.com.ajudanois.ajudanois.aplicacao.administrativo.usuario;

import java.util.Objects;
import java.util.Optional;

import br.com.ajudanois.ajudanois.aplicacao.administrativo.usuario.spi.IUsuarioAplicacaoRepositorio;
import br.com.ajudanois.ajudanois.dominio.Email;
import br.com.ajudanois.ajudanois.dominio.administrativo.usuario.Usuario;
import br.com.ajudanois.ajudanois.dominio.administrativo.usuario.UsuarioAutorizacoes;
import br.com.ajudanois.ajudanois.dominio.administrativo.usuario.UsuarioServico;
import br.com.ajudanois.ajudanois.dominio.comunicacao.notificacao.AceiteNotificacaoServico;

import dev.sauloaraujo.d5.framework.aplicacao.impl.AgregadoAplicacaoServicoAbstrato;

public final class UsuarioAplicacaoServico
		extends AgregadoAplicacaoServicoAbstrato<Email, Usuario, UsuarioAutorizacoes, UsuarioProjecao, UsuarioConsulta> {
	private final UsuarioServico usuarios;
	private final AceiteNotificacaoServico aceites;

	public UsuarioAplicacaoServico(IUsuarioAplicacaoRepositorio repositorio, UsuarioServico usuarios,
			AceiteNotificacaoServico aceites) {
		super(repositorio, usuarios);
		this.usuarios = usuarios;
		this.aceites = Objects.requireNonNull(aceites);
	}

	public void concluirPrimeiroAcesso(Email email, String codigo, String nome, Optional<String> matricula,
			String senha, boolean aceitaNotificacoes) {
		usuarios.concluirPrimeiroAcesso(email, codigo, nome, matricula, senha, aceitaNotificacoes);
		aceites.aceitar(email);
	}
}
