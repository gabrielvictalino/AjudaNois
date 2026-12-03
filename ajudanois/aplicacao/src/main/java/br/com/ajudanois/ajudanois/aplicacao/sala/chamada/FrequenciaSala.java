package br.com.ajudanois.ajudanois.aplicacao.sala.chamada;

import java.util.List;

import br.com.ajudanois.ajudanois.dominio.administrativo.sala.SalaIdentificador;

/** Resumo de presença da sala para o monitor e o professor (RN011). */
public record FrequenciaSala(SalaIdentificador sala, String nomeSala, int chamadasEncerradas,
		List<FrequenciaAluno> alunos) {
}
