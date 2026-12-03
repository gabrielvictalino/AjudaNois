package br.com.ajudanois.ajudanois.aplicacao.selecao.processoseletivo;

import java.util.Objects;
import java.util.Optional;

import br.com.ajudanois.ajudanois.dominio.selecao.processoseletivo.SituacaoProcesso;
import dev.sauloaraujo.d5.framework.aplicacao.impl.Consulta;

/**
 * Pesquisa de processos pelo título, pelo nome ou pelo código da matéria e pela situação (RN016). O
 * professor é preenchido pelo serviço de aplicação com quem está logado; para o coordenador, fica
 * vazio e vêm todos os processos (RN001).
 */
public final class ProcessoSeletivoConsulta extends Consulta<ProcessoSeletivoOrdenacao> {
	private final Optional<String> termo;
	private final Optional<SituacaoProcesso> situacao;
	private final Optional<String> professor;

	public ProcessoSeletivoConsulta(Optional<ProcessoSeletivoOrdenacao> ordenacao, Optional<Boolean> descendente,
			Optional<Integer> indicePagina, Optional<Integer> tamanhoPagina, Optional<String> termo,
			Optional<SituacaoProcesso> situacao, Optional<String> professor) {
		super(ordenacao, descendente, indicePagina, tamanhoPagina);
		this.termo = Objects.requireNonNull(termo);
		this.situacao = Objects.requireNonNull(situacao);
		this.professor = Objects.requireNonNull(professor);
	}

	ProcessoSeletivoConsulta comProfessor(Optional<String> novoProfessor) {
		return new ProcessoSeletivoConsulta(getOrdenacao(), Optional.of(isDescendente()),
				Optional.of(getIndicePagina()), Optional.of(getTamanhoPagina()), termo, situacao, novoProfessor);
	}

	public Optional<String> getTermo() {
		return termo;
	}

	public Optional<SituacaoProcesso> getSituacao() {
		return situacao;
	}

	public Optional<String> getProfessor() {
		return professor;
	}
}
