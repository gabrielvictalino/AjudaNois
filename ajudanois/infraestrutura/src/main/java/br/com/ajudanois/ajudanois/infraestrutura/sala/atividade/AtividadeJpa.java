package br.com.ajudanois.ajudanois.infraestrutura.sala.atividade;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.jspecify.annotations.Nullable;

import br.com.ajudanois.ajudanois.dominio.sala.atividade.Atividade;
import br.com.ajudanois.ajudanois.dominio.sala.atividade.TipoPenalidade;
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
 * Atividade (F05). A sala é guardada pelo identificador (SAL_SALA.SAL_ID), sem chave estrangeira, como
 * na chamada. As opções das questões de marcar ficam numa coleção à parte, com a posição da questão.
 */
@Entity
@Table(name = "ATV_ATIVIDADE", indexes = @Index(columnList = "SAL_ID"))
public class AtividadeJpa implements IAgregadoJpa<Atividade> {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "ATV_ID", updatable = false)
	private @Nullable Long identificador;

	@Column(name = "SAL_ID", updatable = false)
	@NotNull
	private Long sala;

	@Column(name = "ATV_AUTOR", updatable = false)
	@NotNull
	private String autor;

	@Column(name = "ATV_TITULO")
	@NotNull
	@Size(max = Atividade.TITULO_TAMANHO)
	private String titulo;

	@Column(name = "ATV_INSTRUCOES", length = Atividade.INSTRUCOES_TAMANHO)
	@Size(max = Atividade.INSTRUCOES_TAMANHO)
	private @Nullable String instrucoes;

	@Column(name = "ATV_PRAZO")
	@NotNull
	private LocalDateTime prazo;

	@Column(name = "ATV_ACEITA_ATRASO")
	private boolean aceitaAtraso;

	@Enumerated(EnumType.STRING)
	@Column(name = "ATV_PENALIDADE")
	@NotNull
	private TipoPenalidade penalidade;

	@Column(name = "ATV_PERCENTUAL_DIA")
	private @Nullable Integer percentualPorDia;

	@Column(name = "ATV_NOTA_MAXIMA", precision = 4, scale = 2)
	private @Nullable BigDecimal notaMaxima;

	@Column(name = "ATV_PRAZO_FINAL")
	private @Nullable LocalDateTime prazoFinal;

	@Column(name = "ATV_PUBLICADA_EM", updatable = false)
	@NotNull
	private LocalDateTime publicadaEm;

	@Column(name = "ATV_EDITADA_EM")
	private @Nullable LocalDateTime editadaEm;

	@ElementCollection(fetch = FetchType.EAGER)
	@CollectionTable(name = "ATV_QUESTAO", joinColumns = @JoinColumn(name = "ATV_ID"))
	@OrderColumn(name = "QUE_ORDEM")
	private List<QuestaoJpa> questoes = new ArrayList<>();

	@ElementCollection(fetch = FetchType.EAGER)
	@CollectionTable(name = "ATV_OPCAO", joinColumns = @JoinColumn(name = "ATV_ID"))
	@OrderColumn(name = "OPC_ORDEM")
	private List<OpcaoJpa> opcoes = new ArrayList<>();

	protected AtividadeJpa() {
	}

	public AtividadeJpa(@Nullable Long identificador, Long sala, String autor, String titulo,
			@Nullable String instrucoes, LocalDateTime prazo, boolean aceitaAtraso, TipoPenalidade penalidade,
			@Nullable Integer percentualPorDia, @Nullable BigDecimal notaMaxima, @Nullable LocalDateTime prazoFinal,
			LocalDateTime publicadaEm, @Nullable LocalDateTime editadaEm, List<QuestaoJpa> questoes,
			List<OpcaoJpa> opcoes) {
		this.identificador = identificador;
		this.sala = sala;
		this.autor = autor;
		this.titulo = titulo;
		this.instrucoes = instrucoes;
		this.prazo = prazo;
		this.aceitaAtraso = aceitaAtraso;
		this.penalidade = penalidade;
		this.percentualPorDia = percentualPorDia;
		this.notaMaxima = notaMaxima;
		this.prazoFinal = prazoFinal;
		this.publicadaEm = publicadaEm;
		this.editadaEm = editadaEm;
		this.questoes = new ArrayList<>(questoes);
		this.opcoes = new ArrayList<>(opcoes);
	}

	public @Nullable Long getIdentificador() {
		return identificador;
	}

	public Long getSala() {
		return sala;
	}

	public String getAutor() {
		return autor;
	}

	public String getTitulo() {
		return titulo;
	}

	public @Nullable String getInstrucoes() {
		return instrucoes;
	}

	public LocalDateTime getPrazo() {
		return prazo;
	}

	public boolean isAceitaAtraso() {
		return aceitaAtraso;
	}

	public TipoPenalidade getPenalidade() {
		return penalidade;
	}

	public @Nullable Integer getPercentualPorDia() {
		return percentualPorDia;
	}

	public @Nullable BigDecimal getNotaMaxima() {
		return notaMaxima;
	}

	public @Nullable LocalDateTime getPrazoFinal() {
		return prazoFinal;
	}

	public LocalDateTime getPublicadaEm() {
		return publicadaEm;
	}

	public @Nullable LocalDateTime getEditadaEm() {
		return editadaEm;
	}

	public List<QuestaoJpa> getQuestoes() {
		return questoes;
	}

	public List<OpcaoJpa> getOpcoes() {
		return opcoes;
	}
}
