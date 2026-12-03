package br.com.ajudanois.ajudanois.aplicacao.comunicacao.mensagem;

import java.util.Objects;
import java.util.Optional;

import br.com.ajudanois.ajudanois.dominio.comunicacao.conversa.ConversaIdentificador;
import dev.sauloaraujo.d5.framework.aplicacao.impl.Consulta;

/** As mensagens de uma conversa, que é obrigatória: ninguém pesquisa mensagens de todas as conversas. */
public final class MensagemConsulta extends Consulta<MensagemOrdenacao> {
	private final Optional<ConversaIdentificador> conversa;

	public MensagemConsulta(Optional<MensagemOrdenacao> ordenacao, Optional<Boolean> descendente,
			Optional<Integer> indicePagina, Optional<Integer> tamanhoPagina, Optional<ConversaIdentificador> conversa) {
		super(ordenacao, descendente, indicePagina, tamanhoPagina);
		this.conversa = Objects.requireNonNull(conversa);
	}

	public Optional<ConversaIdentificador> getConversa() {
		return conversa;
	}
}
