package br.com.ajudanois.ajudanois.infraestrutura.selecao.inscricao;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.jspecify.annotations.Nullable;

import br.com.ajudanois.ajudanois.dominio.Email;
import br.com.ajudanois.ajudanois.dominio.selecao.inscricao.Inscricao;
import br.com.ajudanois.ajudanois.dominio.selecao.inscricao.SituacaoInscricao;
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
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Inscrição do aluno; cada aluno se inscreve uma única vez em cada processo (F03, RN008). */
@Entity
@Table(name = "INS_INSCRICAO", uniqueConstraints = @UniqueConstraint(columnNames = { "PSE_ID", "INS_ALUNO" }))
public class InscricaoJpa implements IAgregadoJpa<Inscricao> {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "INS_ID", updatable = false)
	private @Nullable Long identificador;

	/** Identificador do processo (PSE_PROCESSO.PSE_ID). */
	@Column(name = "PSE_ID", updatable = false)
	@NotNull
	private Long processo;

	@Column(name = "INS_ALUNO", updatable = false)
	@NotNull
	@Size(max = Email.TAMANHO)
	private String aluno;

	@Column(name = "INS_FORM_VERSAO")
	private int versaoFormulario;

	@Column(name = "INS_DT")
	@NotNull
	private LocalDateTime inscritaEm;

	@Enumerated(EnumType.STRING)
	@Column(name = "INS_SITUACAO")
	@NotNull
	private SituacaoInscricao situacao;

	@Column(name = "INS_HORAS")
	private @Nullable Integer horasMonitoria;

	@ElementCollection(fetch = FetchType.EAGER)
	@CollectionTable(name = "INS_RESPOSTA", joinColumns = @JoinColumn(name = "INS_ID"))
	@OrderColumn(name = "INS_RES_ORDEM")
	private List<RespostaJpa> respostas = new ArrayList<>();

	@ElementCollection(fetch = FetchType.EAGER)
	@CollectionTable(name = "INS_SALA", joinColumns = @JoinColumn(name = "INS_ID"))
	@OrderColumn(name = "INS_SAL_ORDEM")
	@Column(name = "SAL_ID")
	private List<Long> salasAlocadas = new ArrayList<>();

	protected InscricaoJpa() {
	}

	public InscricaoJpa(@Nullable Long identificador, Long processo, String aluno, int versaoFormulario,
			LocalDateTime inscritaEm, SituacaoInscricao situacao, List<RespostaJpa> respostas, List<Long> salasAlocadas,
			@Nullable Integer horasMonitoria) {
		this.identificador = identificador;
		this.processo = processo;
		this.aluno = aluno;
		this.versaoFormulario = versaoFormulario;
		this.inscritaEm = inscritaEm;
		this.situacao = situacao;
		this.respostas = new ArrayList<>(respostas);
		this.salasAlocadas = new ArrayList<>(salasAlocadas);
		this.horasMonitoria = horasMonitoria;
	}

	public @Nullable Long getIdentificador() {
		return identificador;
	}

	public Long getProcesso() {
		return processo;
	}

	public String getAluno() {
		return aluno;
	}

	public int getVersaoFormulario() {
		return versaoFormulario;
	}

	public LocalDateTime getInscritaEm() {
		return inscritaEm;
	}

	public SituacaoInscricao getSituacao() {
		return situacao;
	}

	public List<RespostaJpa> getRespostas() {
		return respostas;
	}

	public List<Long> getSalasAlocadas() {
		return salasAlocadas;
	}

	public @Nullable Integer getHorasMonitoria() {
		return horasMonitoria;
	}
}
