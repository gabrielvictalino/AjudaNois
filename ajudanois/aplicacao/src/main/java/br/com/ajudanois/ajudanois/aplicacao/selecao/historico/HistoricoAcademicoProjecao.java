package br.com.ajudanois.ajudanois.aplicacao.selecao.historico;

import java.time.LocalDateTime;
import java.util.Objects;

import br.com.ajudanois.ajudanois.dominio.Email;
import br.com.ajudanois.ajudanois.dominio.selecao.historico.HistoricoAcademico;
import dev.sauloaraujo.d5.framework.aplicacao.IProjecao;

/** Linha da lista de históricos confirmados: aluno, semestre, data do envio e quantas disciplinas. */
public final class HistoricoAcademicoProjecao implements IProjecao<HistoricoAcademico> {
	private final Email aluno;
	private final String semestre;
	private final LocalDateTime enviadoEm;
	private final int quantidadeDisciplinas;

	public HistoricoAcademicoProjecao(String aluno, String semestre, LocalDateTime enviadoEm,
			int quantidadeDisciplinas) {
		this.aluno = new Email(Objects.requireNonNull(aluno));
		this.semestre = Objects.requireNonNull(semestre);
		this.enviadoEm = Objects.requireNonNull(enviadoEm);
		this.quantidadeDisciplinas = quantidadeDisciplinas;
	}

	public Email getAluno() {
		return aluno;
	}

	public String getSemestre() {
		return semestre;
	}

	public LocalDateTime getEnviadoEm() {
		return enviadoEm;
	}

	public int getQuantidadeDisciplinas() {
		return quantidadeDisciplinas;
	}
}
