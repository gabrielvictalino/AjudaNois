package br.com.ajudanois.ajudanois.dominio.comunicacao.notificacao;

import java.lang.System.Logger;
import java.lang.System.Logger.Level;
import java.util.Objects;

import br.com.ajudanois.ajudanois.dominio.comunicacao.notificacao.spi.INotificadorEmail;

/**
 * Decorador (padrão Decorator) que registra no log cada e-mail enviado e cada falha, sem mudar o
 * envio do notificador decorado.
 */
public final class NotificadorEmailComRegistro extends NotificadorEmailDecorador {
	private final Logger registro;

	public NotificadorEmailComRegistro(INotificadorEmail decorado) {
		this(decorado, System.getLogger(NotificadorEmailComRegistro.class.getName()));
	}

	public NotificadorEmailComRegistro(INotificadorEmail decorado, Logger registro) {
		super(decorado);
		this.registro = Objects.requireNonNull(registro);
	}

	@Override
	public void enviar(Notificacao notificacao) {
		Objects.requireNonNull(notificacao);
		try {
			super.enviar(notificacao);
			registro.log(Level.INFO, "E-mail enviado para {0}: {1}", notificacao.getDestinatario(),
					notificacao.getAssunto());
		} catch (RuntimeException falha) {
			registro.log(Level.WARNING, "Falha ao enviar e-mail para " + notificacao.getDestinatario() + ": "
					+ notificacao.getAssunto(), falha);
			throw falha;
		}
	}
}
