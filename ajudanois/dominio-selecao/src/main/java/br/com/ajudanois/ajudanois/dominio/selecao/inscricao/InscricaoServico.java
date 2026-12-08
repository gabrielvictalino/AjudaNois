package br.com.ajudanois.ajudanois.dominio.selecao.inscricao;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import org.apache.commons.lang3.Validate;

import br.com.ajudanois.ajudanois.dominio.Autorizacao;
import br.com.ajudanois.ajudanois.dominio.Email;
import br.com.ajudanois.ajudanois.dominio.administrativo.materia.MateriaIdentificador;
import br.com.ajudanois.ajudanois.dominio.administrativo.materia.spi.IMateriaRepositorio;
import br.com.ajudanois.ajudanois.dominio.selecao.historico.Semestre;
import br.com.ajudanois.ajudanois.dominio.selecao.historico.spi.IHistoricoAcademicoRepositorio;
import br.com.ajudanois.ajudanois.dominio.selecao.inscricao.spi.IHorasMonitoria;
import br.com.ajudanois.ajudanois.dominio.selecao.inscricao.spi.IInscricaoRepositorio;
import br.com.ajudanois.ajudanois.dominio.selecao.processoseletivo.ProcessoSeletivo;
import br.com.ajudanois.ajudanois.dominio.selecao.processoseletivo.ProcessoSeletivoIdentificador;
import br.com.ajudanois.ajudanois.dominio.selecao.processoseletivo.SituacaoProcesso;
import br.com.ajudanois.ajudanois.dominio.selecao.processoseletivo.spi.IProcessoSeletivoRepositorio;
import dev.sauloaraujo.d5.framework.dominio.impl.AgregadoServicoAbstrato;
import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;

/**
 * Regras da inscrição da F03 - Executar processo seletivo (RN007 a RN014): requisitos, uma inscrição
 * ativa por vez, respostas do formulário, arquivos e cancelamento. A avaliação é da F02.
 */
public final class InscricaoServico
		extends AgregadoServicoAbstrato<InscricaoIdentificador, Inscricao, InscricaoAutorizacoes> {
	public static final String IDENTIFICADOR_INEXISTENTE_MODELO = "Não existe inscrição com o identificador %s";
	public static final String IDENTIFICADOR_EXISTENTE_MODELO = "Já existe uma inscrição com o identificador %s";
	public static final String PROCESSO_INEXISTENTE_MODELO = "Não existe processo seletivo com o identificador %s";
	public static final String INSCRICOES_FECHADAS = "As inscrições deste processo não estão abertas";
	public static final String SEM_HISTORICO = "Envie o histórico acadêmico deste semestre antes de se inscrever";
	public static final String SEM_DISCIPLINA_MODELO = "Você precisa ter sido aprovado na matéria %s para se inscrever";
	public static final String MEDIA_ABAIXO_MODELO = "Sua média na matéria (%s) é menor que a nota mínima do processo (%s)";
	public static final String JA_MONITOR = "Você já é monitor da matéria deste processo";
	public static final String JA_INSCRITO = "Você já está inscrito neste processo";
	public static final String OUTRA_INSCRICAO_ATIVA_MODELO = "Você já tem uma inscrição ativa no processo \"%s\"";
	public static final String FORMULARIO_ALTERADO = "O formulário foi alterado enquanto você respondia: confira as perguntas da versão nova e envie de novo";
	public static final String PROCESSO_ENCERRADO = "O processo já foi finalizado ou cancelado: a inscrição não pode mais ser cancelada";

	private final IInscricaoRepositorio repositorio;
	private final IProcessoSeletivoRepositorio processoRepositorio;
	private final IMateriaRepositorio materiaRepositorio;
	private final IHistoricoAcademicoRepositorio historicoRepositorio;
	private final IHorasMonitoria horasMonitoria;
	private final Clock relogio;

	public InscricaoServico(ISegurancaServico segurancaServico, IInscricaoRepositorio repositorio,
			IProcessoSeletivoRepositorio processoRepositorio, IMateriaRepositorio materiaRepositorio,
			IHistoricoAcademicoRepositorio historicoRepositorio, IHorasMonitoria horasMonitoria) {
		this(segurancaServico, repositorio, processoRepositorio, materiaRepositorio, historicoRepositorio,
				horasMonitoria, Clock.systemDefaultZone());
	}

	/** Com o relógio que diz o dia de hoje, para os testes fixarem as datas. */
	public InscricaoServico(ISegurancaServico segurancaServico, IInscricaoRepositorio repositorio,
			IProcessoSeletivoRepositorio processoRepositorio, IMateriaRepositorio materiaRepositorio,
			IHistoricoAcademicoRepositorio historicoRepositorio, IHorasMonitoria horasMonitoria, Clock relogio) {
		super(segurancaServico, repositorio, IDENTIFICADOR_EXISTENTE_MODELO, IDENTIFICADOR_INEXISTENTE_MODELO);
		this.repositorio = Objects.requireNonNull(repositorio);
		this.processoRepositorio = Objects.requireNonNull(processoRepositorio);
		this.materiaRepositorio = Objects.requireNonNull(materiaRepositorio);
		this.historicoRepositorio = Objects.requireNonNull(historicoRepositorio);
		this.horasMonitoria = Objects.requireNonNull(horasMonitoria);
		this.relogio = Objects.requireNonNull(relogio);
	}

	public LocalDate hoje() {
		return LocalDate.now(relogio);
	}

	private boolean possui(Autorizacao autorizacao) {
		return getSegurancaServico().possuiAutorizacao(autorizacao.name());
	}

	/** O e-mail de quem está logado. */
	public Email usuario() {
		return new Email(getSegurancaServico().getUsuario());
	}

	/** F02, RN001: o coordenador ou o professor que leciona a matéria do processo. */
	public boolean gerencia(ProcessoSeletivo processo) {
		Objects.requireNonNull(processo);
		if (possui(Autorizacao.COORDENADOR)) {
			return true;
		}
		var materia = processo.getMateria();
		return possui(Autorizacao.PROFESSOR) && materiaRepositorio.existePorIdentificador(materia)
				&& materiaRepositorio.buscarPorIdentificador(materia).lecionadaPor(usuario());
	}

	/**
	 * Só o aluno se inscreve (RN008). A inscrição é vista pelo aluno dono e por quem gerencia o processo
	 * (RN013), e só o aluno dono a cancela (RN014).
	 */
	@Override
	public InscricaoAutorizacoes criarAutorizacoes(Optional<InscricaoIdentificador> identificador) {
		Objects.requireNonNull(identificador);
		var aluno = possui(Autorizacao.ALUNO);
		var inscricao = identificador.filter(repositorio::existePorIdentificador)
				.map(repositorio::buscarPorIdentificador);
		if (inscricao.isEmpty()) {
			// Sem inscrição: vale o papel; a existência é conferida depois, com a mensagem própria.
			var logado = aluno || possui(Autorizacao.PROFESSOR) || possui(Autorizacao.COORDENADOR);
			return new InscricaoAutorizacoes(identificador.isEmpty() ? aluno : logado, aluno, false);
		}
		var proprio = aluno && inscricao.get().getAluno().equals(usuario());
		var gerencia = processoRepositorio.existePorIdentificador(inscricao.get().getProcesso())
				&& gerencia(processoRepositorio.buscarPorIdentificador(inscricao.get().getProcesso()));
		return new InscricaoAutorizacoes(proprio || gerencia, aluno, proprio);
	}

	private static int ordem(Semestre semestre) {
		return semestre.getAno() * 10 + semestre.getNumero();
	}

	/** O semestre do processo ainda não terminou: é o atual ou um seguinte. */
	private boolean vale(ProcessoSeletivo processo) {
		return ordem(processo.getSemestre()) >= ordem(Semestre.de(hoje()));
	}

	private ProcessoSeletivo processo(Inscricao inscricao) {
		return processoRepositorio.buscarPorIdentificador(inscricao.getProcesso());
	}

	/**
	 * RN009: a inscrição ativa aguarda avaliação num processo que não foi cancelado, ou foi aprovada num
	 * processo do semestre atual ou de um seguinte.
	 */
	public boolean isAtiva(Inscricao inscricao) {
		Objects.requireNonNull(inscricao);
		if (inscricao.isAguardandoAvaliacao()) {
			return !processo(inscricao).isCancelado();
		}
		return inscricao.isAprovada() && vale(processo(inscricao));
	}

	/** RN008: aprovado num processo da matéria, do semestre atual ou de um seguinte. */
	private boolean monitorAtivo(Email aluno, MateriaIdentificador materia) {
		return repositorio.doAluno(aluno).stream().filter(Inscricao::isAprovada).map(this::processo)
				.anyMatch(processo -> processo.getMateria().equals(materia) && vale(processo));
	}

	/**
	 * RN001, RN008 e RN009: o primeiro motivo que impede quem está logado de se inscrever no processo,
	 * ou vazio se ele pode se inscrever. A página do formulário mostra esse motivo antes do envio.
	 */
	public Optional<String> impedimento(ProcessoSeletivo processo) {
		Objects.requireNonNull(processo);
		var identificador = processo.getIdentificador().orElseThrow();
		if (processo.situacao(hoje()) != SituacaoProcesso.INSCRICOES_ABERTAS) {
			return Optional.of(INSCRICOES_FECHADAS);
		}
		if (!processo.getFormulario().isMontado()) {
			return Optional.of(Inscricao.FORMULARIO_NAO_MONTADO);
		}
		var aluno = usuario();
		var semestre = Semestre.de(hoje());
		if (!historicoRepositorio.existePorIdentificador(aluno)) {
			return Optional.of(SEM_HISTORICO);
		}
		var historico = historicoRepositorio.buscarPorIdentificador(aluno);
		if (!historico.valeNoSemestre(semestre)) {
			return Optional.of(SEM_HISTORICO);
		}
		var codigo = materiaRepositorio.buscarPorIdentificador(processo.getMateria()).getCodigo();
		var media = historico.mediaNaDisciplina(codigo);
		if (media.isEmpty()) {
			return Optional.of(SEM_DISCIPLINA_MODELO.formatted(codigo));
		}
		var minima = processo.getNotaMinima();
		if (minima.isPresent() && media.get().compareTo(minima.get()) < 0) {
			return Optional.of(MEDIA_ABAIXO_MODELO.formatted(media.get().toPlainString(), minima.get().toPlainString()));
		}
		if (monitorAtivo(aluno, processo.getMateria())) {
			return Optional.of(JA_MONITOR);
		}
		var nesteProcesso = repositorio.doAlunoNoProcesso(identificador, aluno);
		if (nesteProcesso.filter(Inscricao::isCandidato).isPresent()) {
			return Optional.of(JA_INSCRITO);
		}
		return repositorio.doAluno(aluno).stream()
				.filter(inscricao -> !inscricao.getProcesso().equals(identificador)).filter(this::isAtiva)
				.findFirst().map(ativa -> OUTRA_INSCRICAO_ATIVA_MODELO.formatted(processo(ativa).getTitulo()));
	}

	/**
	 * RN008 a RN012: inscreve quem está logado respondendo à versão do formulário que ele viu. Se ele já
	 * tinha cancelado a inscrição neste processo, ela é reaberta com as respostas novas (RN014). A
	 * inscrição guarda as horas que a monitoria vale hoje (F08, RN004).
	 */
	public Inscricao inscrever(ProcessoSeletivoIdentificador processoIdentificador, int versaoFormulario,
			List<RespostaFormulario> respostas, List<ArquivoResposta> arquivos) {
		Objects.requireNonNull(processoIdentificador);
		Objects.requireNonNull(respostas);
		Objects.requireNonNull(arquivos);
		validarAutorizacao(Optional.empty(), InscricaoAutorizacoes::getInscrever);
		validarExistencia(processoRepositorio::existePorIdentificador, processoIdentificador,
				PROCESSO_INEXISTENTE_MODELO);
		var processo = processoRepositorio.buscarPorIdentificador(processoIdentificador);
		impedimento(processo).ifPresent(motivo -> {
			throw new IllegalStateException(motivo);
		});
		// RN012
		Validate.validState(processo.getFormulario().getVersao() == versaoFormulario, FORMULARIO_ALTERADO);

		var agora = LocalDateTime.now(relogio);
		var aluno = usuario();
		var horas = horasMonitoria.vigentes();
		var cancelada = repositorio.doAlunoNoProcesso(processoIdentificador, aluno);
		Inscricao inscricao;
		if (cancelada.isPresent()) {
			inscricao = cancelada.get().reabrir(processo.getFormulario(), respostas, arquivos, agora, horas);
			repositorio.alterar(inscricao);
		} else {
			inscricao = repositorio.incluir(Inscricao.nova(processoIdentificador, aluno, processo.getFormulario(),
					respostas, arquivos, agora, horas));
		}
		repositorio.guardarArquivos(inscricao.getIdentificador().orElseThrow(), arquivos);
		return inscricao;
	}

	/** RN014: o aluno cancela a própria inscrição, antes do resultado e com o processo em andamento. */
	public void cancelar(InscricaoIdentificador identificador) {
		Objects.requireNonNull(identificador);
		validarAutorizacao(Optional.of(identificador), InscricaoAutorizacoes::getCancelar);
		validarExistencia(identificador);
		var inscricao = repositorio.buscarPorIdentificador(identificador);
		Validate.validState(!processo(inscricao).situacao(hoje()).isEncerrado(), PROCESSO_ENCERRADO);
		repositorio.alterar(inscricao.cancelar());
	}

	/** RN011: o PDF de uma resposta, para quem pode ver a inscrição (RN013). */
	public ArquivoResposta arquivo(InscricaoIdentificador identificador, int pergunta) {
		Objects.requireNonNull(identificador);
		buscar(identificador);
		return repositorio.buscarArquivo(identificador, pergunta)
				.orElseThrow(() -> new IllegalArgumentException("A pergunta %d não tem arquivo".formatted(pergunta)));
	}
}
