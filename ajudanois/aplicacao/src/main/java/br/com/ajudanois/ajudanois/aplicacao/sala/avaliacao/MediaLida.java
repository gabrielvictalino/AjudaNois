package br.com.ajudanois.ajudanois.aplicacao.sala.avaliacao;

import java.util.Optional;

import br.com.ajudanois.ajudanois.aplicacao.administrativo.sala.Pessoa;

/** RN007: média das estrelas do monitor (vazia sem respostas) e quantas respostas entraram nela. */
public record MediaLida(Pessoa monitor, Optional<Double> media, long respostas) {
}
