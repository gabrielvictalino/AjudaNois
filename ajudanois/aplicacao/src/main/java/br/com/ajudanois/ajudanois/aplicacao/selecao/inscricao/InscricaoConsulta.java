package br.com.ajudanois.ajudanois.aplicacao.selecao.inscricao;

import java.util.Objects;
import java.util.Optional;

import dev.sauloaraujo.d5.framework.aplicacao.impl.Consulta;

/**
 * Pesquisa das inscrições pelo título do processo ou pelo nome ou código da matéria. O aluno é
 * preenchido pelo serviço de aplicação com quem está logado: cada aluno só vê as próprias (RN013).
 */
public final class InscricaoConsulta extends Consulta<InscricaoOrdenacao> {
	private final Optional<String> termo;
	private final Optional<String> aluno;

	public InscricaoConsulta(Optional<InscricaoOrdenacao> ordenacao, Optional<Boolean> descendente,
			Optional<Integer> indicePagina, Optional<Integer> tamanhoPagina, Optional<String> termo,
			Optional<String> aluno) {
		super(ordenacao, descendente, indicePagina, tamanhoPagina);
		this.termo = Objects.requireNonNull(termo);
		this.aluno = Objects.requireNonNull(aluno);
	}

	InscricaoConsulta comAluno(String novoAluno) {
		return new InscricaoConsulta(getOrdenacao(), Optional.of(isDescendente()), Optional.of(getIndicePagina()),
				Optional.of(getTamanhoPagina()), termo, Optional.of(novoAluno));
	}

	public Optional<String> getTermo() {
		return termo;
	}

	public Optional<String> getAluno() {
		return aluno;
	}
}
