package br.com.ajudanois.ajudanois.aplicacao.sala.chamada;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;

import br.com.ajudanois.ajudanois.dominio.administrativo.sala.SalaIdentificador;
import br.com.ajudanois.ajudanois.dominio.sala.chamada.ChamadaIdentificador;
import br.com.ajudanois.ajudanois.dominio.sala.chamada.FormaRegistro;
import br.com.ajudanois.ajudanois.dominio.sala.chamada.SituacaoChamada;

/**
 * Página do link de presença (RN004): a sala, o título e a data, se quem está logado é aluno da sala
 * (RN005) e se já marcou presença.
 */
public record PresencaPeloLink(ChamadaIdentificador chamada, SalaIdentificador sala, String nomeSala,
		String titulo, LocalDate dia, FormaRegistro forma, SituacaoChamada situacao, boolean participa,
		boolean presente, Optional<LocalDateTime> registradaEm, boolean podeMarcar) {
}
