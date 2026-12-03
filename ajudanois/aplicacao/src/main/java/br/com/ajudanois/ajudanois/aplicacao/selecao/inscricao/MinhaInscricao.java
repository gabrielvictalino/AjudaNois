package br.com.ajudanois.ajudanois.aplicacao.selecao.inscricao;

import br.com.ajudanois.ajudanois.dominio.selecao.inscricao.InscricaoIdentificador;

/** A inscrição do aluno logado num processo, mostrada na lista e na página do processo (F03, RN013). */
public record MinhaInscricao(InscricaoIdentificador identificador, SituacaoParaAluno situacao, boolean ativa) {
}
