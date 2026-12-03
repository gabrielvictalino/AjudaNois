package br.com.ajudanois.ajudanois.aplicacao.administrativo.sala;

import java.time.LocalDate;
import java.util.Objects;
import java.util.Optional;

import org.jspecify.annotations.Nullable;

import br.com.ajudanois.ajudanois.dominio.administrativo.sala.Sala;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.SalaIdentificador;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.SituacaoSala;
import dev.sauloaraujo.d5.framework.aplicacao.IProjecao;

/** Linha da lista de salas. */
public final class SalaProjecao implements IProjecao<Sala> {
	private final SalaIdentificador identificador;
	private final String nome;
	private final String materiaCodigo;
	private final String materiaNome;
	private final SituacaoSala situacao;
	private final Optional<LocalDate> prazoRestauracao;
	private final long quantidadeAlunos;
	private final long quantidadeMonitores;
	private final int maximoMonitores;

	public SalaProjecao(Long identificador, String nome, String materiaCodigo, String materiaNome, boolean arquivada,
			@Nullable LocalDate excluidaEm, long quantidadeAlunos, long quantidadeMonitores, int maximoMonitores) {
		this.identificador = new SalaIdentificador(Objects.requireNonNull(identificador).toString());
		this.nome = Objects.requireNonNull(nome);
		this.materiaCodigo = Objects.requireNonNull(materiaCodigo);
		this.materiaNome = Objects.requireNonNull(materiaNome);
		this.situacao = excluidaEm != null ? SituacaoSala.EXCLUIDA
				: arquivada ? SituacaoSala.ARQUIVADA : SituacaoSala.ATIVA;
		this.prazoRestauracao = Optional.ofNullable(excluidaEm).map(data -> data.plusDays(Sala.DIAS_RESTAURACAO));
		this.quantidadeAlunos = quantidadeAlunos;
		this.quantidadeMonitores = quantidadeMonitores;
		this.maximoMonitores = maximoMonitores;
	}

	public SalaIdentificador getIdentificador() {
		return identificador;
	}

	public String getNome() {
		return nome;
	}

	public String getMateriaCodigo() {
		return materiaCodigo;
	}

	public String getMateriaNome() {
		return materiaNome;
	}

	public SituacaoSala getSituacao() {
		return situacao;
	}

	public Optional<LocalDate> getPrazoRestauracao() {
		return prazoRestauracao;
	}

	public long getQuantidadeAlunos() {
		return quantidadeAlunos;
	}

	public long getQuantidadeMonitores() {
		return quantidadeMonitores;
	}

	public int getMaximoMonitores() {
		return maximoMonitores;
	}
}
