package br.com.ajudanois.ajudanois.aplicacao.comunicacao.notificacao;

import java.util.Objects;
import java.util.Optional;

import dev.sauloaraujo.d5.framework.aplicacao.impl.Consulta;

/** Pesquisa da caixa de saída pelo destinatário ou pelo assunto. */
public final class NotificacaoConsulta extends Consulta<NotificacaoOrdenacao> {
	private final Optional<String> termo;

	public NotificacaoConsulta(Optional<NotificacaoOrdenacao> ordenacao, Optional<Boolean> descendente,
			Optional<Integer> indicePagina, Optional<Integer> tamanhoPagina, Optional<String> termo) {
		super(ordenacao, descendente, indicePagina, tamanhoPagina);
		this.termo = Objects.requireNonNull(termo);
	}

	public Optional<String> getTermo() {
		return termo;
	}
}
