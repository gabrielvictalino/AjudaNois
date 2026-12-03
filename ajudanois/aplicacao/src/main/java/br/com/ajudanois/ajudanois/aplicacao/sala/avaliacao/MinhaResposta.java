package br.com.ajudanois.ajudanois.aplicacao.sala.avaliacao;

import java.time.LocalDateTime;
import java.util.Optional;

import br.com.ajudanois.ajudanois.aplicacao.administrativo.sala.Pessoa;
import br.com.ajudanois.ajudanois.dominio.sala.avaliacao.SituacaoAvaliacao;

/** Resposta do próprio aluno sobre um monitor (RN010 e RN011). */
public record MinhaResposta(Pessoa monitor, int estrelas, String texto, SituacaoAvaliacao situacao,
		Optional<LocalDateTime> alteradaEm, boolean oculta) {
}
