package br.com.ajudanois.ajudanois.dominio.selecao.historico;

import java.math.BigDecimal;
import java.util.Objects;
import java.util.Optional;

import org.apache.commons.lang3.Validate;

import br.com.ajudanois.ajudanois.dominio.Email;
import br.com.ajudanois.ajudanois.dominio.administrativo.materia.MateriaCodigo;
import dev.sauloaraujo.d5.framework.dominio.IAgregado;

/**
 * Histórico acadêmico de um aluno (F03), identificado pelo e-mail dele. Guarda o envio confirmado,
 * que é o que vale para as inscrições, e o envio que aguarda a conferência do aluno (RN005). Um envio
 * novo substitui o anterior só quando é confirmado (RN006).
 */
public final class HistoricoAcademico implements IAgregado<Email> {
	public static final String SEM_ENVIO_PENDENTE = "Não há histórico enviado aguardando conferência";
	public static final String SEMESTRE_ENCERRADO_MODELO = "O histórico foi enviado no semestre %s, que já terminou: envie o histórico de novo";

	private final Email aluno;
	private final Optional<EnvioHistorico> confirmado;
	private final Optional<EnvioHistorico> pendente;

	public HistoricoAcademico(Email aluno, Optional<EnvioHistorico> confirmado, Optional<EnvioHistorico> pendente) {
		this.aluno = Objects.requireNonNull(aluno);
		this.confirmado = Objects.requireNonNull(confirmado);
		this.pendente = Objects.requireNonNull(pendente);
	}

	/** Histórico de um aluno que ainda não enviou nenhum PDF. */
	public static HistoricoAcademico novo(Email aluno) {
		return new HistoricoAcademico(aluno, Optional.empty(), Optional.empty());
	}

	/** RN005 e RN006: o envio novo fica aguardando a conferência e substitui outro que também aguardava. */
	public HistoricoAcademico enviar(EnvioHistorico envio) {
		Objects.requireNonNull(envio);
		return new HistoricoAcademico(aluno, confirmado, Optional.of(envio));
	}

	/**
	 * RN005 e RN006: o aluno confirma as disciplinas extraídas, e o envio passa a ser o histórico dele.
	 * RN001: um envio feito num semestre que já terminou não vale mais e não pode ser confirmado.
	 */
	public HistoricoAcademico confirmar(Semestre semestreAtual) {
		Objects.requireNonNull(semestreAtual);
		var envio = pendente.orElseThrow(() -> new IllegalStateException(SEM_ENVIO_PENDENTE));
		Validate.validState(envio.getSemestre().equals(semestreAtual), SEMESTRE_ENCERRADO_MODELO,
				envio.getSemestre());
		return new HistoricoAcademico(aluno, Optional.of(envio), Optional.empty());
	}

	/** O aluno desiste do envio que aguarda conferência; o histórico confirmado continua valendo. */
	public HistoricoAcademico descartar() {
		Validate.validState(pendente.isPresent(), SEM_ENVIO_PENDENTE);
		return new HistoricoAcademico(aluno, confirmado, Optional.empty());
	}

	/** RN001: o histórico só vale no semestre em que foi enviado. */
	public boolean valeNoSemestre(Semestre semestre) {
		Objects.requireNonNull(semestre);
		return confirmado.map(envio -> envio.getSemestre().equals(semestre)).orElse(false);
	}

	/** RN008: média do aluno na disciplina aprovada com o código da matéria, se houver. */
	public Optional<BigDecimal> mediaNaDisciplina(MateriaCodigo codigo) {
		Objects.requireNonNull(codigo);
		return confirmado.stream().flatMap(envio -> envio.getDisciplinas().stream())
				.filter(disciplina -> disciplina.getCodigo().equals(codigo)).map(DisciplinaAprovada::getMedia)
				.findFirst();
	}

	public boolean isVazio() {
		return confirmado.isEmpty() && pendente.isEmpty();
	}

	@Override
	public Optional<Email> getIdentificador() {
		return Optional.of(aluno);
	}

	public Email getAluno() {
		return aluno;
	}

	public Optional<EnvioHistorico> getConfirmado() {
		return confirmado;
	}

	public Optional<EnvioHistorico> getPendente() {
		return pendente;
	}
}
