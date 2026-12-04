package br.com.ajudanois.ajudanois.infraestrutura.comunicacao.notificacao;

import java.util.Objects;

import br.com.ajudanois.ajudanois.dominio.comunicacao.notificacao.Notificacao;
import br.com.ajudanois.ajudanois.dominio.comunicacao.notificacao.spi.INotificacaoRepositorio;
import br.com.ajudanois.ajudanois.dominio.comunicacao.notificacao.spi.INotificadorEmail;

/**
 * Grava cada e-mail no histórico de envios (tabela COM_NOTIFICACAO). Não há tela que o mostre: o site
 * não tem central de notificações. Sem servidor de e-mail configurado, é só isso que acontece; com
 * ele, o {@link NotificadorEmailSmtp} manda o e-mail e depois grava aqui.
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
