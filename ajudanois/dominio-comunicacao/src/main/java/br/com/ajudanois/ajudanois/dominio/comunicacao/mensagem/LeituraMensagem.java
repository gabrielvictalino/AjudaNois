package br.com.ajudanois.ajudanois.dominio.comunicacao.mensagem;

import java.time.LocalDateTime;
import java.util.Objects;

import br.com.ajudanois.ajudanois.dominio.Email;

/** Quem leu a mensagem e quando (RN009). */
public record LeituraMensagem(Email leitor, LocalDateTime lidaEm) {
	public LeituraMensagem {
		Objects.requireNonNull(leitor);
		Objects.requireNonNull(lidaEm);
	}
}
