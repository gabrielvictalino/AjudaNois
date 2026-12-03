package br.com.ajudanois.ajudanois.aplicacao.selecao.inscricao;

import java.util.Objects;

import br.com.ajudanois.ajudanois.dominio.selecao.inscricao.SituacaoInscricao;
import br.com.ajudanois.ajudanois.dominio.selecao.processoseletivo.SituacaoProcesso;

/**
 * F03, RN013: a situação da inscrição como o aluno a vê. A inscrição que aguarda avaliação aparece
 * como "Inscrito" com as inscrições abertas e como "Aguardando resultado" depois; num processo
 * cancelado pelo professor, aparece como cancelada.
 */
public enum SituacaoParaAluno {
	INSCRITO, AGUARDANDO_RESULTADO, APROVADO, REPROVADO, CANCELADO;

	public static SituacaoParaAluno de(SituacaoInscricao inscricao, SituacaoProcesso processo) {
		Objects.requireNonNull(inscricao);
		Objects.requireNonNull(processo);
		return switch (inscricao) {
		case APROVADA -> APROVADO;
		case REPROVADA -> REPROVADO;
		case CANCELADA -> CANCELADO;
		case INSCRITA -> switch (processo) {
		case CANCELADO -> CANCELADO;
		case AGENDADO, INSCRICOES_ABERTAS -> INSCRITO;
		case EM_AVALIACAO, FINALIZADO -> AGUARDANDO_RESULTADO;
		};
		};
	}
}
