package br.com.ajudanois.ajudanois.aplicacao.sala.avaliacao;

import java.time.LocalDateTime;
import java.util.Optional;

import br.com.ajudanois.ajudanois.aplicacao.administrativo.sala.Pessoa;
import br.com.ajudanois.ajudanois.dominio.sala.avaliacao.SituacaoAvaliacao;

/**
 * RN011: avaliação que o aluno logado enviou, avulsa (tipo AVULSA, identificador da avaliação) ou
 * resposta (tipo RESPOSTA, identificador da avaliação postada e o título dela).
 */
public record MinhaAvaliacao(String tipo, String identificador, String sala, String salaNome,
		Optional<String> titulo, Pessoa monitor, String texto, Optional<Integer> estrelas, LocalDateTime enviadaEm,
		SituacaoAvaliacao situacao, Optional<LocalDateTime> alteradaEm, boolean podeEditar, boolean podeExcluir) {
}
