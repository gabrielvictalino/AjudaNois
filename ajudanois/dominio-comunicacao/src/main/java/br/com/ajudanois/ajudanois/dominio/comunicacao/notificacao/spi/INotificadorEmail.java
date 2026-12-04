package br.com.ajudanois.ajudanois.dominio.comunicacao.notificacao.spi;

import br.com.ajudanois.ajudanois.dominio.comunicacao.notificacao.Notificacao;

/** Envia um e-mail de aviso. A implementação fica na infraestrutura. */
public interface INotificadorEmail {
	/** Envia o e-mail; lança uma exceção se não conseguir. */
	void enviar(Notificacao notificacao);
}
