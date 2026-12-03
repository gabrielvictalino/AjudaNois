package br.com.ajudanois.ajudanois.infraestrutura.administrativo.sala;

import java.time.LocalDate;

import br.com.ajudanois.ajudanois.dominio.administrativo.sala.SituacaoConvite;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;

@Embeddable
public class ConviteSalaJpa {
	@Column(name = "USU_EMAIL")
	private String aluno;

	@Column(name = "CNV_ENVIO")
	private LocalDate enviadoEm;

	@Enumerated(EnumType.STRING)
	@Column(name = "CNV_SITUACAO")
	private SituacaoConvite situacao;

	protected ConviteSalaJpa() {
	}

	public ConviteSalaJpa(String aluno, LocalDate enviadoEm, SituacaoConvite situacao) {
		this.aluno = aluno;
		this.enviadoEm = enviadoEm;
		this.situacao = situacao;
	}

	public String getAluno() {
		return aluno;
	}

	public LocalDate getEnviadoEm() {
		return enviadoEm;
	}

	public SituacaoConvite getSituacao() {
		return situacao;
	}
}
