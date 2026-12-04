package br.com.ajudanois.ajudanois.dominio.comunicacao.notificacao.spi;

import br.com.ajudanois.ajudanois.dominio.comunicacao.notificacao.Notificacao;
import br.com.ajudanois.ajudanois.dominio.comunicacao.notificacao.NotificacaoIdentificador;
import dev.sauloaraujo.d5.framework.dominio.spi.IAgregadoRepositorio;

/** Histórico de envios: os e-mails enviados ficam gravados aqui. */
public interface INotificacaoRepositorio extends IAgregadoRepositorio<NotificacaoIdentificador, Notificacao> {
}
