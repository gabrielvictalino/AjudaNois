package br.com.ajudanois.ajudanois.aplicacao.sala.atividade;

import java.time.LocalDateTime;
import java.util.Objects;

import br.com.ajudanois.ajudanois.dominio.sala.atividade.Atividade;
import br.com.ajudanois.ajudanois.dominio.sala.atividade.AtividadeIdentificador;
import dev.sauloaraujo.d5.framework.aplicacao.IProjecao;

/** Linha da pesquisa de atividades da sala, para quem gerencia (RN012). */
public final class AtividadeProjecao implements IProjecao<Atividade> {
	private final AtividadeIdentificador identificador;
	private final String titulo;
	private final LocalDateTime prazo;
	private final LocalDateTime publicadaEm;
	private final long entregas;

	public AtividadeProjecao(AtividadeIdentificador identificador, String titulo, LocalDateTime prazo,
			LocalDateTime publicadaEm, long entregas) {
		this.identificador = Objects.requireNonNull(identificador);
		this.titulo = Objects.requireNonNull(titulo);
		this.prazo = Objects.requireNonNull(prazo);
		this.publicadaEm = Objects.requireNonNull(publicadaEm);
		this.entregas = entregas;
	}

	/** Chamado pela consulta JPQL com os tipos das colunas. */
	public AtividadeProjecao(Long identificador, String titulo, LocalDateTime prazo, LocalDateTime publicadaEm,
			long entregas) {
		this(new AtividadeIdentificador(Objects.requireNonNull(identificador).toString()), titulo, prazo, publicadaEm,
				entregas);
	}

	public AtividadeIdentificador getIdentificador() {
		return identificador;
	}

	public String getTitulo() {
		return titulo;
	}

	public LocalDateTime getPrazo() {
		return prazo;
	}

	public LocalDateTime getPublicadaEm() {
		return publicadaEm;
	}

	public long getEntregas() {
		return entregas;
	}
}
