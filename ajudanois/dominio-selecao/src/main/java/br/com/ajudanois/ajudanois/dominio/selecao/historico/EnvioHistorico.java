package br.com.ajudanois.ajudanois.dominio.selecao.historico;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;

import org.apache.commons.lang3.Validate;
import org.jspecify.annotations.Nullable;

import dev.sauloaraujo.d5.framework.dominio.IObjetoValor;

/**
 * Um envio do PDF do histórico: o semestre e o momento do envio, a matrícula conferida (RN003), o
 * formato reconhecido e as disciplinas aprovadas extraídas (RN004).
 */
public final class EnvioHistorico implements IObjetoValor {
	public static final String SEM_DISCIPLINAS = "Nenhuma disciplina aprovada foi encontrada no histórico";
	public static final String DISCIPLINA_REPETIDA_MODELO = "A disciplina %s aparece mais de uma vez no envio";
	public static final String MATRICULA_INVALIDA = "A matrícula do histórico deve ter só números";

	private final Semestre semestre;
	private final LocalDateTime enviadoEm;
	private final String matricula;
	private final String formato;
	private final List<DisciplinaAprovada> disciplinas;

	public EnvioHistorico(Semestre semestre, LocalDateTime enviadoEm, String matricula, String formato,
			List<DisciplinaAprovada> disciplinas) {
		this.semestre = Objects.requireNonNull(semestre);
		this.enviadoEm = Objects.requireNonNull(enviadoEm);
		this.matricula = Objects.requireNonNull(matricula).strip();
		Validate.isTrue(this.matricula.matches("\\d+"), MATRICULA_INVALIDA);
		this.formato = Validate.notBlank(formato);
		// RN004: sem disciplina aprovada, o envio é recusado.
		Validate.isTrue(!Objects.requireNonNull(disciplinas).isEmpty(), SEM_DISCIPLINAS);
		var codigos = new HashSet<String>();
		for (var disciplina : disciplinas) {
			Validate.isTrue(codigos.add(disciplina.getCodigo().toString()), DISCIPLINA_REPETIDA_MODELO,
					disciplina.getCodigo());
		}
		this.disciplinas = List.copyOf(disciplinas);
	}

	public Semestre getSemestre() {
		return semestre;
	}

	public LocalDateTime getEnviadoEm() {
		return enviadoEm;
	}

	public String getMatricula() {
		return matricula;
	}

	public String getFormato() {
		return formato;
	}

	public List<DisciplinaAprovada> getDisciplinas() {
		return disciplinas;
	}

	@Override
	public boolean equals(@Nullable Object outro) {
		return outro instanceof EnvioHistorico envio && envio.semestre.equals(semestre)
				&& envio.enviadoEm.equals(enviadoEm) && envio.matricula.equals(matricula)
				&& envio.formato.equals(formato) && envio.disciplinas.equals(disciplinas);
	}

	@Override
	public int hashCode() {
		return Objects.hash(semestre, enviadoEm, matricula, formato, disciplinas);
	}
}
