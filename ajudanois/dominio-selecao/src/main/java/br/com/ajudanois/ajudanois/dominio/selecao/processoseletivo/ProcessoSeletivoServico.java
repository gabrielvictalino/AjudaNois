package br.com.ajudanois.ajudanois.dominio.selecao.processoseletivo;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

import org.apache.commons.lang3.Validate;

import br.com.ajudanois.ajudanois.dominio.Autorizacao;
import br.com.ajudanois.ajudanois.dominio.Email;
import br.com.ajudanois.ajudanois.dominio.administrativo.materia.MateriaIdentificador;
import br.com.ajudanois.ajudanois.dominio.administrativo.materia.spi.IMateriaRepositorio;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.SalaIdentificador;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.SalaServico;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.SituacaoSala;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.spi.ISalaRepositorio;
import br.com.ajudanois.ajudanois.dominio.evento.IPublicadorEventos;
import br.com.ajudanois.ajudanois.dominio.selecao.historico.Semestre;
import br.com.ajudanois.ajudanois.dominio.selecao.inscricao.Inscricao;
import br.com.ajudanois.ajudanois.dominio.selecao.inscricao.InscricaoIdentificador;
import br.com.ajudanois.ajudanois.dominio.selecao.inscricao.SituacaoInscricao;
import br.com.ajudanois.ajudanois.dominio.selecao.inscricao.spi.IInscricaoRepositorio;
import br.com.ajudanois.ajudanois.dominio.selecao.processoseletivo.spi.IProcessoSeletivoRepositorio;
import dev.sauloaraujo.d5.framework.dominio.impl.AgregadoServicoAbstrato;
import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;

/**
 * Regras da F02 - Gerenciar processo seletivo. Aqui "professor" é o professor ou o coordenador, e
 * quem "gerencia" o processo é o coordenador ou um professor que leciona a matéria dele (RN001).
 */
public final class ProcessoSeletivoServico
		extends AgregadoServicoAbstrato<ProcessoSeletivoIdentificador, ProcessoSeletivo, ProcessoSeletivoAutorizacoes> {
	public static final String IDENTIFICADOR_INEXISTENTE_MODELO = "Não existe processo seletivo com o identificador %s";
	public static final String IDENTIFICADOR_EXISTENTE_MODELO = "Já existe um processo seletivo com o identificador %s";
	public static final String INSCRICAO_INEXISTENTE_MODELO = "Não existe inscrição com o identificador %s";
	public static final String MATERIA_INEXISTENTE_MODELO = "Não existe matéria com o identificador %s";
	public static final String SALA_INEXISTENTE_MODELO = "Não existe sala com o identificador %s";
	public static final String MATERIA_ARQUIVADA = "A matéria está arquivada: escolha uma matéria ativa";
	public static final String MATERIA_NAO_LECIONADA = "Você só gerencia processos seletivos das matérias que leciona";
	public static final String SALA_DE_OUTRA_MATERIA_MODELO = "A sala %s não é da matéria do processo";
	public static final String SALA_INATIVA_MODELO = "A sala %s não está ativa";
	public static final String SALA_SEM_PARTICIPACAO_MODELO = "Você só escolhe salas de que participa como professor: %s";
	public static final String INCLUSAO_INDEVIDA = "O processo novo começa sem formulário, nem cancelado nem finalizado, com quem o cria como responsável";
	public static final String ALTERACAO_INDEVIDA = "Formulário, responsável e situação do processo mudam só pelas ações próprias";
	public static final String MATERIA_BLOQUEADA = "A matéria não pode mais mudar porque o processo já tem inscritos";
	public static final String VAGAS_ABAIXO_DAS_PREENCHIDAS_MODELO = "As vagas não podem ficar abaixo das %d já preenchidas";
	public static final String VAGAS_ACIMA_DAS_SALAS_MODELO = "As vagas não podem passar de %d, que é quantos monitores do processo cabem nas salas escolhidas";
	public static final String FINALIZADO_NAO_EXCLUI = "O processo finalizado não pode ser excluído";
	public static final String COM_INSCRICOES = "O processo já recebeu inscrições: ele só pode ser cancelado";
	public static final String FORMULARIO_BLOQUEADO = "O formulário não pode ser editado enquanto houver alunos inscritos";
	public static final String INSCRICAO_DE_OUTRO_PROCESSO = "A inscrição não é deste processo seletivo";
	public static final String VAGAS_PREENCHIDAS = "Todas as vagas do processo já foram preenchidas";
	public static final String VAGAS_INSUFICIENTES_MODELO = "Cada sala ocupa uma vaga, e o processo só tem mais %d";
	public static final String CANDIDATOS_SEM_AVALIACAO = "Ainda há candidatos aguardando avaliação";
	public static final String INICIO_NO_PASSADO = "As inscrições não podem começar antes de hoje";

	private final IProcessoSeletivoRepositorio repositorio;
	private final IInscricaoRepositorio inscricaoRepositorio;
	private final IMateriaRepositorio materiaRepositorio;
	private final ISalaRepositorio salaRepositorio;
	private final SalaServico salaServico;
	private final IPublicadorEventos publicador;
	private final Clock relogio;

	public ProcessoSeletivoServico(ISegurancaServico segurancaServico, IProcessoSeletivoRepositorio repositorio,
			IInscricaoRepositorio inscricaoRepositorio, IMateriaRepositorio materiaRepositorio,
			ISalaRepositorio salaRepositorio, SalaServico salaServico, IPublicadorEventos publicador) {
		this(segurancaServico, repositorio, inscricaoRepositorio, materiaRepositorio, salaRepositorio, salaServico,
				publicador, Clock.systemDefaultZone());
	}

	/** Com o relógio que diz o dia de hoje, para os testes fixarem as datas (RN003). */
	public ProcessoSeletivoServico(ISegurancaServico segurancaServico, IProcessoSeletivoRepositorio repositorio,
			IInscricaoRepositorio inscricaoRepositorio, IMateriaRepositorio materiaRepositorio,
			ISalaRepositorio salaRepositorio, SalaServico salaServico, IPublicadorEventos publicador, Clock relogio) {
		super(segurancaServico, repositorio, IDENTIFICADOR_EXISTENTE_MODELO, IDENTIFICADOR_INEXISTENTE_MODELO);
		this.repositorio = Objects.requireNonNull(repositorio);
		this.inscricaoRepositorio = Objects.requireNonNull(inscricaoRepositorio);
		this.materiaRepositorio = Objects.requireNonNull(materiaRepositorio);
		this.salaRepositorio = Objects.requireNonNull(salaRepositorio);
		this.salaServico = Objects.requireNonNull(salaServico);
		this.publicador = Objects.requireNonNull(publicador);
		this.relogio = Objects.requireNonNull(relogio);
	}

	/** O dia de hoje, que decide a situação dos processos (RN003). */
	public LocalDate hoje() {
		return LocalDate.now(relogio);
	}

	private boolean possui(Autorizacao autorizacao) {
		return getSegurancaServico().possuiAutorizacao(autorizacao.name());
	}

	private Email usuario() {
		return new Email(getSegurancaServico().getUsuario());
	}

	/** RN001: o professor gerencia só os processos das matérias que leciona. */
	private boolean leciona(MateriaIdentificador materia) {
		return materiaRepositorio.existePorIdentificador(materia)
				&& materiaRepositorio.buscarPorIdentificador(materia).lecionadaPor(usuario());
	}

	/** RN001; o aluno só vê a página dos processos da F03, RN007. */
	@Override
	public ProcessoSeletivoAutorizacoes criarAutorizacoes(Optional<ProcessoSeletivoIdentificador> identificador) {
		Objects.requireNonNull(identificador);
		var coordenador = possui(Autorizacao.COORDENADOR);
		var professor = possui(Autorizacao.PROFESSOR);
		var cria = coordenador || professor;

		var processo = identificador.filter(repositorio::existePorIdentificador)
				.map(repositorio::buscarPorIdentificador);
		// Sem processo: vale o papel; a existência é conferida depois, com a mensagem própria.
		var gerencia = processo.map(atual -> coordenador || (professor && leciona(atual.getMateria())))
				.orElse(cria);
		// F03, RN007: o aluno vê a página do processo aberto e a dos processos em que se inscreveu.
		var aluno = possui(Autorizacao.ALUNO);
		var alunoVe = aluno && processo.map(atual -> atual.situacao(hoje()) == SituacaoProcesso.INSCRICOES_ABERTAS
				|| inscricaoRepositorio.doAlunoNoProcesso(identificador.orElseThrow(), usuario()).isPresent())
				.orElse(false);
		return new ProcessoSeletivoAutorizacoes(cria, gerencia || alunoVe, gerencia, gerencia, gerencia, gerencia,
				gerencia, gerencia);
	}

	/** RN001: matéria cadastrada e ativa; o professor só usa as matérias que leciona. */
	private void validarMateria(MateriaIdentificador identificador) {
		validarExistencia(materiaRepositorio::existePorIdentificador, identificador, MATERIA_INEXISTENTE_MODELO);
		var materia = materiaRepositorio.buscarPorIdentificador(identificador);
		Validate.validState(!materia.isArquivada(), MATERIA_ARQUIVADA);
		if (!possui(Autorizacao.COORDENADOR)) {
			Validate.validState(materia.lecionadaPor(usuario()), MATERIA_NAO_LECIONADA);
		}
	}

	/** RN006: salas ativas da matéria do processo; o professor só escolhe as de que participa. */
	private void validarSalas(ProcessoSeletivo processo, Collection<SalaIdentificador> jaEscolhidas) {
		var coordenador = possui(Autorizacao.COORDENADOR);
		var eu = usuario();
		for (var identificador : processo.getSalas()) {
			if (jaEscolhidas.contains(identificador)) {
				continue;
			}
			validarExistencia(salaRepositorio::existePorIdentificador, identificador, SALA_INEXISTENTE_MODELO);
			var sala = salaRepositorio.buscarPorIdentificador(identificador);
			Validate.isTrue(sala.getMateria().equals(processo.getMateria()), SALA_DE_OUTRA_MATERIA_MODELO,
					sala.getNome());
			Validate.validState(sala.getSituacao() == SituacaoSala.ATIVA, SALA_INATIVA_MODELO, sala.getNome());
			if (!coordenador) {
				Validate.validState(sala.ehProfessor(eu), SALA_SEM_PARTICIPACAO_MODELO, sala.getNome());
			}
		}
	}

	@Override
	protected void validarInclusao(ProcessoSeletivo agregado) {
		Objects.requireNonNull(agregado);
		var novo = !agregado.isCancelado() && !agregado.isFinalizado() && !agregado.getFormulario().isMontado()
				&& agregado.getResponsavel().equals(usuario());
		Validate.isTrue(novo, INCLUSAO_INDEVIDA);
		validarInicio(agregado.getInscricoes());
		validarMateria(agregado.getMateria());
		validarSalas(agregado, Set.of());
		validarVagasNasSalas(agregado, 0);
	}

	/**
	 * RN002: as vagas não passam dos lugares livres para monitores nas salas escolhidas. As vagas
	 * já preenchidas no processo também contam, porque já ocupam os seus lugares.
	 */
	private void validarVagasNasSalas(ProcessoSeletivo processo, int preenchidas) {
		var livres = processo.getSalas().stream().filter(salaRepositorio::existePorIdentificador)
				.map(salaRepositorio::buscarPorIdentificador).filter(sala -> sala.getSituacao() == SituacaoSala.ATIVA)
				.mapToLong(sala -> Math.max(0, sala.getMaximoMonitores() - sala.getMonitores().size())).sum();
		var limite = livres + preenchidas;
		Validate.validState(processo.getVagas() <= limite, VAGAS_ACIMA_DAS_SALAS_MODELO, limite);
	}

	/** RN002: as inscrições não começam num dia que já passou. */
	private void validarInicio(PeriodoInscricao inscricoes) {
		Validate.isTrue(!inscricoes.getInicio().isBefore(hoje()), INICIO_NO_PASSADO);
	}

	/** RN010: o monitor aprovado em duas salas preenche duas vagas. */
	private int vagasPreenchidas(ProcessoSeletivoIdentificador identificador) {
		return inscricaoRepositorio.candidatosDoProcesso(identificador).stream().mapToInt(Inscricao::getVagasOcupadas)
				.sum();
	}

	@Override
	protected void validarAlteracao(ProcessoSeletivo agregado) {
		Objects.requireNonNull(agregado);
		var identificador = agregado.getIdentificador().orElseThrow();
		var atual = repositorio.buscarPorIdentificador(identificador);

		var mesmaSituacao = agregado.getFormulario().equals(atual.getFormulario())
				&& agregado.getResponsavel().equals(atual.getResponsavel())
				&& agregado.isCancelado() == atual.isCancelado() && agregado.isFinalizado() == atual.isFinalizado()
				&& agregado.isInscricoesFinalizadas() == atual.isInscricoesFinalizadas();
		Validate.isTrue(mesmaSituacao, ALTERACAO_INDEVIDA);
		Validate.validState(!atual.situacao(hoje()).isEncerrado(), ProcessoSeletivo.ENCERRADO);

		// RN002: só uma nova data de início é conferida; a que já estava pode ter ficado para trás.
		if (!agregado.getInscricoes().getInicio().equals(atual.getInscricoes().getInicio())) {
			validarInicio(agregado.getInscricoes());
		}

		// RN004
		var mesmaMateria = agregado.getMateria().equals(atual.getMateria());
		if (!mesmaMateria) {
			Validate.validState(!inscricaoRepositorio.existeCandidatoDoProcesso(identificador), MATERIA_BLOQUEADA);
			validarMateria(agregado.getMateria());
		}
		var preenchidas = vagasPreenchidas(identificador);
		Validate.validState(agregado.getVagas() >= preenchidas, VAGAS_ABAIXO_DAS_PREENCHIDAS_MODELO, preenchidas);
		validarSalas(agregado, mesmaMateria ? atual.getSalas() : List.of());
		validarVagasNasSalas(agregado, preenchidas);
	}

	/** RN005 */
	@Override
	protected void validarExclusao(ProcessoSeletivoIdentificador identificador) {
		Objects.requireNonNull(identificador);
		Validate.validState(!repositorio.buscarPorIdentificador(identificador).isFinalizado(), FINALIZADO_NAO_EXCLUI);
		Validate.validState(!inscricaoRepositorio.existeDoProcesso(identificador), COM_INSCRICOES);
	}

	/** Cria o processo com quem está logado como responsável (RN001, RN002, RN006). */
	public ProcessoSeletivo criar(String titulo, MateriaIdentificador materia, Semestre semestre, int vagas,
			PeriodoInscricao inscricoes, List<SalaIdentificador> salas, Optional<BigDecimal> notaMinima,
			Optional<String> descricao) {
		return incluir(ProcessoSeletivo.novo(titulo, materia, semestre, vagas, inscricoes, salas, notaMinima,
				descricao, usuario()));
	}

	/** Altera os dados do cadastro (RN004). */
	public void editar(ProcessoSeletivoIdentificador identificador, String titulo, MateriaIdentificador materia,
			Semestre semestre, int vagas, PeriodoInscricao inscricoes, List<SalaIdentificador> salas,
			Optional<BigDecimal> notaMinima, Optional<String> descricao) {
		Objects.requireNonNull(identificador);
		validarAutorizacao(Optional.of(identificador), ProcessoSeletivoAutorizacoes::getAlterar);
		validarExistencia(identificador);
		alterar(repositorio.buscarPorIdentificador(identificador).comDados(titulo, materia, semestre, vagas,
				inscricoes, salas, notaMinima, descricao));
	}

	private List<Email> emails(List<Inscricao> inscricoes) {
		return inscricoes.stream().map(Inscricao::getAluno).toList();
	}

	/** RN005: o processo é cancelado, e os candidatos são avisados. */
	public void cancelar(ProcessoSeletivoIdentificador identificador) {
		Objects.requireNonNull(identificador);
		validarAutorizacao(Optional.of(identificador), ProcessoSeletivoAutorizacoes::getCancelar);
		validarExistencia(identificador);
		var processo = repositorio.buscarPorIdentificador(identificador).cancelar();
		repositorio.alterar(processo);
		var candidatos = emails(inscricaoRepositorio.candidatosDoProcesso(identificador));
		if (!candidatos.isEmpty()) {
			publicador.publicar(new ProcessoSeletivoCancelado(identificador, processo.getTitulo(), candidatos));
		}
	}

	/** RN007 a RN009: salva o formulário numa nova versão, se não houver inscritos. */
	public void salvarFormulario(ProcessoSeletivoIdentificador identificador, List<Pergunta> perguntas) {
		Objects.requireNonNull(identificador);
		Objects.requireNonNull(perguntas);
		validarAutorizacao(Optional.of(identificador), ProcessoSeletivoAutorizacoes::getMontarFormulario);
		validarExistencia(identificador);
		Validate.isTrue(!perguntas.isEmpty(), Formulario.SEM_PERGUNTAS);
		Validate.validState(!inscricaoRepositorio.existeCandidatoDoProcesso(identificador), FORMULARIO_BLOQUEADO);
		repositorio.alterar(repositorio.buscarPorIdentificador(identificador).salvarFormulario(perguntas));
	}

	/** A inscrição existe e é do processo. */
	private Inscricao inscricaoDoProcesso(ProcessoSeletivoIdentificador processo, InscricaoIdentificador inscricao) {
		validarExistencia(inscricaoRepositorio::existePorIdentificador, inscricao, INSCRICAO_INEXISTENTE_MODELO);
		var atual = inscricaoRepositorio.buscarPorIdentificador(inscricao);
		Validate.isTrue(atual.getProcesso().equals(processo), INSCRICAO_DE_OUTRO_PROCESSO);
		return atual;
	}

	/**
	 * RN010 a RN013: aprova o candidato, que vira monitor da matéria e é alocado nas salas escolhidas do
	 * processo. A sala confere o próprio máximo de monitores (F04).
	 */
	public void aprovar(ProcessoSeletivoIdentificador identificador, InscricaoIdentificador inscricao,
			List<SalaIdentificador> salas) {
		Objects.requireNonNull(identificador);
		Objects.requireNonNull(inscricao);
		Objects.requireNonNull(salas);
		validarAutorizacao(Optional.of(identificador), ProcessoSeletivoAutorizacoes::getAvaliar);
		validarExistencia(identificador);
		var processo = repositorio.buscarPorIdentificador(identificador);
		var candidato = inscricaoDoProcesso(identificador, inscricao);
		processo.validarSalasDoProcesso(salas);
		processo.validarEmAvaliacao(hoje());
		var restantes = processo.getVagas() - vagasPreenchidas(identificador);
		Validate.validState(restantes > 0, VAGAS_PREENCHIDAS);

		var aprovado = candidato.aprovar(salas);
		Validate.validState(aprovado.getVagasOcupadas() <= restantes, VAGAS_INSUFICIENTES_MODELO, restantes);
		for (var sala : aprovado.getSalasAlocadas()) {
			salaServico.alocarMonitor(sala, aprovado.getAluno());
		}
		inscricaoRepositorio.alterar(aprovado);
		publicador.publicar(new MonitorAprovado(aprovado.getAluno(), processo.getMateria(), processo.getSemestre(),
				aprovado.getSalasAlocadas()));
	}

	/** RN010 e RN014: o candidato reprovado vai para a lista de espera. */
	public void reprovar(ProcessoSeletivoIdentificador identificador, InscricaoIdentificador inscricao) {
		Objects.requireNonNull(identificador);
		Objects.requireNonNull(inscricao);
		validarAutorizacao(Optional.of(identificador), ProcessoSeletivoAutorizacoes::getAvaliar);
		validarExistencia(identificador);
		var processo = repositorio.buscarPorIdentificador(identificador);
		var candidato = inscricaoDoProcesso(identificador, inscricao);
		processo.validarEmAvaliacao(hoje());
		inscricaoRepositorio.alterar(candidato.reprovar());
	}

	/** RN003: finaliza as inscrições antes do prazo; o processo passa à avaliação dos candidatos. */
	public void finalizarInscricoes(ProcessoSeletivoIdentificador identificador) {
		Objects.requireNonNull(identificador);
		validarAutorizacao(Optional.of(identificador), ProcessoSeletivoAutorizacoes::getFinalizar);
		validarExistencia(identificador);
		var processo = repositorio.buscarPorIdentificador(identificador);
		repositorio.alterar(processo.finalizarInscricoes(hoje()));
	}

	/** RN015: com todos avaliados, finaliza e manda o resultado a cada candidato. */
	public void finalizar(ProcessoSeletivoIdentificador identificador) {
		Objects.requireNonNull(identificador);
		validarAutorizacao(Optional.of(identificador), ProcessoSeletivoAutorizacoes::getFinalizar);
		validarExistencia(identificador);
		var processo = repositorio.buscarPorIdentificador(identificador);
		processo.validarEmAvaliacao(hoje());
		var candidatos = inscricaoRepositorio.candidatosDoProcesso(identificador);
		Validate.validState(candidatos.stream().noneMatch(Inscricao::isAguardandoAvaliacao), CANDIDATOS_SEM_AVALIACAO);

		var finalizado = processo.finalizar(hoje());
		repositorio.alterar(finalizado);
		var aprovados = candidatos.stream().filter(inscricao -> inscricao.getSituacao() == SituacaoInscricao.APROVADA)
				.toList();
		var espera = candidatos.stream().filter(inscricao -> inscricao.getSituacao() != SituacaoInscricao.APROVADA)
				.toList();
		if (!aprovados.isEmpty()) {
			publicador.publicar(new ResultadoProcessoSeletivo(identificador, finalizado.getTitulo(), true,
					emails(aprovados)));
		}
		if (!espera.isEmpty()) {
			publicador.publicar(new ResultadoProcessoSeletivo(identificador, finalizado.getTitulo(), false,
					emails(espera)));
		}
	}
}
