package br.com.ajudanois.ajudanois.infraestrutura.selecao.historico;

import java.math.BigDecimal;

import br.com.ajudanois.ajudanois.dominio.administrativo.materia.MateriaCodigo;
import br.com.ajudanois.ajudanois.dominio.selecao.historico.DisciplinaAprovada;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Disciplina aprovada de um envio do histórico. */
@Embeddable
public class DisciplinaJpa {
	@Column(name = "DIS_CD")
	@NotNull
	@Size(max = MateriaCodigo.TAMANHO)
	private String codigo;

	@Column(name = "DIS_NM")
	@NotNull
	@Size(max = DisciplinaAprovada.NOME_TAMANHO)
	private String nome;

	@Column(name = "DIS_MEDIA", precision = 4, scale = 2)
	@NotNull
	private BigDecimal media;

	protected DisciplinaJpa() {
	}

	public DisciplinaJpa(String codigo, String nome, BigDecimal media) {
		this.codigo = codigo;
		this.nome = nome;
		this.media = media;
	}

	public String getCodigo() {
		return codigo;
	}

	public String getNome() {
		return nome;
	}

	public BigDecimal getMedia() {
		return media;
	}
}
