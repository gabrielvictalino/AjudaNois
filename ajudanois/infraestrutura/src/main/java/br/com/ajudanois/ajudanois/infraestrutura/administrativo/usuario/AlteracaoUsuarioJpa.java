package br.com.ajudanois.ajudanois.infraestrutura.administrativo.usuario;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Embeddable
public class AlteracaoUsuarioJpa {
	@Column(name = "HIS_DT")
	@NotNull
	private LocalDateTime data;

	@Column(name = "HIS_DS")
	@NotNull
	@Size(max = 500)
	private String descricao;

	@Column(name = "HIS_RESP")
	@NotNull
	@Size(max = 254)
	private String responsavel;

	protected AlteracaoUsuarioJpa() {
	}

	public AlteracaoUsuarioJpa(LocalDateTime data, String descricao, String responsavel) {
		this.data = data;
		this.descricao = descricao;
		this.responsavel = responsavel;
	}

	public LocalDateTime getData() {
		return data;
	}

	public String getDescricao() {
		return descricao;
	}

	public String getResponsavel() {
		return responsavel;
	}
}
