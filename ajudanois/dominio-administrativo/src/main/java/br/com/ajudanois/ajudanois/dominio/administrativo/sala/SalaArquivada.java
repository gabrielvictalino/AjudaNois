package br.com.ajudanois.ajudanois.dominio.administrativo.sala;

import java.time.LocalDateTime;
import java.util.Objects;

import br.com.ajudanois.ajudanois.dominio.evento.IEventoDominio;

/**
 * RN011: a sala foi arquivada. A chamada aberta (F11, RN012) e a avaliação postada aberta (F13,
 * RN012) se encerram nesse momento e continuam encerradas mesmo que a sala seja desarquivada.
 */
public record SalaArquivada(SalaIdentificador sala, LocalDateTime arquivadaEm) implements IEventoDominio {
	public SalaArquivada {
		Objects.requireNonNull(sala);
		Objects.requireNonNull(arquivadaEm);
	}
}
