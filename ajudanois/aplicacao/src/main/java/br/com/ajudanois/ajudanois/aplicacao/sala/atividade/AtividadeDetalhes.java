package br.com.ajudanois.ajudanois.aplicacao.sala.atividade;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import br.com.ajudanois.ajudanois.aplicacao.administrativo.sala.Pessoa;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.SalaIdentificador;
import br.com.ajudanois.ajudanois.dominio.sala.atividade.AtividadeAutorizacoes;
import br.com.ajudanois.ajudanois.dominio.sala.atividade.AtividadeIdentificador;
import br.com.ajudanois.ajudanois.dominio.sala.atividade.RegraAtraso;
import br.com.ajudanois.ajudanois.dominio.sala.entrega.SituacaoEntrega;

/**
 * Página da atividade: os dados, as questões (com o gabarito só para quem gerencia), as regras de
 * atraso (RN005) e, para o aluno, a situação e a própria entrega.
 */
public record AtividadeDetalhes(AtividadeIdentificador identificador, SalaIdentificador sala, String nomeSala,
		Pessoa autor, String titulo, Optional<String> instrucoes, LocalDateTime prazo, LocalDateTime publicadaEm,
		Optional<LocalDateTime> editadaEm, List<QuestaoDetalhe> questoes, BigDecimal totalPontos,
		boolean correcaoAutomatica, RegraAtraso atraso, boolean prazoTerminou, boolean recebeEntregas,
		boolean possuiEntregas, boolean possuiEntregaAtrasada, Optional<SituacaoEntrega> minhaSituacao,
		Optional<MinhaEntrega> minhaEntrega, AtividadeAutorizacoes autorizacoes) {
}
