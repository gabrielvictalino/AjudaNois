package br.com.ajudanois.ajudanois.infraestrutura.sala.entrega;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.jspecify.annotations.Nullable;

import br.com.ajudanois.ajudanois.dominio.sala.entrega.Entrega;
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
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Entrega única do aluno na atividade (F05, RN004), com uma resposta por questão. */
@Entity
@Table(name = "ENT_ENTREGA", uniqueConstraints = @UniqueConstraint(columnNames = { "ATV_ID", "USU_EMAIL" }))
public class EntregaJpa implements IAgregadoJpa<Entrega> {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "ENT_ID", updatable = false)
	private @Nullable Long identificador;

	@Column(name = "ATV_ID", updatable = false)
	@NotNull
	private Long atividade;

	@Column(name = "USU_EMAIL", updatable = false)
	@NotNull
	private String aluno;

	@Column(name = "ENT_ENTREGUE_EM", updatable = false)
	@NotNull
	private LocalDateTime entregueEm;

	@Column(name = "ENT_COMENTARIO", length = Entrega.COMENTARIO_TAMANHO)
	@Size(max = Entrega.COMENTARIO_TAMANHO)
	private @Nullable String comentario;

	@Column(name = "ENT_CORRIGIDA_EM")
	private @Nullable LocalDateTime corrigidaEm;

	@ElementCollection(fetch = FetchType.EAGER)
	@CollectionTable(name = "ENT_RESPOSTA", joinColumns = @JoinColumn(name = "ENT_ID"))
	@OrderColumn(name = "RES_ORDEM")
	private List<RespostaJpa> respostas = new ArrayList<>();

	@ElementCollection(fetch = FetchType.EAGER)
	@CollectionTable(name = "ENT_MARCADA", joinColumns = @JoinColumn(name = "ENT_ID"))
	@OrderColumn(name = "MAR_ORDEM")
	private List<MarcadaJpa> marcadas = new ArrayList<>();

	protected EntregaJpa() {
	}

	public EntregaJpa(@Nullable Long identificador, Long atividade, String aluno, LocalDateTime entregueEm,
			@Nullable String comentario, @Nullable LocalDateTime corrigidaEm, List<RespostaJpa> respostas,
			List<MarcadaJpa> marcadas) {
		this.identificador = identificador;
		this.atividade = atividade;
		this.aluno = aluno;
		this.entregueEm = entregueEm;
		this.comentario = comentario;
		this.corrigidaEm = corrigidaEm;
		this.respostas = new ArrayList<>(respostas);
		this.marcadas = new ArrayList<>(marcadas);
	}

	public @Nullable Long getIdentificador() {
		return identificador;
	}

	public Long getAtividade() {
		return atividade;
	}

	public String getAluno() {
		return aluno;
	}

	public LocalDateTime getEntregueEm() {
		return entregueEm;
	}

	public @Nullable String getComentario() {
		return comentario;
	}

	public @Nullable LocalDateTime getCorrigidaEm() {
		return corrigidaEm;
	}

	public List<RespostaJpa> getRespostas() {
		return respostas;
	}

	public List<MarcadaJpa> getMarcadas() {
		return marcadas;
	}
}
