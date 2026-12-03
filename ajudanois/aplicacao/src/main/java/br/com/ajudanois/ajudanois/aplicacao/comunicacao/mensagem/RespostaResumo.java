package br.com.ajudanois.ajudanois.aplicacao.comunicacao.mensagem;

import br.com.ajudanois.ajudanois.aplicacao.administrativo.sala.Pessoa;
import br.com.ajudanois.ajudanois.dominio.comunicacao.mensagem.MensagemIdentificador;
import br.com.ajudanois.ajudanois.dominio.comunicacao.mensagem.SituacaoMensagem;

/** A mensagem respondida: o autor e um trecho, que leva até ela (RN006). */
public record RespostaResumo(MensagemIdentificador identificador, Pessoa autor, String trecho,
		SituacaoMensagem situacao) {
}
