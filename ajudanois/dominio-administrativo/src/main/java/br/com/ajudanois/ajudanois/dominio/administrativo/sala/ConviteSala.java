package br.com.ajudanois.ajudanois.dominio.administrativo.sala;

import java.time.LocalDate;
import java.util.Objects;

import org.apache.commons.lang3.Validate;

import br.com.ajudanois.ajudanois.dominio.Email;

/**
 * Convite por e-mail para um aluno entrar na sala (RN008). Fica pendente até o aluno aceitar ou
 * recusar e vence {@value #DIAS_VALIDADE} dias depois do envio.
 */
public record ConviteSala(Email aluno, LocalDate enviadoEm, SituacaoConvite situacao) {
	public static final int DIAS_VALIDADE = 7;

	public ConviteSala {
		Objects.requireNonNull(aluno);
		Objects.requireNonNull(enviadoEm);
		Objects.requireNonNull(situacao);
		Validate.isTrue(situacao != SituacaoConvite.EXPIRADO, "O convite vencido continua guardado como pendente");
	}

	public LocalDate validade() {
		return enviadoEm.plusDays(DIAS_VALIDADE);
	}

	/** Pendente e ainda dentro do prazo. */
	public boolean pendente(LocalDate hoje) {
		return situacao == SituacaoConvite.PENDENTE && !hoje.isAfter(validade());
	}

	/** A situação que a pessoa vê: o pendente vencido aparece como expirado. */
	public SituacaoConvite situacaoEm(LocalDate hoje) {
		return situacao == SituacaoConvite.PENDENTE && hoje.isAfter(validade()) ? SituacaoConvite.EXPIRADO
				: situacao;
	}

	ConviteSala respondido(SituacaoConvite resposta) {
		return new ConviteSala(aluno, enviadoEm, resposta);
	}
}
