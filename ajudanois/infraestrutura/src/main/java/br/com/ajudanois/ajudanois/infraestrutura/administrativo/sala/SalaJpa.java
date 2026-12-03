package br.com.ajudanois.ajudanois.infraestrutura.administrativo.sala;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.jspecify.annotations.Nullable;

import br.com.ajudanois.ajudanois.dominio.administrativo.sala.CodigoConvite;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.Sala;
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
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "SAL_SALA")
public class SalaJpa implements IAgregadoJpa<Sala> {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "SAL_ID", updatable = false)
	private @Nullable Long identificador;

	@Column(name = "SAL_NM")
	@NotNull
	@Size(max = Sala.NOME_TAMANHO)
	private String nome;

	/** Identificador da matéria (MAT_MATERIA.MAT_ID). */
	@Column(name = "MAT_ID")
	@NotNull
	private Long materia;

	@Column(name = "SAL_DS")
	@Size(max = Sala.DESCRICAO_TAMANHO)
	private @Nullable String descricao;

	@Column(name = "SAL_MAX_MONITORES")
	private int maximoMonitores;

	@Column(name = "SAL_CODIGO", unique = true)
	@NotNull
	@Size(max = CodigoConvite.TAMANHO)
	private String codigoConvite;

	@Column(name = "SAL_CRIADA_POR")
	@NotNull
	private String criadaPor;

	@Column(name = "SAL_ARQUIVADA")
	private boolean arquivada;

	@Column(name = "SAL_EXCLUIDA_EM")
	private @Nullable LocalDate excluidaEm;

	@ElementCollection(fetch = FetchType.EAGER)
	@CollectionTable(name = "SAL_PROFESSOR", joinColumns = @JoinColumn(name = "SAL_ID"))
	@Column(name = "USU_EMAIL")
	private Set<String> professores = new HashSet<>();

	@ElementCollection(fetch = FetchType.EAGER)
	@CollectionTable(name = "SAL_MONITOR", joinColumns = @JoinColumn(name = "SAL_ID"))
	@Column(name = "USU_EMAIL")
	private Set<String> monitores = new HashSet<>();

	@ElementCollection(fetch = FetchType.EAGER)
	@CollectionTable(name = "SAL_ALUNO", joinColumns = @JoinColumn(name = "SAL_ID"))
	@Column(name = "USU_EMAIL")
	private Set<String> alunos = new HashSet<>();

	@ElementCollection(fetch = FetchType.EAGER)
	@CollectionTable(name = "SAL_CODIGO_ANTERIOR", joinColumns = @JoinColumn(name = "SAL_ID"))
	@Column(name = "SAL_CODIGO", unique = true)
	private Set<String> codigosAnteriores = new HashSet<>();

	@ElementCollection(fetch = FetchType.EAGER)
	@CollectionTable(name = "SAL_CONVITE", joinColumns = @JoinColumn(name = "SAL_ID"))
	@OrderColumn(name = "CNV_ORDEM")
	private List<ConviteSalaJpa> convites = new ArrayList<>();

	protected SalaJpa() {
	}

	public SalaJpa(@Nullable Long identificador, String nome, Long materia, @Nullable String descricao,
			int maximoMonitores, String codigoConvite, String criadaPor, boolean arquivada,
			@Nullable LocalDate excluidaEm, Set<String> professores, Set<String> monitores, Set<String> alunos,
			Set<String> codigosAnteriores, List<ConviteSalaJpa> convites) {
		this.identificador = identificador;
		this.nome = nome;
		this.materia = materia;
		this.descricao = descricao;
		this.maximoMonitores = maximoMonitores;
		this.codigoConvite = codigoConvite;
		this.criadaPor = criadaPor;
		this.arquivada = arquivada;
		this.excluidaEm = excluidaEm;
		this.professores = new HashSet<>(professores);
		this.monitores = new HashSet<>(monitores);
		this.alunos = new HashSet<>(alunos);
		this.codigosAnteriores = new HashSet<>(codigosAnteriores);
		this.convites = new ArrayList<>(convites);
	}

	public @Nullable Long getIdentificador() {
		return identificador;
	}

	public String getNome() {
		return nome;
	}

	public Long getMateria() {
		return materia;
	}

	public @Nullable String getDescricao() {
		return descricao;
	}

	public int getMaximoMonitores() {
		return maximoMonitores;
	}

	public String getCodigoConvite() {
		return codigoConvite;
	}

	public String getCriadaPor() {
		return criadaPor;
	}

	public boolean isArquivada() {
		return arquivada;
	}

	public @Nullable LocalDate getExcluidaEm() {
		return excluidaEm;
	}

	public Set<String> getProfessores() {
		return professores;
	}

	public Set<String> getMonitores() {
		return monitores;
	}

	public Set<String> getAlunos() {
		return alunos;
	}

	public Set<String> getCodigosAnteriores() {
		return codigosAnteriores;
	}

	public List<ConviteSalaJpa> getConvites() {
		return convites;
	}
}
