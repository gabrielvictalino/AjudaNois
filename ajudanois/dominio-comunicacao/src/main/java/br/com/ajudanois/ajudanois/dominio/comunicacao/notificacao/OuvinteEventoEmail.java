package br.com.ajudanois.ajudanois.dominio.comunicacao.notificacao;

import java.lang.System.Logger;
import java.lang.System.Logger.Level;
import java.time.LocalDateTime;
import java.util.Objects;

import br.com.ajudanois.ajudanois.dominio.comunicacao.notificacao.spi.INotificadorEmail;
import br.com.ajudanois.ajudanois.dominio.evento.IEventoComEmail;
import br.com.ajudanois.ajudanois.dominio.evento.IOuvinteEvento;

/**
 * Ouvinte (padrão Observer) de todos os eventos que pedem e-mail. Para cada destinatário, monta o
 * e-mail com o que aconteceu e o link do item e o entrega ao notificador.
 */
public final class OuvinteEventoEmail implements IOuvinteEvento<IEventoComEmail> {
	private static final Logger REGISTRO = System.getLogger(OuvinteEventoEmail.class.getName());

	private final INotificadorEmail notificador;

	public OuvinteEventoEmail(INotificadorEmail notificador) {
		this.notificador = Objects.requireNonNull(notificador);
	}

	@Override
	public Class<IEventoComEmail> getTipoEvento() {
		return IEventoComEmail.class;
	}

	@Override
	public void receber(IEventoComEmail evento) {
		Objects.requireNonNull(evento);
		for (var destinatario : evento.getDestinatarios()) {
			var notificacao = Notificacao.nova(destinatario, evento.getAssunto(), evento.getTexto(),
					evento.getLink(), LocalDateTime.now());
			try {
				notificador.enviar(notificacao);
			} catch (RuntimeException falha) {
				// A falha no e-mail não desfaz a ação de quem publicou o evento; o decorador de
				// registro já guardou a falha no log.
				REGISTRO.log(Level.WARNING, "E-mail não enviado para {0}", destinatario);
			}
		}
	}

}
