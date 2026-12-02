package br.com.ajudanois.ajudanois.infraestrutura.sala.tipopostagem;

import org.jspecify.annotations.Nullable;

import br.com.ajudanois.ajudanois.dominio.sala.tipopostagem.Cor;
import br.com.ajudanois.ajudanois.dominio.sala.tipopostagem.TipoPostagem;
import br.com.ajudanois.ajudanois.dominio.sala.tipopostagem.TipoPostagemSistema;

import dev.sauloaraujo.d5.framework.infraestrutura.IAgregadoJpa;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Tipo de postagem. Um tipo excluído continua na tabela com {@code excluido} ligado (RN006): o nome
 * dele fica reservado e as postagens antigas continuam com o último nome e a última cor.
 */
@Entity
@Table(name = "TPO_TIPO_POSTAGEM")
public class TipoPostagemJpa implements IAgregadoJpa<TipoPostagem> {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "TPO_ID", updatable = false)
	private @Nullable Long identificador;

	@Column(name = "TPO_NM")
	@NotNull
	@Size(max = TipoPostagem.NOME_TAMANHO)
	private String nome;

	/** Nome sem maiúsculas, acentos e espaços nas pontas, para a unicidade (RN002). */
	@Column(name = "TPO_NM_NORMALIZADO", unique = true)
	@NotNull
	@Size(max = TipoPostagem.NOME_TAMANHO)
	private String nomeNormalizado;

	@Column(name = "TPO_COR")
	@NotNull
	@Size(max = Cor.TAMANHO)
	private String cor;

	@Column(name = "TPO_DS")
	@Size(max = TipoPostagem.DESCRICAO_TAMANHO)
	private @Nullable String descricao;

	@Column(name = "TPO_ATIVO")
	@NotNull
	private boolean ativo;

	@Column(name = "TPO_SISTEMA", unique = true, updatable = false)
	@Enumerated(EnumType.STRING)
	private @Nullable TipoPostagemSistema sistema;

	@Column(name = "TPO_EXCLUIDO")
	@NotNull
	private boolean excluido;

	protected TipoPostagemJpa() {
	}

	public TipoPostagemJpa(@Nullable Long identificador, String nome, String nomeNormalizado, String cor,
			@Nullable String descricao, boolean ativo, @Nullable TipoPostagemSistema sistema) {
		this.identificador = identificador;
		this.nome = nome;
		this.nomeNormalizado = nomeNormalizado;
		this.cor = cor;
		this.descricao = descricao;
		this.ativo = ativo;
		this.sistema = sistema;
		this.excluido = false;
	}

	public void excluir() {
		excluido = true;
	}

	public @Nullable Long getIdentificador() {
		return identificador;
	}

	public String getNome() {
		return nome;
	}

	public String getNomeNormalizado() {
		return nomeNormalizado;
	}

	public String getCor() {
		return cor;
	}

	public @Nullable String getDescricao() {
		return descricao;
	}

	public boolean isAtivo() {
		return ativo;
	}

	public @Nullable TipoPostagemSistema getSistema() {
		return sistema;
	}

	public boolean isExcluido() {
		return excluido;
	}
}
