package br.com.ajudanois.ajudanois.aplicacao.administrativo.sala;

import java.time.LocalDate;

import br.com.ajudanois.ajudanois.dominio.administrativo.sala.SalaIdentificador;

/** Convite que o aluno ainda pode aceitar ou recusar (RN008). */
public record ConvitePendente(SalaIdentificador sala, String nome, String materiaCodigo, String materiaNome,
		LocalDate enviadoEm) {
	/** Usado pela consulta do banco. */
	public ConvitePendente(Long sala, String nome, String materiaCodigo, String materiaNome, LocalDate enviadoEm) {
		this(new SalaIdentificador(sala.toString()), nome, materiaCodigo, materiaNome, enviadoEm);
	}
}
