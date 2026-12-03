package br.com.ajudanois.ajudanois.infraestrutura.comunicacao.notificacao;

import java.util.Objects;

import br.com.ajudanois.ajudanois.dominio.comunicacao.notificacao.Notificacao;
import br.com.ajudanois.ajudanois.dominio.comunicacao.notificacao.spi.INotificacaoRepositorio;
import br.com.ajudanois.ajudanois.dominio.comunicacao.notificacao.spi.INotificadorEmail;

/**
 * Envio simples de e-mail, o componente concreto do padrão Decorator. Como não há servidor de
 * e-mail, o envio é simulado: o e-mail é gravado na caixa de saída (tabela COM_NOTIFICACAO).
 */
public class NotificadorEmailCaixaSaida implements INotificadorEmail {
	private final INotificacaoRepositorio caixaSaida;

	public NotificadorEmailCaixaSaida(INotificacaoRepositorio caixaSaida) {
		this.caixaSaida = Objects.requireNonNull(caixaSaida);
	}

	@Override
	public void enviar(Notificacao notificacao) {
		caixaSaida.incluir(Objects.requireNonNull(notificacao));
	}
}
