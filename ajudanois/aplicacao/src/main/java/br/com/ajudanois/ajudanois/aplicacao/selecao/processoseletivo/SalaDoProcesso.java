package br.com.ajudanois.ajudanois.aplicacao.selecao.processoseletivo;

import java.util.Objects;

import br.com.ajudanois.ajudanois.dominio.administrativo.sala.SalaIdentificador;

/** Sala do Classroom que pode receber os monitores do processo, com a ocupação (RN006, RN013). */
public record SalaDoProcesso(SalaIdentificador identificador, String nome, int monitores, int maximoMonitores,
		boolean ativa) {
	public SalaDoProcesso {
		Objects.requireNonNull(identificador);
		Objects.requireNonNull(nome);
	}
}
