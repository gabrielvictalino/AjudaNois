package br.com.ajudanois.ajudanois.aplicacao.sala.relatoriomonitoria;

import java.util.Objects;

import br.com.ajudanois.ajudanois.dominio.administrativo.sala.SalaIdentificador;

/** Sala ativa em que quem está logado é monitor, para escolher ao criar o relatório (RN001). */
public record SalaDoMonitor(SalaIdentificador identificador, String nome) {
	public SalaDoMonitor {
		Objects.requireNonNull(identificador);
		Objects.requireNonNull(nome);
	}

	/** Chamado pela consulta JPQL. */
	public SalaDoMonitor(Long identificador, String nome) {
		this(new SalaIdentificador(identificador.toString()), nome);
	}
}
