package br.com.ajudanois.ajudanois.aplicacao.sala.chamada;

import java.time.LocalDateTime;
import java.util.Optional;

import br.com.ajudanois.ajudanois.aplicacao.administrativo.sala.Pessoa;

/**
 * Linha da lista de presenças (RN011): o aluno, se está presente e, na presença manual, quem a
 * registrou (RN007). {@code naSala} diz se ele ainda é aluno da sala (RN012).
 */
public record AlunoNaChamada(Pessoa aluno, boolean presente, Optional<LocalDateTime> registradaEm, boolean manual,
		Optional<Pessoa> responsavel, boolean naSala) {
}
