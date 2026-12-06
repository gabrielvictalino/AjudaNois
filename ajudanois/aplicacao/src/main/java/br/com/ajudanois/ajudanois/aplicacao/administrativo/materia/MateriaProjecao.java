package br.com.ajudanois.ajudanois.aplicacao.administrativo.materia;

import java.util.Objects;

import br.com.ajudanois.ajudanois.dominio.administrativo.materia.Materia;
import br.com.ajudanois.ajudanois.dominio.administrativo.materia.MateriaIdentificador;
import dev.sauloaraujo.d5.framework.aplicacao.IProjecao;

/** Linha da lista de matérias. */
public final class MateriaProjecao implements IProjecao<Materia> {
	private final MateriaIdentificador identificador;
	private final String codigo;
	private final String nome;
	private final boolean arquivada;
	private final long quantidadeProfessores;
	private final long quantidadeSalas;
	private final long quantidadeProcessosSeletivos;

	public MateriaProjecao(Long identificador, String codigo, String nome, boolean arquivada,
			long quantidadeProfessores, long quantidadeSalas, long quantidadeProcessosSeletivos) {
		this.identificador = new MateriaIdentificador(Objects.requireNonNull(identificador).toString());
		this.codigo = Objects.requireNonNull(codigo);
		this.nome = Objects.requireNonNull(nome);
		this.arquivada = arquivada;
		this.quantidadeProfessores = quantidadeProfessores;
		this.quantidadeSalas = quantidadeSalas;
		this.quantidadeProcessosSeletivos = quantidadeProcessosSeletivos;
	}

	public MateriaIdentificador getIdentificador() {
		return identificador;
	}

	public String getCodigo() {
		return codigo;
	}

	public String getNome() {
		return nome;
	}

	public boolean isArquivada() {
		return arquivada;
	}

	public long getQuantidadeProfessores() {
		return quantidadeProfessores;
	}

	public long getQuantidadeSalas() {
		return quantidadeSalas;
	}

	public long getQuantidadeProcessosSeletivos() {
		return quantidadeProcessosSeletivos;
	}
}
