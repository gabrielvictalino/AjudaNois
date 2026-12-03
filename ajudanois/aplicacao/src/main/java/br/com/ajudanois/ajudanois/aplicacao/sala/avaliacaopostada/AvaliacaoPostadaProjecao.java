package br.com.ajudanois.ajudanois.aplicacao.sala.avaliacaopostada;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Objects;

import br.com.ajudanois.ajudanois.dominio.administrativo.sala.SalaIdentificador;
import br.com.ajudanois.ajudanois.dominio.sala.avaliacaopostada.AvaliacaoPostada;
import br.com.ajudanois.ajudanois.dominio.sala.avaliacaopostada.AvaliacaoPostadaIdentificador;
import dev.sauloaraujo.d5.framework.aplicacao.IProjecao;

/** Linha da pesquisa de avaliações postadas: só os dados da postagem, sem as respostas. */
public final class AvaliacaoPostadaProjecao implements IProjecao<AvaliacaoPostada> {
	private final AvaliacaoPostadaIdentificador identificador;
	private final SalaIdentificador sala;
	private final String titulo;
	private final LocalDate prazo;
	private final LocalDateTime postadaEm;

	public AvaliacaoPostadaProjecao(AvaliacaoPostadaIdentificador identificador, SalaIdentificador sala,
			String titulo, LocalDate prazo, LocalDateTime postadaEm) {
		this.identificador = Objects.requireNonNull(identificador);
		this.sala = Objects.requireNonNull(sala);
		this.titulo = Objects.requireNonNull(titulo);
		this.prazo = Objects.requireNonNull(prazo);
		this.postadaEm = Objects.requireNonNull(postadaEm);
	}

	public AvaliacaoPostadaProjecao(Long identificador, Long sala, String titulo, LocalDate prazo,
			LocalDateTime postadaEm) {
		this(new AvaliacaoPostadaIdentificador(identificador.toString()), new SalaIdentificador(sala.toString()),
				titulo, prazo, postadaEm);
	}

	public AvaliacaoPostadaIdentificador getIdentificador() {
		return identificador;
	}

	public SalaIdentificador getSala() {
		return sala;
	}

	public String getTitulo() {
		return titulo;
	}

	public LocalDate getPrazo() {
		return prazo;
	}

	public LocalDateTime getPostadaEm() {
		return postadaEm;
	}
}
