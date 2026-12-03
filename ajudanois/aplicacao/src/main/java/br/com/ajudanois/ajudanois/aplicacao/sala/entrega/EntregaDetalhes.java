package br.com.ajudanois.ajudanois.aplicacao.sala.entrega;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import br.com.ajudanois.ajudanois.aplicacao.administrativo.sala.Pessoa;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.SalaIdentificador;
import br.com.ajudanois.ajudanois.dominio.sala.atividade.AtividadeIdentificador;
import br.com.ajudanois.ajudanois.dominio.sala.atividade.Nota;
import br.com.ajudanois.ajudanois.dominio.sala.atividade.RegraAtraso;
import br.com.ajudanois.ajudanois.dominio.sala.entrega.EntregaAutorizacoes;
import br.com.ajudanois.ajudanois.dominio.sala.entrega.EntregaIdentificador;
import br.com.ajudanois.ajudanois.dominio.sala.entrega.SituacaoEntrega;

/**
 * Página da entrega, para o próprio aluno e para quem gerencia (RN013): as respostas com os pontos, a
 * nota antes da penalidade, o desconto e a nota final (RN015), e o comentário de correção.
 */
public record EntregaDetalhes(EntregaIdentificador identificador, AtividadeIdentificador atividade,
		String tituloAtividade, SalaIdentificador sala, String nomeSala, Pessoa aluno, LocalDateTime prazo,
		LocalDateTime entregueEm, boolean atrasada, SituacaoEntrega situacao, RegraAtraso atraso,
		BigDecimal totalPontos, BigDecimal pontosObtidos, Optional<Nota> nota, Optional<String> comentario,
		Optional<LocalDateTime> corrigidaEm, List<RespostaDetalhe> respostas, EntregaAutorizacoes autorizacoes) {
}
