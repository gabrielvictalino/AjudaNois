package br.com.ajudanois.ajudanois.infraestrutura.sala.chamada;

import java.time.LocalDateTime;

import org.jspecify.annotations.Nullable;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.validation.constraints.NotNull;

@Embeddable
public class PresencaJpa {
	@Column(name = "USU_EMAIL")
	@NotNull
	private String aluno;

	@Column(name = "PRE_REGISTRADA_EM")
	@NotNull
	private LocalDateTime registradaEm;

	@Column(name = "PRE_RESPONSAVEL")
	private @Nullable String responsavel;

	protected PresencaJpa() {
	}

	public PresencaJpa(String aluno, LocalDateTime registradaEm, @Nullable String responsavel) {
		this.aluno = aluno;
		this.registradaEm = registradaEm;
		this.responsavel = responsavel;
	}

	public String getAluno() {
		return aluno;
	}

	public LocalDateTime getRegistradaEm() {
		return registradaEm;
	}

	public @Nullable String getResponsavel() {
		return responsavel;
	}
}
