package br.com.ajudanois.ajudanois.aplicacao.sala.atividade;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import br.com.ajudanois.ajudanois.dominio.administrativo.sala.SalaIdentificador;
import br.com.ajudanois.ajudanois.dominio.sala.atividade.AtividadeIdentificador;

/**
 * Acompanhamento das entregas (RN012): os alunos com a situação de cada um, quantos entregaram, a média
 * das entregas corrigidas (quem não entregou não entra, RN010) e o acerto de cada questão de marcar.
 */
public record AcompanhamentoAtividade(AtividadeIdentificador identificador, SalaIdentificador sala, String nomeSala,
		String titulo, LocalDateTime prazo, BigDecimal totalPontos, List<AlunoNaAtividade> alunos, long entregues,
		long corrigidas, Optional<BigDecimal> media, List<AcertoQuestao> acertos) {
}
