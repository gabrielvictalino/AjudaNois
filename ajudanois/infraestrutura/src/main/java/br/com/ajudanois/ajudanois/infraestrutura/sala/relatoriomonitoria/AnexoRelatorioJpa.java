package br.com.ajudanois.ajudanois.infraestrutura.sala.relatoriomonitoria;

import br.com.ajudanois.ajudanois.dominio.sala.relatoriomonitoria.AnexoRelatorio;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.Lob;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Um anexo do relatório de monitoria (RN003). */
@Embeddable
public class AnexoRelatorioJpa {
	@Column(name = "RMO_ANX_NOME")
	@NotNull
	@Size(max = AnexoRelatorio.NOME_TAMANHO)
	private String nome;

	@Column(name = "RMO_ANX_TIPO")
	@NotNull
	@Size(max = AnexoRelatorio.TIPO_CONTEUDO_TAMANHO)
	private String tipo;

	@Lob
	@Column(name = "RMO_ANX_CONTEUDO", length = AnexoRelatorio.TAMANHO_MAXIMO)
	@NotNull
	private byte[] conteudo;

	protected AnexoRelatorioJpa() {
	}

	public AnexoRelatorioJpa(String nome, String tipo, byte[] conteudo) {
		this.nome = nome;
		this.tipo = tipo;
		this.conteudo = conteudo;
	}

	public String getNome() {
		return nome;
	}

	public String getTipo() {
		return tipo;
	}

	public byte[] getConteudo() {
		return conteudo;
	}
}
