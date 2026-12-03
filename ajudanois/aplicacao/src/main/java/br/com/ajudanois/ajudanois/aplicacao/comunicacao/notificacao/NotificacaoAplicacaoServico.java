package br.com.ajudanois.ajudanois.aplicacao.comunicacao.notificacao;

import br.com.ajudanois.ajudanois.aplicacao.comunicacao.notificacao.spi.INotificacaoAplicacaoRepositorio;
import br.com.ajudanois.ajudanois.dominio.comunicacao.notificacao.Notificacao;
import br.com.ajudanois.ajudanois.dominio.comunicacao.notificacao.NotificacaoAutorizacoes;
import br.com.ajudanois.ajudanois.dominio.comunicacao.notificacao.NotificacaoIdentificador;
import br.com.ajudanois.ajudanois.dominio.comunicacao.notificacao.NotificacaoServico;
import dev.sauloaraujo.d5.framework.aplicacao.impl.AgregadoAplicacaoServicoAbstrato;

public final class NotificacaoAplicacaoServico extends
		AgregadoAplicacaoServicoAbstrato<NotificacaoIdentificador, Notificacao, NotificacaoAutorizacoes, NotificacaoProjecao, NotificacaoConsulta> {
	public NotificacaoAplicacaoServico(INotificacaoAplicacaoRepositorio repositorio, NotificacaoServico servico) {
		super(repositorio, servico);
	}
}
