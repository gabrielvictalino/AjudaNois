package br.com.ajudanois.ajudanois.infraestrutura.comunicacao.mensagem;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.jspecify.annotations.Nullable;

import br.com.ajudanois.ajudanois.dominio.Email;
import br.com.ajudanois.ajudanois.dominio.comunicacao.mensagem.AnexoMensagem;
import br.com.ajudanois.ajudanois.dominio.comunicacao.mensagem.Mensagem;
import br.com.ajudanois.ajudanois.dominio.comunicacao.mensagem.SituacaoMensagem;
import br.com.ajudanois.ajudanois.infraestrutura.comunicacao.conversa.ConversaJpa;
import dev.sauloaraujo.d5.framework.infraestrutura.IAgregadoJpa;
import jakarta.persistence.Basic;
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

@Entity
@Table(name = "MSG_MENSAGEM")
public class MensagemJpa implements IAgregadoJpa<Mensagem> {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "MSG_ID", updatable = false)
	private @Nullable Long identificador;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "CVS_ID", updatable = false)
	@NotNull
	private ConversaJpa conversa;

	@Column(name = "USU_EMAIL", updatable = false)
	@NotNull
	@Size(max = Email.TAMANHO)
	private String autor;

	@Column(name = "MSG_TEXTO")
	@Size(max = Mensagem.TEXTO_TAMANHO)
	private @Nullable String texto;

	@Column(name = "MSG_ANEXO_NOME")
	@Size(max = AnexoMensagem.NOME_TAMANHO)
	private @Nullable String anexoNome;

	@Column(name = "MSG_ANEXO_TIPO")
	@Size(max = AnexoMensagem.TIPO_TAMANHO)
	private @Nullable String anexoTipo;

	@Column(name = "MSG_ANEXO_TAMANHO")
	private @Nullable Integer anexoTamanho;

	@Lob
	@Basic(fetch = FetchType.LAZY)
	@Column(name = "MSG_ANEXO_CONTEUDO", length = (int) AnexoMensagem.TAMANHO_MAXIMO)
	private byte @Nullable [] anexoConteudo;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "MSG_RESPOSTA_ID", updatable = false)
	private @Nullable MensagemJpa respostaA;

	@Column(name = "MSG_ENVIADA_EM", updatable = false)
	@NotNull
	private LocalDateTime enviadaEm;

	@Column(name = "MSG_EDITADA_EM")
	private @Nullable LocalDateTime editadaEm;

	@Enumerated(EnumType.STRING)
	@Column(name = "MSG_SITUACAO", length = 10)
	@NotNull
	private SituacaoMensagem situacao;

	@ElementCollection(fetch = FetchType.EAGER)
	@CollectionTable(name = "MSG_LEITURA", joinColumns = @JoinColumn(name = "MSG_ID"))
	@OrderColumn(name = "MSG_ORDEM")
	private List<LeituraMensagemJpa> leituras = new ArrayList<>();

	protected MensagemJpa() {
	}

	public MensagemJpa(@Nullable Long identificador, ConversaJpa conversa, String autor, @Nullable String texto,
			@Nullable String anexoNome, @Nullable String anexoTipo, @Nullable Integer anexoTamanho,
			byte @Nullable [] anexoConteudo, @Nullable MensagemJpa respostaA, LocalDateTime enviadaEm,
			@Nullable LocalDateTime editadaEm, SituacaoMensagem situacao, List<LeituraMensagemJpa> leituras) {
		this.identificador = identificador;
		this.conversa = conversa;
		this.autor = autor;
		this.texto = texto;
		this.anexoNome = anexoNome;
		this.anexoTipo = anexoTipo;
		this.anexoTamanho = anexoTamanho;
		this.anexoConteudo = anexoConteudo;
		this.respostaA = respostaA;
		this.enviadaEm = enviadaEm;
		this.editadaEm = editadaEm;
		this.situacao = situacao;
		this.leituras = new ArrayList<>(leituras);
	}

	public @Nullable Long getIdentificador() {
		return identificador;
	}

	public ConversaJpa getConversa() {
		return conversa;
	}

	public String getAutor() {
		return autor;
	}

	public @Nullable String getTexto() {
		return texto;
	}

	public @Nullable String getAnexoNome() {
		return anexoNome;
	}

	public @Nullable String getAnexoTipo() {
		return anexoTipo;
	}

	public @Nullable Integer getAnexoTamanho() {
		return anexoTamanho;
	}

	public byte @Nullable [] getAnexoConteudo() {
		return anexoConteudo;
	}

	public @Nullable MensagemJpa getRespostaA() {
		return respostaA;
	}

	public LocalDateTime getEnviadaEm() {
		return enviadaEm;
	}

	public @Nullable LocalDateTime getEditadaEm() {
		return editadaEm;
	}

	public SituacaoMensagem getSituacao() {
		return situacao;
	}

	public List<LeituraMensagemJpa> getLeituras() {
		return leituras;
	}
}
