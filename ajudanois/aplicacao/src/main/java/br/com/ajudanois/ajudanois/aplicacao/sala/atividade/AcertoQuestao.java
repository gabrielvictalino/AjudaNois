package br.com.ajudanois.ajudanois.aplicacao.sala.atividade;

import java.util.Optional;

/** Porcentagem de acerto de uma questão de marcar, sobre as entregas feitas (RN012). */
public record AcertoQuestao(int numero, String enunciado, long acertos, long entregas, Optional<Integer> percentual) {
}
