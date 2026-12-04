package br.com.ajudanois.ajudanois.dominio.administrativo.sala;

import java.time.LocalDate;
import java.util.Objects;

import br.com.ajudanois.ajudanois.dominio.Email;

/** Convite por e-mail para um aluno entrar na sala (RN008). Fica pendente até o aluno aceitar ou recusar. */
public record ConviteSala(Email aluno, LocalDate enviadoEm, SituacaoConvite situacao) {
	public ConviteSala {
		Objects.requireNonNull(aluno);
		Objects.requireNonNull(enviadoEm);
		Objects.requireNonNull(situacao);
	}

	public boolean pendente() {
		return situacao == SituacaoConvite.PENDENTE;
	}

	ConviteSala respondido(SituacaoConvite resposta) {
		return new ConviteSala(aluno, enviadoEm, resposta);
	}
}
