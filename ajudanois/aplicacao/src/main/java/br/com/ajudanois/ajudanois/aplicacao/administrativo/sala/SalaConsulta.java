package br.com.ajudanois.ajudanois.aplicacao.administrativo.sala;

import java.util.Objects;
import java.util.Optional;

import dev.sauloaraujo.d5.framework.aplicacao.impl.Consulta;

/**
 * Pesquisa de salas pelo nome, pela matéria ou pelo código da matéria, dentro de uma aba (RN014). O
 * participante é preenchido pelo serviço de aplicação com quem está logado; para o coordenador, fica
 * vazio e vêm todas as salas.
 */
public final class SalaConsulta extends Consulta<SalaOrdenacao> {
	private final Optional<String> termo;
	private final Optional<SalaAba> aba;
	private final Optional<String> participante;

	public SalaConsulta(Optional<SalaOrdenacao> ordenacao, Optional<Boolean> descendente,
			Optional<Integer> indicePagina, Optional<Integer> tamanhoPagina, Optional<String> termo,
			Optional<SalaAba> aba, Optional<String> participante) {
		super(ordenacao, descendente, indicePagina, tamanhoPagina);
		this.termo = Objects.requireNonNull(termo);
		this.aba = Objects.requireNonNull(aba);
		this.participante = Objects.requireNonNull(participante);
	}

	SalaConsulta comParticipante(Optional<String> novoParticipante) {
		return new SalaConsulta(getOrdenacao(), Optional.of(isDescendente()), Optional.of(getIndicePagina()),
				Optional.of(getTamanhoPagina()), termo, aba, novoParticipante);
	}

	public Optional<String> getTermo() {
		return termo;
	}

	public Optional<SalaAba> getAba() {
		return aba;
	}

	public Optional<String> getParticipante() {
		return participante;
	}
}
