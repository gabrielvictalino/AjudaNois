package br.com.ajudanois.ajudanois.dominio.comunicacao.notificacao;

import java.util.Objects;

import br.com.ajudanois.ajudanois.dominio.comunicacao.notificacao.spi.INotificadorEmail;

/**
 * Padrão Decorator: um notificador que envolve outro {@link INotificadorEmail} e repassa o envio a
 * ele, acrescentando comportamento antes ou depois. Como o decorador também é um
 * {@link INotificadorEmail}, os decoradores podem ser empilhados, por exemplo
 * {@code new NotificadorEmailComRegistro(new NotificadorEmailComNovaTentativa(envioSimples, 3))},
 * sem mudar o envio simples.
 */
public abstract class NotificadorEmailDecorador implements INotificadorEmail {
	private final INotificadorEmail decorado;

	protected NotificadorEmailDecorador(INotificadorEmail decorado) {
		this.decorado = Objects.requireNonNull(decorado);
	}

	@Override
	public void enviar(Notificacao notificacao) {
		decorado.enviar(Objects.requireNonNull(notificacao));
	}
}
