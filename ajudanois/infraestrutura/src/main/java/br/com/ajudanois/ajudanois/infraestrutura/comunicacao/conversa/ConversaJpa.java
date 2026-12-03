package br.com.ajudanois.ajudanois.infraestrutura.comunicacao.conversa;

import java.util.HashSet;
import java.util.Set;

import org.jspecify.annotations.Nullable;

import br.com.ajudanois.ajudanois.dominio.Email;
import br.com.ajudanois.ajudanois.dominio.comunicacao.conversa.Conversa;
import br.com.ajudanois.ajudanois.dominio.comunicacao.conversa.PostagemReferencia;
import br.com.ajudanois.ajudanois.dominio.comunicacao.conversa.TipoConversa;
import br.com.ajudanois.ajudanois.infraestrutura.administrativo.sala.SalaJpa;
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
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "CVS_CONVERSA")
public class ConversaJpa implements IAgregadoJpa<Conversa> {
	/** Cabe "individual:" e dois e-mails. */
	static final int CHAVE_TAMANHO = 520;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "CVS_ID", updatable = false)
	private @Nullable Long identificador;

	@Enumerated(EnumType.STRING)
	@Column(name = "CVS_TIPO", length = 20)
	@NotNull
	private TipoConversa tipo;

	/**
	 * Uma por par de pessoas (RN002), por sala (RN004) e por postagem (RN003): garante a unicidade no
	 * banco mesmo com dois cliques ao mesmo tempo.
	 */
	@Column(name = "CVS_CHAVE", unique = true, updatable = false)
	@NotNull
	@Size(max = CHAVE_TAMANHO)
	private String chave;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "SAL_ID")
	private @Nullable SalaJpa sala;

	@Column(name = "CVS_POSTAGEM")
	@Size(max = PostagemReferencia.TAMANHO)
	private @Nullable String postagem;

	@ElementCollection(fetch = FetchType.EAGER)
	@CollectionTable(name = "CVS_PESSOA", joinColumns = @JoinColumn(name = "CVS_ID"))
	@Column(name = "USU_EMAIL")
	@Size(max = Email.TAMANHO)
	private Set<String> pessoas = new HashSet<>();

	protected ConversaJpa() {
	}

	public ConversaJpa(@Nullable Long identificador, TipoConversa tipo, String chave, @Nullable SalaJpa sala,
			@Nullable String postagem, Set<String> pessoas) {
		this.identificador = identificador;
		this.tipo = tipo;
		this.chave = chave;
		this.sala = sala;
		this.postagem = postagem;
		this.pessoas = new HashSet<>(pessoas);
	}

	/** A chave única da conversa, a partir do que a identifica no domínio. */
	static String chave(Conversa conversa) {
		return switch (conversa.getTipo()) {
		case INDIVIDUAL -> chaveIndividual(conversa.getPessoas().stream().map(Email::toString).sorted().toList());
		case CHAT_DA_SALA -> "chat:" + conversa.getSala().orElseThrow();
		case COMENTARIOS -> "comentarios:" + conversa.getPostagem().orElseThrow();
		};
	}

	static String chaveIndividual(java.util.List<String> emailsOrdenados) {
		return "individual:" + String.join("|", emailsOrdenados);
	}

	public @Nullable Long getIdentificador() {
		return identificador;
	}

	public TipoConversa getTipo() {
		return tipo;
	}

	public String getChave() {
		return chave;
	}

	public @Nullable SalaJpa getSala() {
		return sala;
	}

	public @Nullable String getPostagem() {
		return postagem;
	}

	public Set<String> getPessoas() {
		return pessoas;
	}
}
