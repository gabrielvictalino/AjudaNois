package br.com.ajudanois.ajudanois.aplicacao.sala.chamada;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.Optional;

import br.com.ajudanois.ajudanois.dominio.sala.chamada.ChamadaIdentificador;
import br.com.ajudanois.ajudanois.dominio.sala.chamada.FormaRegistro;
import br.com.ajudanois.ajudanois.dominio.sala.chamada.SituacaoChamada;
import br.com.ajudanois.ajudanois.dominio.sala.postagem.PostagemIdentificador;

/**
 * Cartão da chamada no mural da sala (RN013): título, data e situação, também depois de encerrada.
 * O código do link vem só para o aluno que ainda pode marcar presença pelo link, para o botão "Estou
 * presente" (RN003 e RN014); a aula, quando a chamada está ligada a uma (RN003).
 */
public record ChamadaNoMural(ChamadaIdentificador identificador, String titulo, LocalDate dia,
		LocalDateTime abertaEm, FormaRegistro forma, SituacaoChamada situacao, Optional<PostagemIdentificador> aula,
		boolean presente, Optional<String> codigo) {
	public ChamadaNoMural {
		Objects.requireNonNull(identificador);
		Objects.requireNonNull(titulo);
		Objects.requireNonNull(dia);
		Objects.requireNonNull(abertaEm);
		Objects.requireNonNull(forma);
		Objects.requireNonNull(situacao);
		Objects.requireNonNull(aula);
		Objects.requireNonNull(codigo);
	}
}
