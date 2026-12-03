package br.com.ajudanois.ajudanois.aplicacao.administrativo.sala;

import java.util.Objects;

/** Participante mostrado na tela, com o nome do cadastro (F09) ou o e-mail, se ainda não tiver nome. */
public record Pessoa(String email, String nome) implements Comparable<Pessoa> {
	public Pessoa {
		Objects.requireNonNull(email);
		Objects.requireNonNull(nome);
	}

	@Override
	public int compareTo(Pessoa outra) {
		return nome.compareToIgnoreCase(outra.nome);
	}
}
