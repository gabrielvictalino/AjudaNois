package br.com.ajudanois.ajudanois.aplicacao.administrativo.sala;

import java.time.LocalDate;

import br.com.ajudanois.ajudanois.dominio.administrativo.sala.ConviteSala;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.SalaIdentificador;

/** Convite que o aluno ainda pode aceitar ou recusar (RN008). */
public record ConvitePendente(SalaIdentificador sala, String nome, String materiaCodigo, String materiaNome,
		LocalDate validade) {
	/** Usado pela consulta do banco, com a data de envio do convite. */
	public ConvitePendente(Long sala, String nome, String materiaCodigo, String materiaNome, LocalDate enviadoEm) {
		this(new SalaIdentificador(sala.toString()), nome, materiaCodigo, materiaNome,
				enviadoEm.plusDays(ConviteSala.DIAS_VALIDADE));
	}
}
