package br.com.ajudanois.ajudanois.aplicacao.comunicacao.conversa;

import java.util.List;
import java.util.Optional;

import br.com.ajudanois.ajudanois.aplicacao.administrativo.sala.Pessoa;
import br.com.ajudanois.ajudanois.aplicacao.comunicacao.mensagem.MensagemDetalhe;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.SalaIdentificador;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.SituacaoSala;
import br.com.ajudanois.ajudanois.dominio.comunicacao.conversa.ConversaAutorizacoes;
import br.com.ajudanois.ajudanois.dominio.comunicacao.conversa.ConversaIdentificador;
import br.com.ajudanois.ajudanois.dominio.comunicacao.conversa.TipoConversa;
import br.com.ajudanois.ajudanois.dominio.comunicacao.mensagem.MensagemIdentificador;

/**
 * Página da conversa: as mensagens em ordem cronológica e a primeira ainda não lida, onde a página
 * abre (RN015). Na individual, a outra pessoa; no chat e nos comentários, a sala.
 */
public record ConversaDetalhes(ConversaIdentificador identificador, TipoConversa tipo,
		Optional<Pessoa> outraPessoa, Optional<SalaIdentificador> sala, Optional<String> salaNome,
		Optional<SituacaoSala> salaSituacao, List<MensagemDetalhe> mensagens,
		Optional<MensagemIdentificador> primeiraNaoLida, ConversaAutorizacoes autorizacoes) {
}
