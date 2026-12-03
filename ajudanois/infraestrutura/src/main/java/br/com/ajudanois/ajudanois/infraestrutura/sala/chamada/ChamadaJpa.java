package br.com.ajudanois.ajudanois.infraestrutura.sala.chamada;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.jspecify.annotations.Nullable;

import br.com.ajudanois.ajudanois.dominio.sala.chamada.Chamada;
import br.com.ajudanois.ajudanois.dominio.sala.chamada.CodigoPresenca;
import br.com.ajudanois.ajudanois.dominio.sala.chamada.FormaRegistro;
import dev.sauloaraujo.d5.framework.infraestrutura.IAgregadoJpa;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Chamada (F11). A sala é guardada pelo identificador (SAL_SALA.SAL_ID), sem chave estrangeira, como a
 * matéria da sala: a sala apagada de vez (F04, RN012) não é barrada pelas chamadas.
 */
@Entity
@Table(name = "CHA_CHAMADA", indexes = @Index(columnList = "SAL_ID, CHA_DIA"))
public class ChamadaJpa implements IAgregadoJpa<Chamada> {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "CHA_ID", updatable = false)
	private @Nullable Long identificador;

	@Column(name = "SAL_ID", updatable = false)
	@NotNull
	private Long sala;

	@Column(name = "CHA_TITULO")
	@NotNull
	@Size(max = Chamada.TITULO_TAMANHO)
	private String titulo;

	@Column(name = "CHA_DIA", updatable = false)
	@NotNull
	private LocalDate dia;

	@Enumerated(EnumType.STRING)
	@Column(name = "CHA_FORMA", updatable = false)
	@NotNull
	private FormaRegistro forma;

	@Column(name = "CHA_LIMITE_HORAS", updatable = false)
	private @Nullable Integer limiteHoras;

	@Column(name = "CHA_CODIGO", unique = true, updatable = false)
	@Size(max = CodigoPresenca.TAMANHO)
	private @Nullable String codigo;

	@Column(name = "CHA_ABERTA_POR", updatable = false)
	@NotNull
	private String abertaPor;

	@Column(name = "CHA_ABERTA_EM", updatable = false)
	@NotNull
	private LocalDateTime abertaEm;

	@Column(name = "CHA_ENCERRADA_EM")
	private @Nullable LocalDateTime encerradaEm;

	@Column(name = "CHA_CANCELADA")
	private boolean cancelada;

	/** RN003: a aula (postagem da F06) ligada à chamada; vazio na chamada avulsa. */
	@Column(name = "PST_ID", updatable = false)
	private @Nullable Long aula;

	@ElementCollection(fetch = FetchType.EAGER)
	@CollectionTable(name = "CHA_ALUNO", joinColumns = @JoinColumn(name = "CHA_ID"))
	@Column(name = "USU_EMAIL")
	private Set<String> alunos = new HashSet<>();

	@ElementCollection(fetch = FetchType.EAGER)
	@CollectionTable(name = "CHA_PRESENCA", joinColumns = @JoinColumn(name = "CHA_ID"))
	@OrderColumn(name = "PRE_ORDEM")
	private List<PresencaJpa> presencas = new ArrayList<>();

	protected ChamadaJpa() {
	}

	public ChamadaJpa(@Nullable Long identificador, Long sala, String titulo, LocalDate dia, FormaRegistro forma,
			@Nullable Integer limiteHoras, @Nullable String codigo, String abertaPor, LocalDateTime abertaEm,
			@Nullable LocalDateTime encerradaEm, boolean cancelada, Set<String> alunos, List<PresencaJpa> presencas,
			@Nullable Long aula) {
		this.identificador = identificador;
		this.sala = sala;
		this.titulo = titulo;
		this.dia = dia;
		this.forma = forma;
		this.limiteHoras = limiteHoras;
		this.codigo = codigo;
		this.abertaPor = abertaPor;
		this.abertaEm = abertaEm;
		this.encerradaEm = encerradaEm;
		this.cancelada = cancelada;
		this.alunos = new HashSet<>(alunos);
		this.presencas = new ArrayList<>(presencas);
		this.aula = aula;
	}

	public @Nullable Long getIdentificador() {
		return identificador;
	}

	public Long getSala() {
		return sala;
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

	public @Nullable Integer getLimiteHoras() {
		return limiteHoras;
	}

	public @Nullable String getCodigo() {
		return codigo;
	}

	public String getAbertaPor() {
		return abertaPor;
	}

	public LocalDateTime getAbertaEm() {
		return abertaEm;
	}

	public @Nullable LocalDateTime getEncerradaEm() {
		return encerradaEm;
	}

	public boolean isCancelada() {
		return cancelada;
	}

	public Set<String> getAlunos() {
		return alunos;
	}

	public @Nullable Long getAula() {
		return aula;
	}

	public List<PresencaJpa> getPresencas() {
		return presencas;
	}
}
