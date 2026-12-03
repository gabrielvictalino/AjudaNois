package br.com.ajudanois.ajudanois.aplicacao.comunicacao.notificacao.spi;

import br.com.ajudanois.ajudanois.aplicacao.comunicacao.notificacao.NotificacaoConsulta;
import br.com.ajudanois.ajudanois.aplicacao.comunicacao.notificacao.NotificacaoProjecao;
import dev.sauloaraujo.d5.framework.aplicacao.spi.IAgregadoAplicacaoRepositorio;

public interface INotificacaoAplicacaoRepositorio
		extends IAgregadoAplicacaoRepositorio<NotificacaoProjecao, NotificacaoConsulta> {
}
