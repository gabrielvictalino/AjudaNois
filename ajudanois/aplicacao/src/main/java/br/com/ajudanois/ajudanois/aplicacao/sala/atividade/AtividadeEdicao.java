package br.com.ajudanois.ajudanois.aplicacao.sala.atividade;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import br.com.ajudanois.ajudanois.dominio.administrativo.sala.SalaIdentificador;
import br.com.ajudanois.ajudanois.dominio.sala.atividade.AtividadeIdentificador;
import br.com.ajudanois.ajudanois.dominio.sala.atividade.RegraAtraso;

/**
 * Dados da página de edição, com o que está bloqueado: as questões depois da primeira entrega (RN009)
 * e as regras de atraso depois da primeira entrega atrasada (RN017).
 */
public record AtividadeEdicao(AtividadeIdentificador identificador, SalaIdentificador sala, String nomeSala,
		String titulo, Optional<String> instrucoes, LocalDateTime prazo, List<QuestaoDetalhe> questoes,
		RegraAtraso atraso, boolean questoesBloqueadas, boolean regrasBloqueadas) {
}
