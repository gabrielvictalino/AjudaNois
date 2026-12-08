package br.com.ajudanois.ajudanois.infraestrutura.certificacao.certificado;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.jspecify.annotations.Nullable;

import br.com.ajudanois.ajudanois.dominio.Email;
import br.com.ajudanois.ajudanois.dominio.certificacao.assinatura.Assinatura;
import br.com.ajudanois.ajudanois.dominio.certificacao.assinatura.ImagemAssinatura;
import br.com.ajudanois.ajudanois.dominio.certificacao.certificado.Certificado;
import br.com.ajudanois.ajudanois.dominio.certificacao.certificado.SituacaoCertificado;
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
import jakarta.persistence.Lob;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Certificado de monitoria (F08). O monitor, a matéria e as salas são só identificadores, sem chave
 * estrangeira; a cópia da assinatura fica nas colunas CER_ASS_* (RN002).
 */
@Entity
@Table(name = "CER_CERTIFICADO")
public class CertificadoJpa implements IAgregadoJpa<Certificado> {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "CER_ID", updatable = false)
	private @Nullable Long identificador;

	@Column(name = "CER_CODIGO", unique = true)
	@Size(max = 20)
	private @Nullable String codigo;

	@Column(name = "USU_EMAIL", updatable = false)
	@NotNull
	@Size(max = Email.TAMANHO)
	private String monitor;

	@Column(name = "MAT_ID", updatable = false)
	@NotNull
	private Long materia;

	@Column(name = "CER_SEMESTRE", updatable = false)
	@NotNull
	@Size(max = 6)
	private String semestre;

	@Column(name = "CER_SITUACAO")
	@Enumerated(EnumType.STRING)
	@NotNull
	private SituacaoCertificado situacao;

	@Column(name = "CER_HORAS_INSCRICAO", updatable = false)
	private @Nullable Integer horasNaInscricao;

	@Column(name = "CER_HORAS")
	private @Nullable Integer horas;

	@Column(name = "CER_EMITIDO_EM")
	private @Nullable LocalDate emitidoEm;

	@Column(name = "CER_ASS_NOME")
	@Size(max = Assinatura.NOME_TAMANHO)
	private @Nullable String assinaturaNome;

	@Column(name = "CER_ASS_CARGO")
	@Size(max = Assinatura.CARGO_TAMANHO)
	private @Nullable String assinaturaCargo;

	@Column(name = "CER_ASS_IMAGEM_TIPO")
	@Size(max = 20)
	private @Nullable String assinaturaImagemTipo;

	@Lob
	@Column(name = "CER_ASS_IMAGEM", length = ImagemAssinatura.TAMANHO_MAXIMO)
	private byte @Nullable [] assinaturaImagem;

	@Column(name = "CER_APROVADO_POR")
	@Size(max = Email.TAMANHO)
	private @Nullable String aprovadoPor;

	@Column(name = "CER_OBSERVACAO")
	@Size(max = Certificado.TEXTO_TAMANHO)
	private @Nullable String observacao;

	@Column(name = "CER_JUSTIFICATIVA")
	@Size(max = Certificado.TEXTO_TAMANHO)
	private @Nullable String justificativaRecusa;

	@Column(name = "CER_VERSAO")
	private int versao;

	@ElementCollection(fetch = FetchType.EAGER)
	@CollectionTable(name = "CER_SALA", joinColumns = @JoinColumn(name = "CER_ID"))
	@OrderColumn(name = "CER_SAL_ORDEM")
	@Column(name = "SAL_ID")
	private List<Long> salas = new ArrayList<>();

	@ElementCollection(fetch = FetchType.EAGER)
	@CollectionTable(name = "CER_EVENTO", joinColumns = @JoinColumn(name = "CER_ID"))
	@OrderColumn(name = "CER_EVE_ORDEM")
	private List<EventoCertificadoJpa> historico = new ArrayList<>();

	protected CertificadoJpa() {
	}

	public CertificadoJpa(@Nullable Long identificador, @Nullable String codigo, String monitor, Long materia,
			String semestre, @Nullable Integer horasNaInscricao, SituacaoCertificado situacao,
			@Nullable Integer horas, @Nullable LocalDate emitidoEm,
			@Nullable String assinaturaNome, @Nullable String assinaturaCargo, @Nullable String assinaturaImagemTipo,
			byte @Nullable [] assinaturaImagem, @Nullable String aprovadoPor, @Nullable String observacao,
			@Nullable String justificativaRecusa, int versao, List<Long> salas, List<EventoCertificadoJpa> historico) {
		this.identificador = identificador;
		this.codigo = codigo;
		this.monitor = monitor;
		this.materia = materia;
		this.semestre = semestre;
		this.horasNaInscricao = horasNaInscricao;
		this.situacao = situacao;
		this.horas = horas;
		this.emitidoEm = emitidoEm;
		this.assinaturaNome = assinaturaNome;
		this.assinaturaCargo = assinaturaCargo;
		this.assinaturaImagemTipo = assinaturaImagemTipo;
		this.assinaturaImagem = assinaturaImagem;
		this.aprovadoPor = aprovadoPor;
		this.observacao = observacao;
		this.justificativaRecusa = justificativaRecusa;
		this.versao = versao;
		this.salas = new ArrayList<>(salas);
		this.historico = new ArrayList<>(historico);
	}

	public @Nullable Long getIdentificador() {
		return identificador;
	}

	public @Nullable String getCodigo() {
		return codigo;
	}

	public String getMonitor() {
		return monitor;
	}

	public Long getMateria() {
		return materia;
	}

	public String getSemestre() {
		return semestre;
	}

	public @Nullable Integer getHorasNaInscricao() {
		return horasNaInscricao;
	}

	public SituacaoCertificado getSituacao() {
		return situacao;
	}

	public @Nullable Integer getHoras() {
		return horas;
	}

	public @Nullable LocalDate getEmitidoEm() {
		return emitidoEm;
	}

	public @Nullable String getAssinaturaNome() {
		return assinaturaNome;
	}

	public @Nullable String getAssinaturaCargo() {
		return assinaturaCargo;
	}

	public @Nullable String getAssinaturaImagemTipo() {
		return assinaturaImagemTipo;
	}

	public byte @Nullable [] getAssinaturaImagem() {
		return assinaturaImagem;
	}

	public @Nullable String getAprovadoPor() {
		return aprovadoPor;
	}

	public @Nullable String getObservacao() {
		return observacao;
	}

	public @Nullable String getJustificativaRecusa() {
		return justificativaRecusa;
	}

	public int getVersao() {
		return versao;
	}

	public List<Long> getSalas() {
		return salas;
	}

	public List<EventoCertificadoJpa> getHistorico() {
		return historico;
	}
}
