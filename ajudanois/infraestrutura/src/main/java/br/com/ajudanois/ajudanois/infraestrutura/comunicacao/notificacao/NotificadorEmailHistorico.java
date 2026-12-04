package br.com.ajudanois.ajudanois.infraestrutura.comunicacao.notificacao;

import java.util.Objects;

import br.com.ajudanois.ajudanois.dominio.comunicacao.notificacao.Notificacao;
import br.com.ajudanois.ajudanois.dominio.comunicacao.notificacao.spi.INotificacaoRepositorio;
import br.com.ajudanois.ajudanois.dominio.comunicacao.notificacao.spi.INotificadorEmail;

/**
 * Componente concreto do padrão Decorator: grava cada e-mail enviado no histórico de envios
 * (tabela COM_NOTIFICACAO). Não há tela que o mostre: o site não tem central de notificações. O
 * envio de verdade fica no decorador {@link NotificadorEmailSmtp}, quando o servidor de e-mail está
 * configurado.
 */
public class NotificadorEmailHistorico implements INotificadorEmail {
	private final INotificacaoRepositorio historico;

	public NotificadorEmailHistorico(INotificacaoRepositorio historico) {
		this.historico = Objects.requireNonNull(historico);
	}

	@Override
	public void enviar(Notificacao notificacao) {
		historico.incluir(Objects.requireNonNull(notificacao));
	}
}
