package br.com.ajudanois.ajudanois.aplicacao.administrativo.usuario;

import br.com.ajudanois.ajudanois.aplicacao.administrativo.usuario.spi.IUsuarioAplicacaoRepositorio;
import br.com.ajudanois.ajudanois.dominio.Email;
import br.com.ajudanois.ajudanois.dominio.administrativo.usuario.Usuario;
import br.com.ajudanois.ajudanois.dominio.administrativo.usuario.UsuarioAutorizacoes;
import br.com.ajudanois.ajudanois.dominio.administrativo.usuario.UsuarioServico;

import dev.sauloaraujo.d5.framework.aplicacao.impl.AgregadoAplicacaoServicoAbstrato;

public final class UsuarioAplicacaoServico
		extends AgregadoAplicacaoServicoAbstrato<Email, Usuario, UsuarioAutorizacoes, UsuarioProjecao, UsuarioConsulta> {
	public UsuarioAplicacaoServico(IUsuarioAplicacaoRepositorio repositorio, UsuarioServico usuarios) {
		super(repositorio, usuarios);
	}

}
