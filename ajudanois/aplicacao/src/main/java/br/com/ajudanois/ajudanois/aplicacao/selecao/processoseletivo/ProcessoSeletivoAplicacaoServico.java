package br.com.ajudanois.ajudanois.aplicacao.selecao.processoseletivo;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

import br.com.ajudanois.ajudanois.aplicacao.administrativo.sala.Pessoa;
import br.com.ajudanois.ajudanois.aplicacao.selecao.inscricao.InscricaoAplicacaoServico;
import br.com.ajudanois.ajudanois.aplicacao.selecao.processoseletivo.spi.IProcessoSeletivoAplicacaoRepositorio;
import br.com.ajudanois.ajudanois.dominio.Autorizacao;
import br.com.ajudanois.ajudanois.dominio.Email;
import br.com.ajudanois.ajudanois.dominio.administrativo.materia.spi.IMateriaRepositorio;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.Sala;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.SalaIdentificador;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.SituacaoSala;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.spi.ISalaRepositorio;
import br.com.ajudanois.ajudanois.dominio.selecao.historico.Semestre;
import br.com.ajudanois.ajudanois.dominio.selecao.historico.spi.IHistoricoAcademicoRepositorio;
import br.com.ajudanois.ajudanois.dominio.selecao.inscricao.Inscricao;
import br.com.ajudanois.ajudanois.dominio.selecao.inscricao.InscricaoIdentificador;
import br.com.ajudanois.ajudanois.dominio.selecao.inscricao.SituacaoInscricao;
import br.com.ajudanois.ajudanois.dominio.selecao.inscricao.spi.IInscricaoRepositorio;
import br.com.ajudanois.ajudanois.dominio.selecao.processoseletivo.Formulario;
import br.com.ajudanois.ajudanois.dominio.selecao.processoseletivo.ProcessoSeletivo;
import br.com.ajudanois.ajudanois.dominio.selecao.processoseletivo.ProcessoSeletivoAutorizacoes;
import br.com.ajudanois.ajudanois.dominio.selecao.processoseletivo.ProcessoSeletivoIdentificador;
import br.com.ajudanois.ajudanois.dominio.selecao.processoseletivo.ProcessoSeletivoServico;
import dev.sauloaraujo.d5.framework.aplicacao.IConsultaResultado;
import dev.sauloaraujo.d5.framework.aplicacao.impl.AgregadoAplicacaoServicoAbstrato;
import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;

/** Consultas da F02 para as telas: lista, página do processo, formulário, candidatos e avaliação. */
public final class ProcessoSeletivoAplicacaoServico extends
		AgregadoAplicacaoServicoAbstrato<ProcessoSeletivoIdentificador, ProcessoSeletivo, ProcessoSeletivoAutorizacoes, ProcessoSeletivoProjecao, ProcessoSeletivoConsulta> {
	private final IProcessoSeletivoAplicacaoRepositorio repositorio;
	private final ProcessoSeletivoServico servico;
	private final IInscricaoRepositorio inscricaoRepositorio;
	private final IMateriaRepositorio materiaRepositorio;
	private final ISalaRepositorio salaRepositorio;
	private final IHistoricoAcademicoRepositorio historicoRepositorio;
	private final ISegurancaServico segurancaServico;
	private final InscricaoAplicacaoServico inscricaoAplicacaoServico;

	public ProcessoSeletivoAplicacaoServico(IProcessoSeletivoAplicacaoRepositorio repositorio,
			ProcessoSeletivoServico servico, IInscricaoRepositorio inscricaoRepositorio,
			IMateriaRepositorio materiaRepositorio, ISalaRepositorio salaRepositorio,
			IHistoricoAcademicoRepositorio historicoRepositorio, ISegurancaServico segurancaServico,
			InscricaoAplicacaoServico inscricaoAplicacaoServico) {
		super(repositorio, servico);
		this.repositorio = Objects.requireNonNull(repositorio);
		this.servico = Objects.requireNonNull(servico);
		this.inscricaoRepositorio = Objects.requireNonNull(inscricaoRepositorio);
		this.materiaRepositorio = Objects.requireNonNull(materiaRepositorio);
		this.salaRepositorio = Objects.requireNonNull(salaRepositorio);
		this.historicoRepositorio = Objects.requireNonNull(historicoRepositorio);
		this.segurancaServico = Objects.requireNonNull(segurancaServico);
		this.inscricaoAplicacaoServico = Objects.requireNonNull(inscricaoAplicacaoServico);
	}

	private boolean coordenador() {
		return segurancaServico.possuiAutorizacao(Autorizacao.COORDENADOR.name());
	}

	private boolean professor() {
		return segurancaServico.possuiAutorizacao(Autorizacao.PROFESSOR.name());
	}

	/** RN001 e RN016: o coordenador vê todos; o professor, os das matérias que leciona; o aluno, nenhum. */
	@Override
	public IConsultaResultado<ProcessoSeletivoProjecao> pesquisar(ProcessoSeletivoConsulta consulta) {
		Objects.requireNonNull(consulta);
		Optional<String> professor;
		if (coordenador()) {
			professor = Optional.empty();
		} else if (professor()) {
			professor = Optional.of(segurancaServico.getUsuario());
		} else {
			// Ninguém leciona com este e-mail impossível: o aluno não vê a lista.
			professor = Optional.of(" ");
		}
		return super.pesquisar(consulta.comProfessor(professor));
	}

	/** F03, RN007: processos com inscrições abertas hoje, para qualquer pessoa logada. */
	public List<ProcessoSeletivoProjecao> abertos() {
		return repositorio.abertos(servico.hoje());
	}

	private Map<String, String> nomes(Collection<Email> emails) {
		return repositorio.nomes(emails.stream().map(Email::toString).toList());
	}

	private static Pessoa pessoa(Email email, Map<String, String> nomes) {
		return new Pessoa(email.toString(), nomes.getOrDefault(email.toString(), email.toString()));
	}

	private static SalaDoProcesso sala(Sala sala) {
		return new SalaDoProcesso(sala.getIdentificador().orElseThrow(), sala.getNome(), sala.getMonitores().size(),
				sala.getMaximoMonitores(), sala.getSituacao() == SituacaoSala.ATIVA);
	}

	private List<SalaDoProcesso> salas(ProcessoSeletivo processo) {
		return processo.getSalas().stream().filter(salaRepositorio::existePorIdentificador)
				.map(salaRepositorio::buscarPorIdentificador).map(ProcessoSeletivoAplicacaoServico::sala).toList();
	}

	private String nomeSala(SalaIdentificador identificador) {
		return salaRepositorio.existePorIdentificador(identificador)
				? salaRepositorio.buscarPorIdentificador(identificador).getNome()
				: identificador.toString();
	}

	/** Perguntas numeradas, percorridas pelo iterador do formulário (padrão Iterator). */
	private static List<PerguntaNumerada> perguntas(Formulario formulario) {
		var lista = new ArrayList<PerguntaNumerada>();
		for (var iterador = formulario.iterator(); iterador.hasNext();) {
			var pergunta = iterador.next();
			lista.add(new PerguntaNumerada(iterador.getNumero(), pergunta.getEnunciado(), pergunta.getTipo(),
					pergunta.isObrigatoria(), pergunta.getOpcoes()));
		}
		return lista;
	}

	/**
	 * Página do processo: quem o gerencia (RN001) e o aluno, quando as inscrições estão abertas ou ele
	 * se inscreveu (F03, RN007), que vê também a própria inscrição.
	 */
	public ProcessoSeletivoDetalhes visualizar(ProcessoSeletivoIdentificador identificador) {
		Objects.requireNonNull(identificador);
		var processo = servico.buscar(identificador);
		var materia = materiaRepositorio.buscarPorIdentificador(processo.getMateria());
		var candidatos = inscricaoRepositorio.candidatosDoProcesso(identificador);
		var aprovados = candidatos.stream().filter(i -> i.getSituacao() == SituacaoInscricao.APROVADA).count();
		var aguardando = candidatos.stream().filter(Inscricao::isAguardandoAvaliacao).count();
		var nomes = nomes(List.of(processo.getResponsavel()));
		return new ProcessoSeletivoDetalhes(identificador, processo.getTitulo(), processo.getMateria(),
				materia.getCodigo().toString(), materia.getNome(), processo.getSemestre().toString(),
				processo.getVagas(), processo.getInscricoes().getInicio(), processo.getInscricoes().getFim(),
				salas(processo), processo.getNotaMinima(), processo.getDescricao(),
				pessoa(processo.getResponsavel(), nomes), processo.situacao(servico.hoje()),
				processo.getFormulario().getVersao(), perguntas(processo.getFormulario()), candidatos.size(), aprovados,
				aguardando, inscricaoAplicacaoServico.minhaInscricao(processo),
				servico.criarAutorizacoes(Optional.of(identificador)));
	}

	/** Página de montagem do formulário (RN007 a RN009). */
	public FormularioDetalhes formulario(ProcessoSeletivoIdentificador identificador) {
		Objects.requireNonNull(identificador);
		var processo = servico.buscar(identificador);
		return new FormularioDetalhes(identificador, processo.getTitulo(), processo.situacao(servico.hoje()),
				processo.getFormulario().getVersao(), perguntas(processo.getFormulario()),
				inscricaoRepositorio.existeCandidatoDoProcesso(identificador),
				servico.criarAutorizacoes(Optional.of(identificador)));
	}

	/** Candidatos do processo; os reprovados formam a lista de espera (RN014). */
	public InscricoesDetalhes inscricoes(ProcessoSeletivoIdentificador identificador) {
		Objects.requireNonNull(identificador);
		var processo = servico.buscar(identificador);
		var candidatos = inscricaoRepositorio.candidatosDoProcesso(identificador);
		var nomes = nomes(candidatos.stream().map(Inscricao::getAluno).toList());
		var linhas = candidatos.stream()
				.map(inscricao -> new CandidatoResumo(inscricao.getIdentificador().orElseThrow(),
						pessoa(inscricao.getAluno(), nomes), historicoRepositorio.buscarMatricula(inscricao.getAluno()),
						inscricao.getInscritaEm(), inscricao.getSituacao(),
						inscricao.getSalasAlocadas().stream().map(this::nomeSala).toList()))
				.toList();
		var aprovados = candidatos.stream().filter(i -> i.getSituacao() == SituacaoInscricao.APROVADA).count();
		return new InscricoesDetalhes(identificador, processo.getTitulo(), processo.situacao(servico.hoje()),
				processo.getVagas(), aprovados, linhas, servico.criarAutorizacoes(Optional.of(identificador)));
	}

	/** Avaliação do candidato: respostas, histórico e salas do processo (RN010 a RN013). */
	public CandidatoDetalhes avaliacao(ProcessoSeletivoIdentificador identificador, InscricaoIdentificador inscricao) {
		Objects.requireNonNull(identificador);
		Objects.requireNonNull(inscricao);
		var processo = servico.buscar(identificador);
		var candidato = inscricaoRepositorio.buscarPorIdentificador(inscricao);
		if (!candidato.getProcesso().equals(identificador)) {
			throw new IllegalArgumentException(ProcessoSeletivoServico.INSCRICAO_DE_OUTRO_PROCESSO);
		}
		var respostas = new ArrayList<RespostaDetalhe>();
		for (var iterador = processo.getFormulario().iterator(); iterador.hasNext();) {
			var pergunta = iterador.next();
			var numero = iterador.getNumero();
			var valores = candidato.getRespostas().stream().filter(resposta -> resposta.getPergunta() == numero)
					.flatMap(resposta -> resposta.getValores().stream()).toList();
			respostas.add(new RespostaDetalhe(numero, pergunta.getEnunciado(), pergunta.getTipo(), valores));
		}

		var materia = materiaRepositorio.buscarPorIdentificador(processo.getMateria());
		var semestreAtual = Semestre.de(servico.hoje());
		Optional<HistoricoDetalhe> historico = Optional.empty();
		if (historicoRepositorio.existePorIdentificador(candidato.getAluno())) {
			var atual = historicoRepositorio.buscarPorIdentificador(candidato.getAluno());
			historico = atual.getConfirmado().map(envio -> new HistoricoDetalhe(envio.getSemestre().toString(),
					envio.getEnviadoEm(), atual.valeNoSemestre(semestreAtual),
					atual.mediaNaDisciplina(materia.getCodigo()),
					envio.getDisciplinas().stream().map(disciplina -> new DisciplinaDetalhe(
							disciplina.getCodigo().toString(), disciplina.getNome(), disciplina.getMedia())).toList()));
		}

		var aprovados = inscricaoRepositorio.candidatosDoProcesso(identificador).stream()
				.filter(i -> i.getSituacao() == SituacaoInscricao.APROVADA).count();
		var nomes = nomes(List.of(candidato.getAluno()));
		return new CandidatoDetalhes(identificador, processo.getTitulo(), processo.situacao(servico.hoje()),
				processo.getVagas(), aprovados, inscricao, pessoa(candidato.getAluno(), nomes),
				historicoRepositorio.buscarMatricula(candidato.getAluno()), candidato.getInscritaEm(),
				candidato.getSituacao(), candidato.getVersaoFormulario(), respostas, historico, salas(processo),
				candidato.getSalasAlocadas().stream().map(this::nomeSala).toList(),
				servico.criarAutorizacoes(Optional.of(identificador)));
	}

	/**
	 * Matérias e salas que quem está logado pode escolher (RN001, RN006): para o coordenador, todas as
	 * matérias ativas e as salas ativas delas; para o professor, as que leciona e as salas de que participa.
	 */
	public List<MateriaComSalas> opcoes() {
		var coordenador = coordenador();
		var eu = new Email(segurancaServico.getUsuario());
		var salas = repositorio.salasAtivas();
		var materias = new ArrayList<MateriaComSalas>();
		var vistas = new HashSet<String>();
		for (var materia : repositorio.materiasAtivas()) {
			if (!coordenador && !materia.lecionadaPor(eu)) {
				continue;
			}
			var identificador = materia.getIdentificador().orElseThrow();
			if (!vistas.add(identificador.toString())) {
				continue;
			}
			var daMateria = salas.stream().filter(sala -> sala.getMateria().equals(identificador))
					.filter(sala -> coordenador || sala.ehProfessor(eu)).map(ProcessoSeletivoAplicacaoServico::sala)
					.toList();
			materias.add(new MateriaComSalas(identificador, materia.getCodigo().toString(), materia.getNome(),
					daMateria));
		}
		return materias;
	}
}
