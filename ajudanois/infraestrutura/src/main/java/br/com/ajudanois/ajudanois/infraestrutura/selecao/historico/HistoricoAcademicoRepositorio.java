package br.com.ajudanois.ajudanois.infraestrutura.selecao.historico;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

import br.com.ajudanois.ajudanois.dominio.Email;
import br.com.ajudanois.ajudanois.dominio.administrativo.materia.MateriaCodigo;
import br.com.ajudanois.ajudanois.dominio.selecao.historico.DisciplinaAprovada;
import br.com.ajudanois.ajudanois.dominio.selecao.historico.EnvioHistorico;
import br.com.ajudanois.ajudanois.dominio.selecao.historico.HistoricoAcademico;
import br.com.ajudanois.ajudanois.dominio.selecao.historico.HistoricoAcademicoServico;
import br.com.ajudanois.ajudanois.dominio.selecao.historico.Semestre;
import br.com.ajudanois.ajudanois.dominio.selecao.historico.spi.IHistoricoAcademicoRepositorio;
import dev.sauloaraujo.d5.framework.infraestrutura.AgregadoRepositorioAbstrato;

public class HistoricoAcademicoRepositorio
		extends AgregadoRepositorioAbstrato<Email, HistoricoAcademico, String, HistoricoAcademicoJpa>
		implements IHistoricoAcademicoRepositorio {
	private final IHistoricoAcademicoRepositorioJpa repositorioJpa;

	public HistoricoAcademicoRepositorio(IHistoricoAcademicoRepositorioJpa repositorioJpa) {
		super(repositorioJpa, HistoricoAcademicoServico.IDENTIFICADOR_INEXISTENTE_MODELO);
		this.repositorioJpa = Objects.requireNonNull(repositorioJpa);
	}

	@Override
	protected HistoricoAcademicoJpa paraJpa(HistoricoAcademico agregado) {
		Objects.requireNonNull(agregado);
		var jpa = new HistoricoAcademicoJpa(agregado.getAluno().toString());
		agregado.getConfirmado().ifPresentOrElse(
				envio -> jpa.definirConfirmado(envio.getSemestre().toString(), envio.getEnviadoEm(),
						envio.getMatricula(), envio.getFormato(), paraJpa(envio.getDisciplinas())),
				() -> jpa.definirConfirmado(null, null, null, null, List.of()));
		agregado.getPendente().ifPresentOrElse(
				envio -> jpa.definirPendente(envio.getSemestre().toString(), envio.getEnviadoEm(),
						envio.getMatricula(), envio.getFormato(), paraJpa(envio.getDisciplinas())),
				() -> jpa.definirPendente(null, null, null, null, List.of()));
		return jpa;
	}

	private static List<DisciplinaJpa> paraJpa(List<DisciplinaAprovada> disciplinas) {
		return disciplinas.stream().map(disciplina -> new DisciplinaJpa(disciplina.getCodigo().toString(),
				disciplina.getNome(), disciplina.getMedia())).toList();
	}

	@Override
	protected HistoricoAcademico paraAgregado(HistoricoAcademicoJpa jpa) {
		Objects.requireNonNull(jpa);
		var confirmado = jpa.getConfirmadoSemestre() == null ? Optional.<EnvioHistorico>empty()
				: Optional.of(new EnvioHistorico(Semestre.ler(jpa.getConfirmadoSemestre()),
						Objects.requireNonNull(jpa.getConfirmadoEnviadoEm()),
						Objects.requireNonNull(jpa.getConfirmadoMatricula()),
						Objects.requireNonNull(jpa.getConfirmadoFormato()),
						paraAgregado(jpa.getConfirmadoDisciplinas())));
		var pendente = jpa.getPendenteSemestre() == null ? Optional.<EnvioHistorico>empty()
				: Optional.of(new EnvioHistorico(Semestre.ler(jpa.getPendenteSemestre()),
						Objects.requireNonNull(jpa.getPendenteEnviadoEm()),
						Objects.requireNonNull(jpa.getPendenteMatricula()),
						Objects.requireNonNull(jpa.getPendenteFormato()), paraAgregado(jpa.getPendenteDisciplinas())));
		return new HistoricoAcademico(new Email(jpa.getAluno()), confirmado, pendente);
	}

	private static List<DisciplinaAprovada> paraAgregado(List<DisciplinaJpa> disciplinas) {
		return disciplinas.stream().map(disciplina -> new DisciplinaAprovada(
				new MateriaCodigo(disciplina.getCodigo()), disciplina.getNome(), disciplina.getMedia())).toList();
	}

	@Override
	protected String paraIdentificadorJpa(Email identificador) {
		return Objects.requireNonNull(identificador).toString();
	}

	@Override
	public Optional<String> buscarMatricula(Email aluno) {
		Objects.requireNonNull(aluno);
		return repositorioJpa.buscarMatricula(aluno.toString());
	}
}
