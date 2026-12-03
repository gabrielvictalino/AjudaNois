package br.com.ajudanois.ajudanois.dominio.comunicacao.notificacao.spi;

import br.com.ajudanois.ajudanois.dominio.comunicacao.notificacao.Notificacao;

/**
 * Envia um e-mail de notificação (EX01). É o componente do padrão Decorator: o envio simples fica
 * na infraestrutura, e os decoradores ({@code NotificadorEmailComRegistro},
 * {@code NotificadorEmailComNovaTentativa}) acrescentam comportamento em volta dele.
 */
public interface INotificadorEmail {
	/** Envia o e-mail; lança uma exceção se não conseguir. */
	void enviar(Notificacao notificacao);
}
