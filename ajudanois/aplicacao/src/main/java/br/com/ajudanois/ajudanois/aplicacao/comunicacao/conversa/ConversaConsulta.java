package br.com.ajudanois.ajudanois.aplicacao.comunicacao.conversa;

import java.util.Objects;
import java.util.Optional;

import br.com.ajudanois.ajudanois.dominio.comunicacao.conversa.TipoConversa;
import dev.sauloaraujo.d5.framework.aplicacao.impl.Consulta;

/**
 * As conversas de quem está logado, filtradas pelo tipo e só com as que têm mensagens não lidas.
 * O participante é preenchido pelo serviço de aplicação com quem está logado.
 */
public final class ConversaConsulta extends Consulta<ConversaOrdenacao> {
	private final Optional<TipoConversa> tipo;
	private final Optional<Boolean> naoLidas;
	private final Optional<String> participante;

	public ConversaConsulta(Optional<ConversaOrdenacao> ordenacao, Optional<Boolean> descendente,
			Optional<Integer> indicePagina, Optional<Integer> tamanhoPagina, Optional<TipoConversa> tipo,
			Optional<Boolean> naoLidas, Optional<String> participante) {
		super(ordenacao, descendente, indicePagina, tamanhoPagina);
		this.tipo = Objects.requireNonNull(tipo);
		this.naoLidas = Objects.requireNonNull(naoLidas);
		this.participante = Objects.requireNonNull(participante);
	}

	ConversaConsulta comParticipante(String novoParticipante) {
		return new ConversaConsulta(getOrdenacao(), Optional.of(isDescendente()), Optional.of(getIndicePagina()),
				Optional.of(getTamanhoPagina()), tipo, naoLidas, Optional.of(novoParticipante));
	}

	public Optional<TipoConversa> getTipo() {
		return tipo;
	}

	public Optional<Boolean> getNaoLidas() {
		return naoLidas;
	}

	public Optional<String> getParticipante() {
		return participante;
	}
}
