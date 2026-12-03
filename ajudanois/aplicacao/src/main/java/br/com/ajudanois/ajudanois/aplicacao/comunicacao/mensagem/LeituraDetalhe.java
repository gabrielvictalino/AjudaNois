package br.com.ajudanois.ajudanois.aplicacao.comunicacao.mensagem;

import java.time.LocalDateTime;

import br.com.ajudanois.ajudanois.aplicacao.administrativo.sala.Pessoa;

/** Quem leu e quando (RN009). */
public record LeituraDetalhe(Pessoa leitor, LocalDateTime lidaEm) {
}
