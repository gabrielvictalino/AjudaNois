package br.com.ajudanois.ajudanois.aplicacao.selecao.inscricao;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;

import br.com.ajudanois.ajudanois.aplicacao.selecao.inscricao.spi.IInscricaoAplicacaoRepositorio;
import br.com.ajudanois.ajudanois.aplicacao.selecao.processoseletivo.PerguntaNumerada;
import br.com.ajudanois.ajudanois.aplicacao.selecao.processoseletivo.spi.IProcessoSeletivoAplicacaoRepositorio;
import br.com.ajudanois.ajudanois.dominio.administrativo.materia.spi.IMateriaRepositorio;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.SalaIdentificador;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.spi.ISalaRepositorio;
import br.com.ajudanois.ajudanois.dominio.selecao.historico.HistoricoAcademico;
import br.com.ajudanois.ajudanois.dominio.selecao.historico.Semestre;
import br.com.ajudanois.ajudanois.dominio.selecao.historico.spi.IHistoricoAcademicoRepositorio;
import br.com.ajudanois.ajudanois.dominio.selecao.inscricao.ArquivoResposta;
import br.com.ajudanois.ajudanois.dominio.selecao.inscricao.Inscricao;
import br.com.ajudanois.ajudanois.dominio.selecao.inscricao.InscricaoAutorizacoes;
import br.com.ajudanois.ajudanois.dominio.selecao.inscricao.InscricaoIdentificador;
import br.com.ajudanois.ajudanois.dominio.selecao.inscricao.InscricaoServico;
import br.com.ajudanois.ajudanois.dominio.selecao.inscricao.spi.IInscricaoRepositorio;
import br.com.ajudanois.ajudanois.dominio.selecao.processoseletivo.Formulario;
import br.com.ajudanois.ajudanois.dominio.selecao.processoseletivo.ProcessoSeletivo;
import br.com.ajudanois.ajudanois.dominio.selecao.processoseletivo.ProcessoSeletivoIdentificador;
import br.com.ajudanois.ajudanois.dominio.selecao.processoseletivo.ProcessoSeletivoServico;
import dev.sauloaraujo.d5.framework.aplicacao.IConsultaResultado;
import dev.sauloaraujo.d5.framework.aplicacao.impl.AgregadoAplicacaoServicoAbstrato;
import dev.sauloaraujo.d5.framework.dominio.spi.NaoAutorizadoExcecao;

/** Consultas da inscrição (F03) para as telas do aluno: processos, formulário e minha inscrição. */
public final class InscricaoAplicacaoServico extends
		AgregadoAplicacaoServicoAbstrato<InscricaoIdentificador, Inscricao, InscricaoAutorizacoes, InscricaoProjecao, InscricaoConsulta> {
	private final InscricaoServico servico;
	private final ProcessoSeletivoServico processoServico;
	private final IInscricaoRepositorio repositorio;
	private final IProcessoSeletivoAplicacaoRepositorio processoAplicacaoRepositorio;
	private final IMateriaRepositorio materiaRepositorio;
	private final ISalaRepositorio salaRepositorio;
	private final IHistoricoAcademicoRepositorio historicoRepositorio;

	public InscricaoAplicacaoServico(IInscricaoAplicacaoRepositorio aplicacaoRepositorio, InscricaoServico servico,
			ProcessoSeletivoServico processoServico, IInscricaoRepositorio repositorio,
			IProcessoSeletivoAplicacaoRepositorio processoAplicacaoRepositorio, IMateriaRepositorio materiaRepositorio,
			ISalaRepositorio salaRepositorio, IHistoricoAcademicoRepositorio historicoRepositorio) {
		super(aplicacaoRepositorio, servico);
		this.servico = Objects.requireNonNull(servico);
		this.processoServico = Objects.requireNonNull(processoServico);
		this.repositorio = Objects.requireNonNull(repositorio);
		this.processoAplicacaoRepositorio = Objects.requireNonNull(processoAplicacaoRepositorio);
		this.materiaRepositorio = Objects.requireNonNull(materiaRepositorio);
		this.salaRepositorio = Objects.requireNonNull(salaRepositorio);
		this.historicoRepositorio = Objects.requireNonNull(historicoRepositorio);
	}

	private InscricaoAutorizacoes autorizacoes() {
		return servico.criarAutorizacoes(Optional.empty());
	}

	/** RN013: cada aluno pesquisa só as próprias inscrições. */
	@Override
	public IConsultaResultado<InscricaoProjecao> pesquisar(InscricaoConsulta consulta) {
		Objects.requireNonNull(consulta);
		return super.pesquisar(consulta.comAluno(servico.usuario().toString()));
	}

	/** A inscrição do aluno logado no processo, como ele a vê (RN013). */
	public Optional<MinhaInscricao> minhaInscricao(ProcessoSeletivo processo) {
		Objects.requireNonNull(processo);
		if (!autorizacoes().getInscrever()) {
			return Optional.empty();
		}
		var situacao = processo.situacao(servico.hoje());
		return repositorio.doAlunoNoProcesso(processo.getIdentificador().orElseThrow(), servico.usuario())
				.map(inscricao -> new MinhaInscricao(inscricao.getIdentificador().orElseThrow(),
						SituacaoParaAluno.de(inscricao.getSituacao(), situacao), servico.isAtiva(inscricao)));
	}

	private ProcessoDoAluno processoDoAluno(ProcessoSeletivo processo) {
		var materia = materiaRepositorio.buscarPorIdentificador(processo.getMateria());
		return new ProcessoDoAluno(processo.getIdentificador().orElseThrow(), processo.getTitulo(),
				materia.getCodigo().toString(), materia.getNome(), processo.getSemestre().toString(),
				processo.getVagas(), processo.getInscricoes().getInicio(), processo.getInscricoes().getFim(),
				processo.getNotaMinima(), processo.situacao(servico.hoje()), minhaInscricao(processo));
	}

	private static boolean contem(ProcessoDoAluno processo, String termo) {
		var procurado = termo.strip().toLowerCase(Locale.ROOT);
		return procurado.isEmpty() || processo.titulo().toLowerCase(Locale.ROOT).contains(procurado)
				|| processo.materiaNome().toLowerCase(Locale.ROOT).contains(procurado)
				|| processo.materiaCodigo().contains(procurado);
	}

	/**
	 * RN007: os processos com inscrições abertas e aqueles em que o aluno se inscreveu, buscados por
	 * título ou matéria. Primeiro os abertos, pelo fim das inscrições; depois os demais.
	 */
	public List<ProcessoDoAluno> processos(Optional<String> termo) {
		Objects.requireNonNull(termo);
		if (!autorizacoes().getInscrever()) {
			throw new NaoAutorizadoExcecao("Ação não autorizada");
		}
		var processos = new LinkedHashMap<ProcessoSeletivoIdentificador, ProcessoSeletivo>();
		for (var aberto : processoAplicacaoRepositorio.abertos(servico.hoje())) {
			processos.put(aberto.getIdentificador(), processoServico.buscar(aberto.getIdentificador()));
		}
		for (var inscricao : repositorio.doAluno(servico.usuario())) {
			processos.computeIfAbsent(inscricao.getProcesso(), processoServico::buscar);
		}
		return processos.values().stream().map(this::processoDoAluno)
				.filter(processo -> termo.map(texto -> contem(processo, texto)).orElse(true)).toList();
	}

	private static List<PerguntaNumerada> perguntas(Formulario formulario) {
		var lista = new ArrayList<PerguntaNumerada>();
		for (var iterador = formulario.iterator(); iterador.hasNext();) {
			var pergunta = iterador.next();
			lista.add(new PerguntaNumerada(iterador.getNumero(), pergunta.getEnunciado(), pergunta.getTipo(),
					pergunta.isObrigatoria(), pergunta.getOpcoes()));
		}
		return lista;
	}

	/** Página do formulário de inscrição, com os requisitos do aluno (RN001, RN008 a RN012). */
	public FormularioInscricao formulario(ProcessoSeletivoIdentificador identificador) {
		Objects.requireNonNull(identificador);
		if (!autorizacoes().getInscrever()) {
			throw new NaoAutorizadoExcecao("Ação não autorizada");
		}
		var processo = processoServico.buscar(identificador);
		var materia = materiaRepositorio.buscarPorIdentificador(processo.getMateria());
		var aluno = servico.usuario();
		var historico = historicoRepositorio.existePorIdentificador(aluno)
				? Optional.of(historicoRepositorio.buscarPorIdentificador(aluno))
				: Optional.<HistoricoAcademico>empty();
		var semestre = Semestre.de(servico.hoje());
		var valido = historico.map(atual -> atual.valeNoSemestre(semestre)).orElse(false);
		var media = historico.filter(atual -> atual.valeNoSemestre(semestre))
				.flatMap(atual -> atual.mediaNaDisciplina(materia.getCodigo()));
		return new FormularioInscricao(identificador, processo.getTitulo(), materia.getCodigo().toString(),
				materia.getNome(), processo.getSemestre().toString(), processo.getInscricoes().getInicio(),
				processo.getInscricoes().getFim(), processo.situacao(servico.hoje()), processo.getNotaMinima(),
				processo.getDescricao(), processo.getFormulario().getVersao(), perguntas(processo.getFormulario()),
				valido, media, servico.impedimento(processo), ArquivoResposta.TAMANHO_MAXIMO);
	}

	private String nomeSala(SalaIdentificador identificador) {
		return salaRepositorio.existePorIdentificador(identificador)
				? salaRepositorio.buscarPorIdentificador(identificador).getNome()
				: identificador.toString();
	}

	/** RN013: as respostas ao lado das perguntas, a situação e as salas; só para o aluno dono e a gestão. */
	public InscricaoDetalhes visualizar(InscricaoIdentificador identificador) {
		Objects.requireNonNull(identificador);
		var inscricao = servico.buscar(identificador);
		var processo = processoServico.buscar(inscricao.getProcesso());
		var materia = materiaRepositorio.buscarPorIdentificador(processo.getMateria());
		var situacaoProcesso = processo.situacao(servico.hoje());
		var respostas = new ArrayList<RespostaInscricao>();
		for (var iterador = processo.getFormulario().iterator(); iterador.hasNext();) {
			var pergunta = iterador.next();
			var numero = iterador.getNumero();
			var valores = inscricao.getRespostas().stream().filter(resposta -> resposta.getPergunta() == numero)
					.flatMap(resposta -> resposta.getValores().stream()).toList();
			respostas.add(new RespostaInscricao(numero, pergunta.getEnunciado(), pergunta.getTipo(), valores));
		}
		var autorizacoes = servico.criarAutorizacoes(Optional.of(identificador));
		var cancelavel = autorizacoes.getCancelar() && inscricao.isAguardandoAvaliacao()
				&& !situacaoProcesso.isEncerrado();
		return new InscricaoDetalhes(identificador, inscricao.getProcesso(), processo.getTitulo(),
				materia.getCodigo().toString(), materia.getNome(), processo.getSemestre().toString(), situacaoProcesso,
				inscricao.getInscritaEm(), SituacaoParaAluno.de(inscricao.getSituacao(), situacaoProcesso),
				inscricao.getVersaoFormulario(), respostas,
				inscricao.getSalasAlocadas().stream().map(this::nomeSala).toList(), cancelavel, autorizacoes);
	}
}
