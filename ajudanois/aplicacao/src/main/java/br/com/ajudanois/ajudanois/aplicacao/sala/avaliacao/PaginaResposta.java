package br.com.ajudanois.ajudanois.aplicacao.sala.avaliacao;

import java.util.List;

import br.com.ajudanois.ajudanois.aplicacao.administrativo.sala.Pessoa;

/**
 * Página "Avaliar monitor" da avaliação postada (RN006 e RN010): os monitores da sala, as respostas
 * que o aluno já deu e se ele pode responder ou ainda editar e excluir.
 */
public record PaginaResposta(String sala, String salaNome, PostadaParaAluno avaliacao, List<Pessoa> monitores,
		List<MinhaResposta> minhasRespostas, boolean podeResponder, boolean podeAlterar) {
}
