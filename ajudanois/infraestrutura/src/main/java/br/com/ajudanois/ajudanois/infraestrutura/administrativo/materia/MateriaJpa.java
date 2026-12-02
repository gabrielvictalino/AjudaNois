package br.com.ajudanois.ajudanois.infraestrutura.administrativo.materia;

import java.util.HashSet;
import java.util.Set;

import org.jspecify.annotations.Nullable;

import br.com.ajudanois.ajudanois.dominio.administrativo.materia.Materia;
import br.com.ajudanois.ajudanois.dominio.administrativo.materia.MateriaCodigo;
import dev.sauloaraujo.d5.framework.infraestrutura.IAgregadoJpa;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "MAT_MATERIA")
public class MateriaJpa implements IAgregadoJpa<Materia> {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "MAT_ID", updatable = false)
	private @Nullable Long identificador;

	@Column(name = "MAT_CD", unique = true)
	@NotNull
	@Size(max = MateriaCodigo.TAMANHO)
	private String codigo;

	@Column(name = "MAT_NM")
	@NotNull
	@Size(max = Materia.NOME_TAMANHO)
	private String nome;

	@Column(name = "MAT_DS")
	@Size(max = Materia.DESCRICAO_TAMANHO)
	private @Nullable String descricao;

	@Column(name = "MAT_ARQUIVADA")
	private boolean arquivada;

	@ElementCollection(fetch = FetchType.EAGER)
	@CollectionTable(name = "MAT_PROFESSOR", joinColumns = @JoinColumn(name = "MAT_ID"))
	@Column(name = "USU_EMAIL")
	private Set<String> professores = new HashSet<>();

	protected MateriaJpa() {
	}

	public MateriaJpa(@Nullable Long identificador, String codigo, String nome, @Nullable String descricao,
			boolean arquivada, Set<String> professores) {
		this.identificador = identificador;
		this.codigo = codigo;
		this.nome = nome;
		this.descricao = descricao;
		this.arquivada = arquivada;
		this.professores = new HashSet<>(professores);
	}

	public @Nullable Long getIdentificador() {
		return identificador;
	}

	public String getCodigo() {
		return codigo;
	}

	public String getNome() {
		return nome;
	}

	public @Nullable String getDescricao() {
		return descricao;
	}

	public boolean isArquivada() {
		return arquivada;
	}

	public Set<String> getProfessores() {
		return professores;
	}
}
