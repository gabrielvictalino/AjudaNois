package br.com.ajudanois.ajudanois.aplicacao.administrativo.usuario.spi;

import br.com.ajudanois.ajudanois.aplicacao.administrativo.usuario.UsuarioConsulta;
import br.com.ajudanois.ajudanois.aplicacao.administrativo.usuario.UsuarioProjecao;

import dev.sauloaraujo.d5.framework.aplicacao.spi.IAgregadoAplicacaoRepositorio;

public interface IUsuarioAplicacaoRepositorio extends IAgregadoAplicacaoRepositorio<UsuarioProjecao, UsuarioConsulta> {
}
