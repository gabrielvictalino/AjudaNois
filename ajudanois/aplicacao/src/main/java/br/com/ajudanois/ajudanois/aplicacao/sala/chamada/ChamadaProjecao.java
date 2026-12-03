package br.com.ajudanois.ajudanois.aplicacao.sala.chamada;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.Optional;

import org.jspecify.annotations.Nullable;

import br.com.ajudanois.ajudanois.dominio.sala.chamada.Chamada;
import br.com.ajudanois.ajudanois.dominio.sala.chamada.ChamadaIdentificador;
import br.com.ajudanois.ajudanois.dominio.sala.chamada.FormaRegistro;
import br.com.ajudanois.ajudanois.dominio.sala.chamada.SituacaoChamada;
import dev.sauloaraujo.d5.framework.aplicacao.IProjecao;

/**
 * Linha da lista de chamadas da sala. A situação é a do momento da consulta: a chamada aberta conta
 * como encerrada depois do prazo (RN006) ou com a sala arquivada (RN012).
 */
public final class ChamadaProjecao implements IProjecao<Chamada> {
	private final ChamadaIdentificador identificador;
	private final String titulo;
	private final LocalDate dia;
	private final FormaRegistro forma;
	private final SituacaoChamada situacao;
	private final LocalDateTime abertaEm;
	private final Optional<LocalDateTime> encerradaEm;
	private final long quantidadeAlunos;
	private final long quantidadePresentes;

	public ChamadaProjecao(ChamadaIdentificador identificador, String titulo, LocalDate dia, FormaRegistro forma,
			SituacaoChamada situacao, LocalDateTime abertaEm, Optional<LocalDateTime> encerradaEm,
			long quantidadeAlunos, long quantidadePresentes) {
		this.identificador = Objects.requireNonNull(identificador);
		this.titulo = Objects.requireNonNull(titulo);
		this.dia = Objects.requireNonNull(dia);
		this.forma = Objects.requireNonNull(forma);
		this.situacao = Objects.requireNonNull(situacao);
		this.abertaEm = Objects.requireNonNull(abertaEm);
		this.encerradaEm = Objects.requireNonNull(encerradaEm);
		this.quantidadeAlunos = quantidadeAlunos;
		this.quantidadePresentes = quantidadePresentes;
	}

	/** Chamado pela consulta JPQL com os tipos das colunas. */
	public ChamadaProjecao(Long identificador, String titulo, LocalDate dia, FormaRegistro forma,
			@Nullable Integer limiteHoras, LocalDateTime abertaEm, @Nullable LocalDateTime encerradaEm,
			boolean cancelada, boolean salaInativa, long quantidadeAlunos, long quantidadePresentes) {
		this(new ChamadaIdentificador(Objects.requireNonNull(identificador).toString()), titulo, dia, forma,
				situacao(abertaEm, limiteHoras, encerradaEm, cancelada, salaInativa, LocalDateTime.now()), abertaEm,
				encerramento(abertaEm, limiteHoras, encerradaEm, cancelada, LocalDateTime.now()), quantidadeAlunos,
				quantidadePresentes);
	}

	private static LocalDateTime prazo(LocalDateTime abertaEm, @Nullable Integer limiteHoras) {
		return abertaEm.plusHours(limiteHoras == null ? Chamada.LIMITE_MAXIMO_HORAS : limiteHoras);
	}

	private static SituacaoChamada situacao(LocalDateTime abertaEm, @Nullable Integer limiteHoras,
			@Nullable LocalDateTime encerradaEm, boolean cancelada, boolean salaInativa, LocalDateTime agora) {
		if (cancelada) {
			return SituacaoChamada.CANCELADA;
		}
		return encerradaEm != null || salaInativa || !agora.isBefore(prazo(abertaEm, limiteHoras))
				? SituacaoChamada.ENCERRADA
				: SituacaoChamada.ABERTA;
	}

	private static Optional<LocalDateTime> encerramento(LocalDateTime abertaEm, @Nullable Integer limiteHoras,
			@Nullable LocalDateTime encerradaEm, boolean cancelada, LocalDateTime agora) {
		if (cancelada || encerradaEm != null) {
			return Optional.ofNullable(encerradaEm);
		}
		var prazo = prazo(abertaEm, limiteHoras);
		return agora.isBefore(prazo) ? Optional.empty() : Optional.of(prazo);
	}

	public ChamadaIdentificador getIdentificador() {
		return identificador;
	}

	public String getTitulo() {
		return titulo;
	}

	public LocalDate getDia() {
		return dia;
	}

	public FormaRegistro getForma() {
		return forma;
	}

	public SituacaoChamada getSituacao() {
		return situacao;
	}

	public LocalDateTime getAbertaEm() {
		return abertaEm;
	}

	public Optional<LocalDateTime> getEncerradaEm() {
		return encerradaEm;
	}

	public long getQuantidadeAlunos() {
		return quantidadeAlunos;
	}

	public long getQuantidadePresentes() {
		return quantidadePresentes;
	}
}
