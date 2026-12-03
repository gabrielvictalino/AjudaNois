package br.com.ajudanois.ajudanois.dominio.administrativo.sala;

import java.util.Objects;

/** E-mail que não pôde ser convidado, com o motivo (RN008). */
public record ConviteRecusado(String email, String motivo) {
	public ConviteRecusado {
		Objects.requireNonNull(email);
		Objects.requireNonNull(motivo);
	}
}
