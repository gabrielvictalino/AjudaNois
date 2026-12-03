package br.com.ajudanois.ajudanois.infraestrutura.certificacao.assinatura;

import org.jspecify.annotations.Nullable;

import br.com.ajudanois.ajudanois.dominio.certificacao.assinatura.Assinatura;
import br.com.ajudanois.ajudanois.dominio.certificacao.assinatura.ImagemAssinatura;
import dev.sauloaraujo.d5.framework.infraestrutura.IAgregadoJpa;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Assinatura dos certificados (F08, RN001), única no sistema. */
@Entity
@Table(name = "ASS_ASSINATURA")
public class AssinaturaJpa implements IAgregadoJpa<Assinatura> {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "ASS_ID", updatable = false)
	private @Nullable Long identificador;

	@Column(name = "ASS_NOME")
	@NotNull
	@Size(max = Assinatura.NOME_TAMANHO)
	private String nome;

	@Column(name = "ASS_CARGO")
	@NotNull
	@Size(max = Assinatura.CARGO_TAMANHO)
	private String cargo;

	@Column(name = "ASS_IMAGEM_TIPO")
	@Size(max = 20)
	private @Nullable String imagemTipo;

	@Lob
	@Column(name = "ASS_IMAGEM", length = ImagemAssinatura.TAMANHO_MAXIMO)
	private byte @Nullable [] imagem;

	protected AssinaturaJpa() {
	}

	public AssinaturaJpa(@Nullable Long identificador, String nome, String cargo, @Nullable String imagemTipo,
			byte @Nullable [] imagem) {
		this.identificador = identificador;
		this.nome = nome;
		this.cargo = cargo;
		this.imagemTipo = imagemTipo;
		this.imagem = imagem;
	}

	public @Nullable Long getIdentificador() {
		return identificador;
	}

	public String getNome() {
		return nome;
	}

	public String getCargo() {
		return cargo;
	}

	public @Nullable String getImagemTipo() {
		return imagemTipo;
	}

	public byte @Nullable [] getImagem() {
		return imagem;
	}
}
