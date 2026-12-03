package br.com.ajudanois.ajudanois.infraestrutura.selecao.historico;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.jspecify.annotations.Nullable;

import br.com.ajudanois.ajudanois.dominio.Email;
import br.com.ajudanois.ajudanois.dominio.selecao.historico.HistoricoAcademico;
import dev.sauloaraujo.d5.framework.infraestrutura.IAgregadoJpa;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Histórico acadêmico do aluno: o envio confirmado e o envio que aguarda conferência, cada um com as
 * suas disciplinas aprovadas. Os campos de um envio ficam nulos quando ele não existe.
 */
@Entity
@Table(name = "HAC_HISTORICO")
public class HistoricoAcademicoJpa implements IAgregadoJpa<HistoricoAcademico> {
	private static final int SEMESTRE_TAMANHO = 6;
	private static final int MATRICULA_TAMANHO = 30;
	private static final int FORMATO_TAMANHO = 60;

	@Id
	@Column(name = "USU_EMAIL", updatable = false)
	@NotNull
	@Size(max = Email.TAMANHO)
	private String aluno;

	@Column(name = "HAC_CONF_SEMESTRE")
	@Size(max = SEMESTRE_TAMANHO)
	private @Nullable String confirmadoSemestre;

	@Column(name = "HAC_CONF_DT")
	private @Nullable LocalDateTime confirmadoEnviadoEm;

	@Column(name = "HAC_CONF_MATRICULA")
	@Size(max = MATRICULA_TAMANHO)
	private @Nullable String confirmadoMatricula;

	@Column(name = "HAC_CONF_FORMATO")
	@Size(max = FORMATO_TAMANHO)
	private @Nullable String confirmadoFormato;

	@ElementCollection(fetch = FetchType.EAGER)
	@CollectionTable(name = "HAC_DISCIPLINA_CONFIRMADA", joinColumns = @JoinColumn(name = "USU_EMAIL"))
	@OrderColumn(name = "DIS_ORDEM")
	private List<DisciplinaJpa> confirmadoDisciplinas = new ArrayList<>();

	@Column(name = "HAC_PEND_SEMESTRE")
	@Size(max = SEMESTRE_TAMANHO)
	private @Nullable String pendenteSemestre;

	@Column(name = "HAC_PEND_DT")
	private @Nullable LocalDateTime pendenteEnviadoEm;

	@Column(name = "HAC_PEND_MATRICULA")
	@Size(max = MATRICULA_TAMANHO)
	private @Nullable String pendenteMatricula;

	@Column(name = "HAC_PEND_FORMATO")
	@Size(max = FORMATO_TAMANHO)
	private @Nullable String pendenteFormato;

	@ElementCollection(fetch = FetchType.EAGER)
	@CollectionTable(name = "HAC_DISCIPLINA_PENDENTE", joinColumns = @JoinColumn(name = "USU_EMAIL"))
	@OrderColumn(name = "DIS_ORDEM")
	private List<DisciplinaJpa> pendenteDisciplinas = new ArrayList<>();

	protected HistoricoAcademicoJpa() {
	}

	public HistoricoAcademicoJpa(String aluno) {
		this.aluno = aluno;
	}

	public void definirConfirmado(@Nullable String semestre, @Nullable LocalDateTime enviadoEm,
			@Nullable String matricula, @Nullable String formato, List<DisciplinaJpa> disciplinas) {
		this.confirmadoSemestre = semestre;
		this.confirmadoEnviadoEm = enviadoEm;
		this.confirmadoMatricula = matricula;
		this.confirmadoFormato = formato;
		this.confirmadoDisciplinas = new ArrayList<>(disciplinas);
	}

	public void definirPendente(@Nullable String semestre, @Nullable LocalDateTime enviadoEm,
			@Nullable String matricula, @Nullable String formato, List<DisciplinaJpa> disciplinas) {
		this.pendenteSemestre = semestre;
		this.pendenteEnviadoEm = enviadoEm;
		this.pendenteMatricula = matricula;
		this.pendenteFormato = formato;
		this.pendenteDisciplinas = new ArrayList<>(disciplinas);
	}

	public String getAluno() {
		return aluno;
	}

	public @Nullable String getConfirmadoSemestre() {
		return confirmadoSemestre;
	}

	public @Nullable LocalDateTime getConfirmadoEnviadoEm() {
		return confirmadoEnviadoEm;
	}

	public @Nullable String getConfirmadoMatricula() {
		return confirmadoMatricula;
	}

	public @Nullable String getConfirmadoFormato() {
		return confirmadoFormato;
	}

	public List<DisciplinaJpa> getConfirmadoDisciplinas() {
		return confirmadoDisciplinas;
	}

	public @Nullable String getPendenteSemestre() {
		return pendenteSemestre;
	}

	public @Nullable LocalDateTime getPendenteEnviadoEm() {
		return pendenteEnviadoEm;
	}

	public @Nullable String getPendenteMatricula() {
		return pendenteMatricula;
	}

	public @Nullable String getPendenteFormato() {
		return pendenteFormato;
	}

	public List<DisciplinaJpa> getPendenteDisciplinas() {
		return pendenteDisciplinas;
	}
}
