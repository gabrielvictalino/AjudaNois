package br.com.ajudanois.ajudanois.dominio.sala.postagem;

import java.time.LocalDateTime;
import java.util.Objects;

import br.com.ajudanois.ajudanois.dominio.Email;
import dev.sauloaraujo.d5.framework.dominio.IObjetoValor;

/** O aluno marcou o comunicado como lido (RN006). */
public record LeituraComunicado(Email leitor, LocalDateTime lidaEm) implements IObjetoValor {
	public LeituraComunicado {
		Objects.requireNonNull(leitor);
		Objects.requireNonNull(lidaEm);
	}
}
