package br.com.ajudanois.ajudanois.infraestrutura.sala.avaliacaopostada;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.jspecify.annotations.Nullable;

import br.com.ajudanois.ajudanois.dominio.Email;
import br.com.ajudanois.ajudanois.dominio.sala.avaliacaopostada.AvaliacaoPostada;
import br.com.ajudanois.ajudanois.infraestrutura.administrativo.sala.SalaJpa;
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
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "AVP_AVALIACAO_POSTADA")
public class AvaliacaoPostadaJpa implements IAgregadoJpa<AvaliacaoPostada> {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "AVP_ID", updatable = false)
	private @Nullable Long identificador;

	/** Uma avaliação postada por sala (RN004). */
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "SAL_ID", unique = true, updatable = false)
	@NotNull
	private SalaJpa sala;

	@Column(name = "AVP_PROFESSOR", updatable = false)
	@NotNull
	@Size(max = Email.TAMANHO)
	private String professor;

	@Column(name = "AVP_TITULO")
	@NotNull
	@Size(max = AvaliacaoPostada.TITULO_TAMANHO)
	private String titulo;

	@Column(name = "AVP_PRAZO")
	@NotNull
	private LocalDate prazo;

	@Column(name = "AVP_INSTRUCOES")
	@Size(max = AvaliacaoPostada.INSTRUCOES_TAMANHO)
	private @Nullable String instrucoes;

	@Column(name = "AVP_POSTADA_EM", updatable = false)
	@NotNull
	private LocalDateTime postadaEm;

	/** F13 (RN012): quando a sala foi arquivada com a avaliação aberta. */
	@Column(name = "AVP_ENCERRADA_EM")
	private @Nullable LocalDateTime encerradaEm;

	/** Uma resposta por aluno e monitor (RN006). */
	@ElementCollection(fetch = FetchType.EAGER)
	@CollectionTable(name = "AVR_RESPOSTA_AVALIACAO", joinColumns = @JoinColumn(name = "AVP_ID"),
			uniqueConstraints = @UniqueConstraint(columnNames = { "AVP_ID", "AVR_AUTOR", "AVR_MONITOR" }))
	@OrderColumn(name = "AVR_ORDEM")
	private List<RespostaAvaliacaoJpa> respostas = new ArrayList<>();

	protected AvaliacaoPostadaJpa() {
	}

	public AvaliacaoPostadaJpa(@Nullable Long identificador, SalaJpa sala, String professor, String titulo,
			LocalDate prazo, @Nullable String instrucoes, LocalDateTime postadaEm,
			List<RespostaAvaliacaoJpa> respostas, @Nullable LocalDateTime encerradaEm) {
		this.identificador = identificador;
		this.sala = sala;
		this.professor = professor;
		this.titulo = titulo;
		this.prazo = prazo;
		this.instrucoes = instrucoes;
		this.postadaEm = postadaEm;
		this.respostas = new ArrayList<>(respostas);
		this.encerradaEm = encerradaEm;
	}

	public @Nullable Long getIdentificador() {
		return identificador;
	}

	public SalaJpa getSala() {
		return sala;
	}

	public String getProfessor() {
		return professor;
	}

	public String getTitulo() {
		return titulo;
	}

	public LocalDate getPrazo() {
		return prazo;
	}

	public @Nullable String getInstrucoes() {
		return instrucoes;
	}

	public LocalDateTime getPostadaEm() {
		return postadaEm;
	}

	public List<RespostaAvaliacaoJpa> getRespostas() {
		return respostas;
	}

	public @Nullable LocalDateTime getEncerradaEm() {
		return encerradaEm;
	}
}
