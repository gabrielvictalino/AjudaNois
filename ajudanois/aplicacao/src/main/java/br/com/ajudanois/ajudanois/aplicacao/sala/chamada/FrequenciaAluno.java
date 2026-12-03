package br.com.ajudanois.ajudanois.aplicacao.sala.chamada;

import java.util.Optional;

import br.com.ajudanois.ajudanois.aplicacao.administrativo.sala.Pessoa;

/** Percentual de presença de um aluno na sala (RN009 e RN011). */
public record FrequenciaAluno(Pessoa aluno, int presencas, int chamadas, Optional<Integer> percentual,
		boolean naSala) {
}
