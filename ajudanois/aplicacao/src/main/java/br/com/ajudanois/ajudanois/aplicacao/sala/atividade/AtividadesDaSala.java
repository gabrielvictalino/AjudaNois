package br.com.ajudanois.ajudanois.aplicacao.sala.atividade;

import java.util.List;

import br.com.ajudanois.ajudanois.dominio.administrativo.sala.SalaIdentificador;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.SituacaoSala;

/** Aba "Atividades" da sala: as atividades e se quem está logado gerencia ou publica (RN001). */
public record AtividadesDaSala(SalaIdentificador sala, String nomeSala, SituacaoSala situacaoSala, boolean gerencia,
		boolean podePublicar, long alunos, List<ResumoAtividade> atividades) {
}
