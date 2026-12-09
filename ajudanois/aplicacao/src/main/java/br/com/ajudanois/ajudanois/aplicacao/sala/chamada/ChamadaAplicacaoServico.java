package br.com.ajudanois.ajudanois.aplicacao.sala.chamada;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

import br.com.ajudanois.ajudanois.aplicacao.administrativo.sala.Pessoa;
import br.com.ajudanois.ajudanois.aplicacao.administrativo.sala.spi.ISalaAplicacaoRepositorio;
import br.com.ajudanois.ajudanois.aplicacao.sala.chamada.spi.IChamadaAplicacaoRepositorio;
import br.com.ajudanois.ajudanois.dominio.Email;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.Sala;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.SalaIdentificador;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.spi.ISalaRepositorio;
import br.com.ajudanois.ajudanois.dominio.sala.chamada.Chamada;
import br.com.ajudanois.ajudanois.dominio.sala.chamada.ChamadaAutorizacoes;
import br.com.ajudanois.ajudanois.dominio.sala.chamada.ChamadaIdentificador;
import br.com.ajudanois.ajudanois.dominio.sala.chamada.ChamadaServico;
import br.com.ajudanois.ajudanois.dominio.sala.chamada.CodigoPresenca;
import br.com.ajudanois.ajudanois.dominio.sala.chamada.SituacaoChamada;
import br.com.ajudanois.ajudanois.dominio.sala.chamada.spi.IChamadaRepositorio;
import dev.sauloaraujo.d5.framework.aplicacao.IConsultaResultado;
import dev.sauloaraujo.d5.framework.aplicacao.impl.AgregadoAplicacaoServicoAbstrato;
import dev.sauloaraujo.d5.framework.dominio.AgregadoInexistenteExcecao;
import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;
import dev.sauloaraujo.d5.framework.dominio.spi.NaoAutorizadoExcecao;

/**
 * Consultas da F11 para as telas: as chamadas da sala e o resumo de presença para quem gerencia
 * (RN011), a página do link de presença (RN004) e o painel do aluno (RN009).
 */
public final class ChamadaAplicacaoServico extends AgregadoAplicacaoServicoAbstrato<ChamadaIdentificador, Chamada,
		ChamadaAutorizacoes, ChamadaProjecao, ChamadaConsulta> {
	public static final String SALA_OBRIGATORIA = "Informe a sala";
	public static final String NAO_AUTORIZADO = "Ação não autorizada";

	private final IChamadaAplicacaoRepositorio repositorio;
	private final ChamadaServico servico;
	private final IChamadaRepositorio chamadaRepositorio;
	private final ISalaRepositorio salaRepositorio;
	private final ISalaAplicacaoRepositorio salaAplicacaoRepositorio;
	private final ISegurancaServico segurancaServico;

	public ChamadaAplicacaoServico(IChamadaAplicacaoRepositorio repositorio, ChamadaServico servico,
			IChamadaRepositorio chamadaRepositorio, ISalaRepositorio salaRepositorio,
			ISalaAplicacaoRepositorio salaAplicacaoRepositorio, ISegurancaServico segurancaServico) {
		super(repositorio, servico);
		this.repositorio = Objects.requireNonNull(repositorio);
		this.servico = Objects.requireNonNull(servico);
		this.chamadaRepositorio = Objects.requireNonNull(chamadaRepositorio);
		this.salaRepositorio = Objects.requireNonNull(salaRepositorio);
		this.salaAplicacaoRepositorio = Objects.requireNonNull(salaAplicacaoRepositorio);
		this.segurancaServico = Objects.requireNonNull(segurancaServico);
	}

	private Email eu() {
		return new Email(segurancaServico.getUsuario());
	}

	private Sala sala(SalaIdentificador identificador) {
		if (!salaRepositorio.existePorIdentificador(identificador)) {
			throw new AgregadoInexistenteExcecao(ChamadaServico.SALA_INEXISTENTE_MODELO.formatted(identificador));
		}
		return salaRepositorio.buscarPorIdentificador(identificador);
	}

	/** RN001 e RN011: só quem gerencia a sala vê as chamadas e o resumo dela. */
	private Sala salaGerenciada(SalaIdentificador identificador) {
		var sala = sala(identificador);
		if (!servico.gerencia(sala)) {
			throw new NaoAutorizadoExcecao(NAO_AUTORIZADO);
		}
		return sala;
	}

	private Map<String, String> nomes(Collection<Email> emails) {
		return salaAplicacaoRepositorio.nomes(emails.stream().map(Email::toString).toList());
	}

	private static Pessoa pessoa(Email email, Map<String, String> nomes) {
		return new Pessoa(email.toString(), nomes.getOrDefault(email.toString(), email.toString()));
	}

	/**
	 * Chamadas da sala (RN011), só para quem gerencia a sala. A autorização {@code buscar} sem chamada
	 * é a do painel do aluno, por isso a pesquisa confere a sala em vez dela.
	 */
	@Override
	public IConsultaResultado<ChamadaProjecao> pesquisar(ChamadaConsulta consulta) {
		Objects.requireNonNull(consulta);
		var sala = consulta.getSala().filter(texto -> !texto.isBlank())
				.orElseThrow(() -> new IllegalArgumentException(SALA_OBRIGATORIA));
		salaGerenciada(new SalaIdentificador(sala));
		return repositorio.pesquisar(consulta);
	}

	/** Página de abertura: a sala, se aceita chamadas e a chamada de hoje (RN001, RN002 e RN012). */
	public AberturaChamada abertura(SalaIdentificador identificador) {
		Objects.requireNonNull(identificador);
		var sala = salaGerenciada(identificador);
		var hoje = servico.agora().toLocalDate();
		var deHoje = chamadaRepositorio.listarPorSala(identificador).stream()
				.filter(chamada -> chamada.getDia().equals(hoje) && !chamada.isCancelada()).findFirst()
				.flatMap(Chamada::getIdentificador);
		return new AberturaChamada(identificador, sala.getNome(), sala.getSituacao(), true, deHoje);
	}

	/** Página da chamada com a lista de presentes e ausentes (RN007 e RN011). */
	public ChamadaDetalhes visualizar(ChamadaIdentificador identificador) {
		Objects.requireNonNull(identificador);
		var autorizacoes = servico.criarAutorizacoes(Optional.of(identificador));
		var chamada = servico.buscar(identificador);
		if (!autorizacoes.getGerenciar()) {
			throw new NaoAutorizadoExcecao(NAO_AUTORIZADO);
		}
		var sala = sala(chamada.getSala());
		var todos = new HashSet<>(chamada.getAlunos());
		todos.add(chamada.getAbertaPor());
		chamada.getPresencas().forEach(presenca -> presenca.responsavel().ifPresent(todos::add));
		var nomes = nomes(todos);

		var alunos = chamada.getAlunos().stream().map(aluno -> {
			var presenca = chamada.presenca(aluno);
			return new AlunoNaChamada(pessoa(aluno, nomes), presenca.isPresent(),
					presenca.map(registro -> registro.registradaEm()), presenca.filter(registro -> registro.manual())
							.isPresent(),
					presenca.flatMap(registro -> registro.responsavel()).map(email -> pessoa(email, nomes)),
					sala.ehAluno(aluno));
		}).sorted(Comparator.comparing(AlunoNaChamada::aluno)).toList();

		var agora = servico.agora();
		return new ChamadaDetalhes(identificador, chamada.getSala(), sala.getNome(), chamada.getTitulo(),
				chamada.getDia(), chamada.getForma(), chamada.getLimiteHoras(), chamada.getPrazo(),
				chamada.getCodigo().map(CodigoPresenca::toString), pessoa(chamada.getAbertaPor(), nomes),
				chamada.getAbertaEm(), chamada.encerramentoEm(agora), chamada.situacaoEm(agora), alunos,
				chamada.getPresencas().size(), autorizacoes);
	}

	/** Página do link de presença (RN004 e RN005), para quem está logado. */
	public PresencaPeloLink presencaPeloLink(String codigo) {
		Objects.requireNonNull(codigo);
		CodigoPresenca codigoPresenca;
		try {
			codigoPresenca = new CodigoPresenca(codigo);
		} catch (IllegalArgumentException excecao) {
			throw new AgregadoInexistenteExcecao(ChamadaServico.LINK_INVALIDO);
		}
		var chamada = servico.atualizar(chamadaRepositorio.buscarPorCodigo(codigoPresenca)
				.orElseThrow(() -> new AgregadoInexistenteExcecao(ChamadaServico.LINK_INVALIDO)));
		var sala = sala(chamada.getSala());
		var eu = eu();
		var participa = sala.ehAluno(eu);
		var presenca = chamada.presenca(eu);
		var agora = servico.agora();
		return new PresencaPeloLink(chamada.getIdentificador().orElseThrow(), chamada.getSala(), sala.getNome(),
				chamada.getTitulo(), chamada.getDia(), chamada.getForma(), chamada.situacaoEm(agora), participa,
				presenca.isPresent(), presenca.map(registro -> registro.registradaEm()),
				participa && presenca.isEmpty() && chamada.alunoMarcaPresenca(agora));
	}

	/**
	 * Resumo de presença da sala (RN011): os alunos atuais e os que já fizeram parte de alguma
	 * chamada, cada um com o percentual (RN009 e RN010).
	 */
	public FrequenciaSala frequencia(SalaIdentificador identificador) {
		Objects.requireNonNull(identificador);
		var sala = salaGerenciada(identificador);
		var chamadas = chamadaRepositorio.listarPorSala(identificador);
		var alunos = new HashSet<>(sala.getAlunos());
		chamadas.forEach(chamada -> alunos.addAll(chamada.getAlunos()));
		var nomes = nomes(alunos);
		var encerradas = (int) chamadas.stream()
				.filter(chamada -> servico.situacao(chamada) == SituacaoChamada.ENCERRADA).count();
		var linhas = alunos.stream().map(aluno -> {
			var frequencia = servico.calcularFrequencia(identificador, aluno);
			return new FrequenciaAluno(pessoa(aluno, nomes), frequencia.presencas(), frequencia.chamadas(),
					frequencia.percentual(), sala.ehAluno(aluno));
		}).sorted(Comparator.comparing(FrequenciaAluno::aluno)).toList();
		return new FrequenciaSala(identificador, sala.getNome(), encerradas, linhas);
	}

	private PresencaNaSala presencaNaSala(SalaIdentificador identificador, String nomeSala, boolean naSala,
			List<Chamada> chamadas, Email aluno) {
		var frequencia = servico.calcularFrequencia(identificador, aluno);
		var doAluno = chamadas.stream().filter(chamada -> chamada.getAlunos().contains(aluno))
				.map(chamada -> {
					var situacao = servico.situacao(chamada);
					var presente = chamada.presente(aluno);
					var podeMarcar = naSala && situacao == SituacaoChamada.ABERTA && !presente;
					return new ChamadaDoAluno(chamada.getIdentificador().orElseThrow(), chamada.getDia(),
							chamada.getTitulo(), situacao, presente,
							chamada.getCodigo().filter(codigo -> podeMarcar).map(CodigoPresenca::toString));
				})
				// RN008: a chamada cancelada não aparece no painel.
				.filter(chamada -> chamada.situacao() != SituacaoChamada.CANCELADA)
				.sorted(Comparator.comparing(ChamadaDoAluno::dia).reversed()).toList();
		return new PresencaNaSala(identificador, nomeSala, naSala, frequencia.presencas(), frequencia.chamadas(),
				frequencia.percentual(), doAluno);
	}

	/**
	 * Chamadas no mural da sala (RN013), para quem participa dela: as abertas, as encerradas e,
	 * para quem gerencia, também as canceladas. O aluno vê só as chamadas de que faz parte.
	 */
	public List<ChamadaNoMural> mural(SalaIdentificador identificador) {
		Objects.requireNonNull(identificador);
		var sala = sala(identificador);
		var eu = eu();
		var gerencia = servico.gerencia(sala);
		if (!gerencia && !sala.ehAluno(eu)) {
			throw new NaoAutorizadoExcecao(NAO_AUTORIZADO);
		}
		return chamadaRepositorio.listarPorSala(identificador).stream()
				.filter(chamada -> gerencia || chamada.getAlunos().contains(eu))
				.map(chamada -> {
					var situacao = servico.situacao(chamada);
					var presente = chamada.presente(eu);
					var podeMarcar = !gerencia && situacao == SituacaoChamada.ABERTA && !presente
							&& chamada.getAlunos().contains(eu);
					return new ChamadaNoMural(chamada.getIdentificador().orElseThrow(), chamada.getTitulo(),
							chamada.getDia(), chamada.getAbertaEm(), chamada.getForma(), situacao, chamada.getAula(),
							presente,
							chamada.getCodigo().filter(codigo -> podeMarcar).map(CodigoPresenca::toString));
				})
				.filter(chamada -> gerencia || chamada.situacao() != SituacaoChamada.CANCELADA)
				.sorted(Comparator.comparing(ChamadaNoMural::dia).reversed()).toList();
	}

	/** A presença de quem está logado numa sala (aba "Presença" do aluno, RN009 e RN012). */
	public PresencaNaSala minhaPresenca(SalaIdentificador identificador) {
		Objects.requireNonNull(identificador);
		var sala = sala(identificador);
		var eu = eu();
		var chamadas = chamadaRepositorio.listarPorSala(identificador);
		var fezParte = chamadas.stream().anyMatch(chamada -> chamada.getAlunos().contains(eu));
		if (!sala.ehAluno(eu) && !fezParte) {
			throw new NaoAutorizadoExcecao(NAO_AUTORIZADO);
		}
		return presencaNaSala(identificador, sala.getNome(), sala.ehAluno(eu), chamadas, eu);
	}

	/** Painel "Minha presença" (RN009): uma linha por sala, inclusive das que o aluno já deixou (RN012). */
	public List<PresencaNaSala> painel() {
		if (!servico.criarAutorizacoes(Optional.empty()).getBuscar()) {
			throw new NaoAutorizadoExcecao(NAO_AUTORIZADO);
		}
		var eu = eu();
		var porSala = new LinkedHashMap<SalaIdentificador, List<Chamada>>();
		for (var chamada : chamadaRepositorio.listarPorAluno(eu)) {
			porSala.computeIfAbsent(chamada.getSala(), sala -> new ArrayList<>()).add(chamada);
		}
		var paineis = new ArrayList<PresencaNaSala>();
		for (var entrada : porSala.entrySet()) {
			var sala = Optional.of(entrada.getKey()).filter(salaRepositorio::existePorIdentificador)
					.map(salaRepositorio::buscarPorIdentificador);
			var nome = sala.map(Sala::getNome).orElse("Sala excluída");
			var naSala = sala.filter(registro -> registro.ehAluno(eu)).isPresent();
			paineis.add(presencaNaSala(entrada.getKey(), nome, naSala, entrada.getValue(), eu));
		}
		paineis.sort(Comparator.comparing(PresencaNaSala::nomeSala, String.CASE_INSENSITIVE_ORDER));
		return paineis;
	}
}
