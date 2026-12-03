package br.com.ajudanois.ajudanois.dominio.sala.chamada;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.Optional;

import org.apache.commons.lang3.Validate;

import br.com.ajudanois.ajudanois.dominio.Email;

/**
 * Presença de um aluno numa chamada, com a data e a hora (RN005). A presença manual guarda quem a
 * registrou (RN007); a presença pelo link é sempre a da própria conta (RN004).
 */
public record Presenca(Email aluno, LocalDateTime registradaEm, Optional<Email> responsavel) {
	public Presenca {
		Objects.requireNonNull(aluno);
		Objects.requireNonNull(registradaEm);
		Objects.requireNonNull(responsavel);
		Validate.isTrue(!responsavel.equals(Optional.of(aluno)), "O aluno não registra a própria presença à mão");
	}

	public static Presenca peloLink(Email aluno, LocalDateTime momento) {
		return new Presenca(aluno, momento, Optional.empty());
	}

	public static Presenca manual(Email aluno, Email responsavel, LocalDateTime momento) {
		return new Presenca(aluno, momento, Optional.of(responsavel));
	}

	public boolean manual() {
		return responsavel.isPresent();
	}
}
