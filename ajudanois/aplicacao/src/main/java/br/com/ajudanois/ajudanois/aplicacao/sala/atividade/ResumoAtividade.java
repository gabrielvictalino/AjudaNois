package br.com.ajudanois.ajudanois.aplicacao.sala.atividade;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

import br.com.ajudanois.ajudanois.dominio.sala.atividade.AtividadeIdentificador;
import br.com.ajudanois.ajudanois.dominio.sala.atividade.RegraAtraso;
import br.com.ajudanois.ajudanois.dominio.sala.entrega.SituacaoEntrega;

/**
 * Atividade na aba "Atividades" e no mural (RN014): prazo, questões, total de pontos e regra de
 * atraso. Quem gerencia vê as entregas; o aluno, a própria situação e a nota.
 */
public record ResumoAtividade(AtividadeIdentificador identificador, String titulo, LocalDateTime prazo,
		LocalDateTime publicadaEm, int quantidadeQuestoes, BigDecimal totalPontos, boolean correcaoAutomatica,
		RegraAtraso atraso, boolean prazoTerminou, boolean recebeEntregas, long entregas, long aguardandoCorrecao,
		Optional<SituacaoEntrega> minhaSituacao, Optional<MinhaEntrega> minhaEntrega) {
}
