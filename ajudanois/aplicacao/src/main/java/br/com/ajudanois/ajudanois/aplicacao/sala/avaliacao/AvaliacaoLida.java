package br.com.ajudanois.ajudanois.aplicacao.sala.avaliacao;

import java.time.LocalDateTime;
import java.util.Optional;

import br.com.ajudanois.ajudanois.aplicacao.administrativo.sala.Pessoa;
import br.com.ajudanois.ajudanois.dominio.sala.avaliacao.SituacaoAvaliacao;

/**
 * Avaliação como quem lê a vê (RN008): o autor é sempre "Aluno anônimo", e a excluída vem sem texto
 * nem nota (RN010). O tipo é AVULSA ou RESPOSTA.
 */
public record AvaliacaoLida(String tipo, String sala, String salaNome, Pessoa monitor, String autor, String texto,
		Optional<Integer> estrelas, LocalDateTime enviadaEm, SituacaoAvaliacao situacao,
		Optional<LocalDateTime> alteradaEm) {
}
