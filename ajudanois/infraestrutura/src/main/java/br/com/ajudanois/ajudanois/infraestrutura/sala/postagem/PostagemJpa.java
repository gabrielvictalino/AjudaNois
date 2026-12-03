package br.com.ajudanois.ajudanois.infraestrutura.sala.postagem;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;
import org.jspecify.annotations.Nullable;

import br.com.ajudanois.ajudanois.dominio.Email;
import br.com.ajudanois.ajudanois.dominio.sala.postagem.Anexo;
import br.com.ajudanois.ajudanois.dominio.sala.postagem.Link;
import br.com.ajudanois.ajudanois.dominio.sala.postagem.Postagem;
import br.com.ajudanois.ajudanois.dominio.sala.tipopostagem.TipoPostagemSistema;
import br.com.ajudanois.ajudanois.infraestrutura.administrativo.sala.SalaJpa;
import br.com.ajudanois.ajudanois.infraestrutura.sala.tipopostagem.TipoPostagemJpa;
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
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Postagem do mural. Quando a sala é apagada de vez (F04, RN012), as postagens dela vão junto, pela
 * chave estrangeira com exclusão em cascata.
 */
@Entity
@Table(name = "PST_POSTAGEM")
public class PostagemJpa implements IAgregadoJpa<Postagem> {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "PST_ID", updatable = false)
	private @Nullable Long identificador;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "SAL_ID", updatable = false)
	@OnDelete(action = OnDeleteAction.CASCADE)
	@NotNull
	private SalaJpa sala;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "TPO_ID", updatable = false)
	@NotNull
	private TipoPostagemJpa tipo;

	@Column(name = "PST_MODELO", updatable = false)
	@Enumerated(EnumType.STRING)
	@NotNull
	private TipoPostagemSistema modelo;

	@Column(name = "PST_AUTOR", updatable = false)
	@NotNull
	@Size(max = Email.TAMANHO)
	private String autor;

	@Column(name = "PST_TITULO")
	@NotNull
	@Size(max = Postagem.TITULO_TAMANHO)
	private String titulo;

	@Column(name = "PST_PUBLICADA_EM", updatable = false)
	@NotNull
	private LocalDateTime publicadaEm;

	@Column(name = "PST_EDITADA_EM")
	private @Nullable LocalDateTime editadaEm;

	@Column(name = "PST_TEXTO")
	@Size(max = Postagem.TEXTO_TAMANHO)
	private @Nullable String texto;

	@Column(name = "PST_LINK")
	@Size(max = Link.TAMANHO)
	private @Nullable String link;

	@Column(name = "PST_ANEXO_NM")
	@Size(max = Anexo.NOME_TAMANHO)
	private @Nullable String anexoNome;

	@Column(name = "PST_ANEXO_TIPO")
	@Size(max = Anexo.TIPO_CONTEUDO_TAMANHO)
	private @Nullable String anexoTipo;

	@Lob
	@Column(name = "PST_ANEXO_CONTEUDO")
	@Size(max = Anexo.TAMANHO_MAXIMO)
	private byte @Nullable [] anexoConteudo;

	@Column(name = "PST_ANEXO_TAMANHO")
	private @Nullable Long anexoTamanho;

	@Column(name = "PST_AULA_DATA")
	private @Nullable LocalDate aulaData;

	@Column(name = "PST_AULA_HORARIO")
	private @Nullable LocalTime aulaHorario;

	@Column(name = "PST_AULA_LINK")
	@Size(max = Link.TAMANHO)
	private @Nullable String aulaLink;

	@Column(name = "PST_UNIDADE")
	@Size(max = Postagem.UNIDADE_TAMANHO)
	private @Nullable String unidade;

	@Column(name = "PST_COMUNICADO")
	private boolean comunicado;

	@Column(name = "PST_URGENTE")
	private boolean urgente;

	@Column(name = "PST_FIXADO")
	private boolean fixado;

	@ElementCollection(fetch = FetchType.EAGER)
	@CollectionTable(name = "PST_DESTINATARIO", joinColumns = @JoinColumn(name = "PST_ID"))
	@OnDelete(action = OnDeleteAction.CASCADE)
	@Column(name = "USU_EMAIL")
	private Set<String> destinatarios = new HashSet<>();

	@ElementCollection(fetch = FetchType.EAGER)
	@CollectionTable(name = "PST_LEITURA", joinColumns = @JoinColumn(name = "PST_ID"))
	@OnDelete(action = OnDeleteAction.CASCADE)
	@OrderColumn(name = "PST_ORDEM")
	private List<LeituraComunicadoJpa> leituras = new ArrayList<>();

	protected PostagemJpa() {
	}

	public PostagemJpa(@Nullable Long identificador, SalaJpa sala, TipoPostagemJpa tipo, TipoPostagemSistema modelo,
			String autor, String titulo, LocalDateTime publicadaEm, @Nullable LocalDateTime editadaEm,
			@Nullable String texto, @Nullable String link, @Nullable String anexoNome, @Nullable String anexoTipo,
			byte @Nullable [] anexoConteudo, @Nullable LocalDate aulaData, @Nullable LocalTime aulaHorario,
			@Nullable String aulaLink, @Nullable String unidade, boolean comunicado, boolean urgente,
			boolean fixado, Set<String> destinatarios, List<LeituraComunicadoJpa> leituras) {
		this.identificador = identificador;
		this.sala = sala;
		this.tipo = tipo;
		this.modelo = modelo;
		this.autor = autor;
		this.titulo = titulo;
		this.publicadaEm = publicadaEm;
		this.editadaEm = editadaEm;
		this.texto = texto;
		this.link = link;
		this.anexoNome = anexoNome;
		this.anexoTipo = anexoTipo;
		this.anexoConteudo = anexoConteudo;
		this.anexoTamanho = anexoConteudo == null ? null : (long) anexoConteudo.length;
		this.aulaData = aulaData;
		this.aulaHorario = aulaHorario;
		this.aulaLink = aulaLink;
		this.unidade = unidade;
		this.comunicado = comunicado;
		this.urgente = urgente;
		this.fixado = fixado;
		this.destinatarios = new HashSet<>(destinatarios);
		this.leituras = new ArrayList<>(leituras);
	}

	public @Nullable Long getIdentificador() {
		return identificador;
	}

	public SalaJpa getSala() {
		return sala;
	}

	public TipoPostagemJpa getTipo() {
		return tipo;
	}

	public TipoPostagemSistema getModelo() {
		return modelo;
	}

	public String getAutor() {
		return autor;
	}

	public String getTitulo() {
		return titulo;
	}

	public LocalDateTime getPublicadaEm() {
		return publicadaEm;
	}

	public @Nullable LocalDateTime getEditadaEm() {
		return editadaEm;
	}

	public @Nullable String getTexto() {
		return texto;
	}

	public @Nullable String getLink() {
		return link;
	}

	public @Nullable String getAnexoNome() {
		return anexoNome;
	}

	public @Nullable String getAnexoTipo() {
		return anexoTipo;
	}

	public byte @Nullable [] getAnexoConteudo() {
		return anexoConteudo;
	}

	public @Nullable Long getAnexoTamanho() {
		return anexoTamanho;
	}

	public @Nullable LocalDate getAulaData() {
		return aulaData;
	}

	public @Nullable LocalTime getAulaHorario() {
		return aulaHorario;
	}

	public @Nullable String getAulaLink() {
		return aulaLink;
	}

	public @Nullable String getUnidade() {
		return unidade;
	}

	public boolean isComunicado() {
		return comunicado;
	}

	public boolean isUrgente() {
		return urgente;
	}

	public boolean isFixado() {
		return fixado;
	}

	public Set<String> getDestinatarios() {
		return destinatarios;
	}

	public List<LeituraComunicadoJpa> getLeituras() {
		return leituras;
	}
}
