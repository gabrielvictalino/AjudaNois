package br.com.ajudanois.ajudanois.aplicacao.sala.avaliacaoavulsa;

import java.util.Objects;
import java.util.Optional;

import dev.sauloaraujo.d5.framework.aplicacao.impl.Consulta;

/**
 * Pesquisa de avaliações avulsas, por sala. O professor é preenchido pelo serviço de aplicação com
 * quem está logado, para ele ver só as das suas salas (RN009); para a coordenação, fica vazio.
 */
public final class AvaliacaoAvulsaConsulta extends Consulta<AvaliacaoAvulsaOrdenacao> {
	private final Optional<String> sala;
	private final Optional<String> professor;

	public AvaliacaoAvulsaConsulta(Optional<AvaliacaoAvulsaOrdenacao> ordenacao, Optional<Boolean> descendente,
			Optional<Integer> indicePagina, Optional<Integer> tamanhoPagina, Optional<String> sala,
			Optional<String> professor) {
		super(ordenacao, descendente, indicePagina, tamanhoPagina);
		this.sala = Objects.requireNonNull(sala);
		this.professor = Objects.requireNonNull(professor);
	}

	AvaliacaoAvulsaConsulta comProfessor(Optional<String> novoProfessor) {
		return new AvaliacaoAvulsaConsulta(getOrdenacao(), Optional.of(isDescendente()),
				Optional.of(getIndicePagina()), Optional.of(getTamanhoPagina()), sala, novoProfessor);
	}

	public Optional<String> getSala() {
		return sala;
	}

	public Optional<String> getProfessor() {
		return professor;
	}
}
