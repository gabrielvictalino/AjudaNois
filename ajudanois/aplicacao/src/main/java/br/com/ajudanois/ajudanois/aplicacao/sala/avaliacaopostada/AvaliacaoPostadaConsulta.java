package br.com.ajudanois.ajudanois.aplicacao.sala.avaliacaopostada;

import java.util.Objects;
import java.util.Optional;

import dev.sauloaraujo.d5.framework.aplicacao.impl.Consulta;

/**
 * Pesquisa de avaliações postadas, por sala. O professor é preenchido pelo serviço de aplicação com
 * quem está logado, para ele ver só as das suas salas (RN009); para a coordenação, fica vazio.
 */
public final class AvaliacaoPostadaConsulta extends Consulta<AvaliacaoPostadaOrdenacao> {
	private final Optional<String> sala;
	private final Optional<String> professor;

	public AvaliacaoPostadaConsulta(Optional<AvaliacaoPostadaOrdenacao> ordenacao, Optional<Boolean> descendente,
			Optional<Integer> indicePagina, Optional<Integer> tamanhoPagina, Optional<String> sala,
			Optional<String> professor) {
		super(ordenacao, descendente, indicePagina, tamanhoPagina);
		this.sala = Objects.requireNonNull(sala);
		this.professor = Objects.requireNonNull(professor);
	}

	AvaliacaoPostadaConsulta comProfessor(Optional<String> novoProfessor) {
		return new AvaliacaoPostadaConsulta(getOrdenacao(), Optional.of(isDescendente()),
				Optional.of(getIndicePagina()), Optional.of(getTamanhoPagina()), sala, novoProfessor);
	}

	public Optional<String> getSala() {
		return sala;
	}

	public Optional<String> getProfessor() {
		return professor;
	}
}
