package br.com.ajudanois.ajudanois.infraestrutura.sala.entrega;

import java.math.BigDecimal;

import org.jspecify.annotations.Nullable;

import br.com.ajudanois.ajudanois.dominio.sala.entrega.ArquivoPdf;
import jakarta.persistence.Basic;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.FetchType;
import jakarta.persistence.Lob;
import jakarta.validation.constraints.Size;

@Embeddable
public class RespostaJpa {
	@Column(name = "RES_TEXTO", length = 5000)
	@Size(max = 5000)
	private @Nullable String texto;

	@Column(name = "RES_ARQUIVO_NM")
	@Size(max = ArquivoPdf.NOME_TAMANHO)
	private @Nullable String arquivoNome;

	@Lob
	@Basic(fetch = FetchType.EAGER)
	@Column(name = "RES_ARQUIVO")
	@Size(max = ArquivoPdf.TAMANHO_MAXIMO)
	private byte @Nullable [] arquivo;

	@Column(name = "RES_PONTOS", precision = 6, scale = 2)
	private @Nullable BigDecimal pontos;

	protected RespostaJpa() {
	}

	public RespostaJpa(@Nullable String texto, @Nullable String arquivoNome, byte @Nullable [] arquivo,
			@Nullable BigDecimal pontos) {
		this.texto = texto;
		this.arquivoNome = arquivoNome;
		this.arquivo = arquivo;
		this.pontos = pontos;
	}

	public @Nullable String getTexto() {
		return texto;
	}

	public @Nullable String getArquivoNome() {
		return arquivoNome;
	}

	public byte @Nullable [] getArquivo() {
		return arquivo;
	}

	public @Nullable BigDecimal getPontos() {
		return pontos;
	}
}
