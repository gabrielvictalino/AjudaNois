package br.com.ajudanois.ajudanois.dominio.comunicacao.notificacao;

import java.util.Objects;

import org.apache.commons.lang3.Validate;
import org.jspecify.annotations.Nullable;

import br.com.ajudanois.ajudanois.dominio.comunicacao.notificacao.spi.INotificadorEmail;

/**
 * Decorador (padrão Decorator) que tenta de novo quando o envio do notificador decorado falha, até
 * o número máximo de tentativas. Se todas falharem, lança a última falha.
 */
public final class NotificadorEmailComNovaTentativa extends NotificadorEmailDecorador {
	private final int tentativas;

	public NotificadorEmailComNovaTentativa(INotificadorEmail decorado, int tentativas) {
		super(decorado);
		Validate.isTrue(tentativas >= 1, "O número de tentativas deve ser pelo menos 1");
		this.tentativas = tentativas;
	}

	@Override
	public void enviar(Notificacao notificacao) {
		Objects.requireNonNull(notificacao);
		@Nullable RuntimeException ultimaFalha = null;
		for (var tentativa = 1; tentativa <= tentativas; tentativa++) {
			try {
				super.enviar(notificacao);
				return;
			} catch (RuntimeException falha) {
				ultimaFalha = falha;
			}
		}
		throw Objects.requireNonNull(ultimaFalha);
	}

	public int getTentativas() {
		return tentativas;
	}
}
