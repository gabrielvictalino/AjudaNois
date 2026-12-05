package br.com.ajudanois.ajudanois.infraestrutura.selecao.processoseletivo;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.hibernate.annotations.ColumnDefault;
import org.jspecify.annotations.Nullable;

import br.com.ajudanois.ajudanois.dominio.Email;
import br.com.ajudanois.ajudanois.dominio.selecao.processoseletivo.ProcessoSeletivo;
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
@Table(name = "PSE_PROCESSO")
public class ProcessoSeletivoJpa implements IAgregadoJpa<ProcessoSeletivo> {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "PSE_ID", updatable = false)
	private @Nullable Long identificador;

	@Column(name = "PSE_TITULO")
	@NotNull
	@Size(max = ProcessoSeletivo.TITULO_TAMANHO)
	private String titulo;

	/** Identificador da matéria (MAT_MATERIA.MAT_ID). */
	@Column(name = "MAT_ID")
	@NotNull
	private Long materia;

	/** Semestre escrito como "2027.1". */
	@Column(name = "PSE_SEMESTRE")
	@NotNull
	@Size(max = 6)
	private String semestre;

	@Column(name = "PSE_VAGAS")
	private int vagas;

	@Column(name = "PSE_INICIO")
	@NotNull
	private LocalDate inicio;

	@Column(name = "PSE_FIM")
	@NotNull
	private LocalDate fim;

	@Column(name = "PSE_NOTA_MINIMA", precision = 4, scale = 2)
	private @Nullable BigDecimal notaMinima;

	@Column(name = "PSE_DS")
	@Size(max = ProcessoSeletivo.DESCRICAO_TAMANHO)
	private @Nullable String descricao;

	@Column(name = "PSE_FORM_VERSAO")
	private int versaoFormulario;

	@Column(name = "PSE_RESPONSAVEL")
	@NotNull
	@Size(max = Email.TAMANHO)
	private String responsavel;

	@Column(name = "PSE_CANCELADO")
	private boolean cancelado;

	@Column(name = "PSE_FINALIZADO")
	private boolean finalizado;

	// Valor padrão para os processos gravados antes da coluna existir (F02, RN003).
	@ColumnDefault("false")
	@Column(name = "PSE_INSCRICOES_FINALIZADAS", nullable = false)
	private boolean inscricoesFinalizadas;

	@ElementCollection(fetch = FetchType.EAGER)
	@CollectionTable(name = "PSE_SALA", joinColumns = @JoinColumn(name = "PSE_ID"))
	@OrderColumn(name = "PSE_SAL_ORDEM")
	@Column(name = "SAL_ID")
	private List<Long> salas = new ArrayList<>();

	@ElementCollection(fetch = FetchType.EAGER)
	@CollectionTable(name = "PSE_PERGUNTA", joinColumns = @JoinColumn(name = "PSE_ID"))
	@OrderColumn(name = "PSE_PER_ORDEM")
	private List<PerguntaJpa> perguntas = new ArrayList<>();

	@ElementCollection(fetch = FetchType.EAGER)
	@CollectionTable(name = "PSE_OPCAO", joinColumns = @JoinColumn(name = "PSE_ID"))
	@OrderColumn(name = "PSE_OPC_ORDEM")
	private List<OpcaoJpa> opcoes = new ArrayList<>();

	protected ProcessoSeletivoJpa() {
	}

	public ProcessoSeletivoJpa(@Nullable Long identificador, String titulo, Long materia, String semestre, int vagas,
			LocalDate inicio, LocalDate fim, @Nullable BigDecimal notaMinima, @Nullable String descricao,
			int versaoFormulario, String responsavel, boolean cancelado, boolean finalizado,
			boolean inscricoesFinalizadas, List<Long> salas,
			List<PerguntaJpa> perguntas, List<OpcaoJpa> opcoes) {
		this.identificador = identificador;
		this.titulo = titulo;
		this.materia = materia;
		this.semestre = semestre;
		this.vagas = vagas;
		this.inicio = inicio;
		this.fim = fim;
		this.notaMinima = notaMinima;
		this.descricao = descricao;
		this.versaoFormulario = versaoFormulario;
		this.responsavel = responsavel;
		this.cancelado = cancelado;
		this.finalizado = finalizado;
		this.inscricoesFinalizadas = inscricoesFinalizadas;
		this.salas = new ArrayList<>(salas);
		this.perguntas = new ArrayList<>(perguntas);
		this.opcoes = new ArrayList<>(opcoes);
	}

	public @Nullable Long getIdentificador() {
		return identificador;
	}

	public String getTitulo() {
		return titulo;
	}

	public Long getMateria() {
		return materia;
	}

	public String getSemestre() {
		return semestre;
	}

	public int getVagas() {
		return vagas;
	}

	public LocalDate getInicio() {
		return inicio;
	}

	public LocalDate getFim() {
		return fim;
	}

	public @Nullable BigDecimal getNotaMinima() {
		return notaMinima;
	}

	public @Nullable String getDescricao() {
		return descricao;
	}

	public int getVersaoFormulario() {
		return versaoFormulario;
	}

	public String getResponsavel() {
		return responsavel;
	}

	public boolean isCancelado() {
		return cancelado;
	}

	public boolean isFinalizado() {
		return finalizado;
	}

	public boolean isInscricoesFinalizadas() {
		return inscricoesFinalizadas;
	}

	public List<Long> getSalas() {
		return salas;
	}

	public List<PerguntaJpa> getPerguntas() {
		return perguntas;
	}

	public List<OpcaoJpa> getOpcoes() {
		return opcoes;
	}
}
