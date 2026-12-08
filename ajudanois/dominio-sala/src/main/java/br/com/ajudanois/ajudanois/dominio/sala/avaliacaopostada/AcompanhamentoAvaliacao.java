package br.com.ajudanois.ajudanois.dominio.sala.avaliacaopostada;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import br.com.ajudanois.ajudanois.dominio.administrativo.sala.SalaIdentificador;
import br.com.ajudanois.ajudanois.dominio.sala.avaliacao.IAvaliacao;
import dev.sauloaraujo.d5.framework.dominio.IObjetoValor;

/**
 * RN007: o que o professor da sala e a coordenação veem da avaliação postada. Não carrega a
 * avaliação inteira, que guarda os autores: as respostas vêm pelo proxy anônimo (RN008).
 */
public record AcompanhamentoAvaliacao(AvaliacaoPostadaIdentificador identificador, SalaIdentificador sala,
		String titulo, LocalDateTime postadaEm, LocalDate prazo, Optional<String> instrucoes,
		SituacaoAvaliacaoPostada situacao, long respondentes, int alunosAtivos, List<MediaMonitor> medias, List<IAvaliacao> respostas)
		implements IObjetoValor {
	public AcompanhamentoAvaliacao {
		Objects.requireNonNull(identificador);
		Objects.requireNonNull(sala);
		Objects.requireNonNull(titulo);
		Objects.requireNonNull(postadaEm);
		Objects.requireNonNull(prazo);
		Objects.requireNonNull(instrucoes);
		Objects.requireNonNull(situacao);
		medias = List.copyOf(medias);
		respostas = List.copyOf(respostas);
	}
}
