package br.com.ajudanois.ajudanois.aplicacao.sala.avaliacao;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

import br.com.ajudanois.ajudanois.aplicacao.administrativo.sala.Pessoa;
import br.com.ajudanois.ajudanois.aplicacao.administrativo.sala.spi.ISalaAplicacaoRepositorio;
import br.com.ajudanois.ajudanois.dominio.Autorizacao;
import br.com.ajudanois.ajudanois.dominio.Email;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.Sala;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.SalaIdentificador;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.SituacaoSala;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.spi.ISalaRepositorio;
import br.com.ajudanois.ajudanois.dominio.sala.avaliacao.IAvaliacao;
import br.com.ajudanois.ajudanois.dominio.sala.avaliacao.SituacaoAvaliacao;
import br.com.ajudanois.ajudanois.dominio.sala.avaliacaoavulsa.AvaliacaoAvulsaServico;
import br.com.ajudanois.ajudanois.dominio.sala.avaliacaopostada.AcompanhamentoAvaliacao;
import br.com.ajudanois.ajudanois.dominio.sala.avaliacaopostada.AvaliacaoPostada;
import br.com.ajudanois.ajudanois.dominio.sala.avaliacaopostada.AvaliacaoPostadaIdentificador;
import br.com.ajudanois.ajudanois.dominio.sala.avaliacaopostada.AvaliacaoPostadaServico;
import br.com.ajudanois.ajudanois.dominio.sala.avaliacaopostada.SituacaoAvaliacaoPostada;
import br.com.ajudanois.ajudanois.dominio.sala.avaliacaopostada.spi.IAvaliacaoPostadaRepositorio;
import dev.sauloaraujo.d5.framework.dominio.AgregadoInexistenteExcecao;
import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;
import dev.sauloaraujo.d5.framework.dominio.spi.NaoAutorizadoExcecao;

/**
 * Páginas da F13 que juntam as avaliações avulsas e as postadas. Quem lê recebe as avaliações pelo
 * proxy anônimo dos serviços de domínio (RN008); só as páginas do próprio aluno mostram o que é dele.
 */
public final class AvaliacaoAplicacaoServico {
	public static final String NAO_E_ALUNO_DA_SALA = "Esta página é dos alunos da sala";
	public static final String SO_COORDENACAO = "Escolha a sala para ver as avaliações";

	private static final String AVULSA = "AVULSA";
	private static final String RESPOSTA = "RESPOSTA";

	private final AvaliacaoAvulsaServico avulsaServico;
	private final AvaliacaoPostadaServico postadaServico;
	private final IAvaliacaoPostadaRepositorio postadaRepositorio;
	private final ISalaRepositorio salaRepositorio;
	private final ISalaAplicacaoRepositorio salaAplicacaoRepositorio;
	private final ISegurancaServico segurancaServico;

	public AvaliacaoAplicacaoServico(AvaliacaoAvulsaServico avulsaServico, AvaliacaoPostadaServico postadaServico,
			IAvaliacaoPostadaRepositorio postadaRepositorio, ISalaRepositorio salaRepositorio,
			ISalaAplicacaoRepositorio salaAplicacaoRepositorio, ISegurancaServico segurancaServico) {
		this.avulsaServico = Objects.requireNonNull(avulsaServico);
		this.postadaServico = Objects.requireNonNull(postadaServico);
		this.postadaRepositorio = Objects.requireNonNull(postadaRepositorio);
		this.salaRepositorio = Objects.requireNonNull(salaRepositorio);
		this.salaAplicacaoRepositorio = Objects.requireNonNull(salaAplicacaoRepositorio);
		this.segurancaServico = Objects.requireNonNull(segurancaServico);
	}

	private Email eu() {
		return new Email(segurancaServico.getUsuario());
	}

	private Sala sala(SalaIdentificador identificador) {
		if (!salaRepositorio.existePorIdentificador(identificador)) {
			throw new AgregadoInexistenteExcecao(AvaliacaoAvulsaServico.SALA_INEXISTENTE_MODELO.formatted(identificador));
		}
		return salaRepositorio.buscarPorIdentificador(identificador);
	}

	private Map<String, String> nomes(Collection<Email> emails) {
		return salaAplicacaoRepositorio.nomes(emails.stream().map(Email::toString).toList());
	}

	private static Pessoa pessoa(Email email, Map<String, String> nomes) {
		return new Pessoa(email.toString(), nomes.getOrDefault(email.toString(), email.toString()));
	}

	private List<Pessoa> monitores(Sala sala) {
		var nomes = nomes(sala.getMonitores());
		return sala.getMonitores().stream().map(monitor -> pessoa(monitor, nomes)).sorted().toList();
	}

	private static boolean ativa(Sala sala) {
		return sala.getSituacao() == SituacaoSala.ATIVA;
	}

	private AvaliacaoLida lida(String tipo, Sala sala, IAvaliacao avaliacao, Map<String, String> nomes) {
		return new AvaliacaoLida(tipo, sala.getIdentificador().orElseThrow().toString(), sala.getNome(),
				pessoa(avaliacao.getMonitor(), nomes), avaliacao.getAutorExibido(), avaliacao.getTexto(),
				avaliacao.getEstrelas(), avaliacao.getEnviadaEm(), avaliacao.getSituacao(), avaliacao.getAlteradaEm());
	}

	private PostadaResumo resumo(AcompanhamentoAvaliacao acompanhamento, Sala sala, Map<String, String> nomes) {
		var medias = acompanhamento.medias().stream()
				.map(media -> new MediaLida(pessoa(media.monitor(), nomes),
						media.media().isPresent() ? Optional.of(media.media().getAsDouble()) : Optional.empty(),
						media.respostas()))
				.toList();
		return new PostadaResumo(acompanhamento.identificador().toString(), acompanhamento.sala().toString(),
				sala.getNome(), acompanhamento.titulo(), acompanhamento.postadaEm(), acompanhamento.prazo(),
				acompanhamento.situacao(), acompanhamento.respondentes(), acompanhamento.alunosAtivos(), medias);
	}

	private Map<String, String> nomesDe(List<IAvaliacao> avaliacoes, Sala sala) {
		var emails = new HashSet<>(sala.getMonitores());
		avaliacoes.forEach(avaliacao -> emails.add(avaliacao.getMonitor()));
		return nomes(emails);
	}

	/** RN007 e RN008: acompanhamento da avaliação postada para o professor da sala e a coordenação. */
	public AcompanhamentoLido acompanhar(AvaliacaoPostadaIdentificador identificador) {
		Objects.requireNonNull(identificador);
		var acompanhamento = postadaServico.acompanhar(identificador);
		var sala = sala(acompanhamento.sala());
		var nomes = nomesDe(acompanhamento.respostas(), sala);
		return new AcompanhamentoLido(resumo(acompanhamento, sala, nomes), acompanhamento.instrucoes(),
				acompanhamento.respostas().stream().map(resposta -> lida(RESPOSTA, sala, resposta, nomes)).toList());
	}

	private void lerSala(Sala sala, List<AvaliacaoLida> avulsas, List<PostadaResumo> postadas) {
		var identificador = sala.getIdentificador().orElseThrow();
		var lidas = avulsaServico.lerDaSala(identificador);
		var nomes = nomesDe(lidas, sala);
		lidas.forEach(avaliacao -> avulsas.add(lida(AVULSA, sala, avaliacao, nomes)));
		if (postadaServico.postadaNaSala(identificador)) {
			var acompanhamento = postadaServico.acompanhar(postadaServico.daSala(identificador));
			postadas.add(resumo(acompanhamento, sala, nomesDe(acompanhamento.respostas(), sala)));
		}
	}

	/**
	 * RN009: as avaliações da sala, para o professor dela e a coordenação; sem sala, as de todas as
	 * salas, só para a coordenação.
	 */
	public AvaliacoesLidas pesquisar(Optional<SalaIdentificador> identificador) {
		Objects.requireNonNull(identificador);
		var avulsas = new ArrayList<AvaliacaoLida>();
		var postadas = new ArrayList<PostadaResumo>();
		if (identificador.isPresent()) {
			var sala = sala(identificador.get());
			lerSala(sala, avulsas, postadas);
			var podePostar = segurancaServico.possuiAutorizacao(Autorizacao.PROFESSOR.name())
					&& sala.ehProfessor(eu()) && ativa(sala) && !postadaServico.postadaNaSala(identificador.get());
			avulsas.sort(Comparator.comparing(AvaliacaoLida::enviadaEm).reversed());
			return new AvaliacoesLidas(Optional.of(identificador.get().toString()), Optional.of(sala.getNome()),
					avulsas, postadas, podePostar);
		}
		if (!segurancaServico.possuiAutorizacao(Autorizacao.COORDENADOR.name())) {
			throw new NaoAutorizadoExcecao(SO_COORDENACAO);
		}
		var salas = new LinkedHashSet<SalaIdentificador>();
		salas.addAll(avulsaServico.salasAvaliadas());
		salas.addAll(postadaServico.salasComAvaliacao());
		for (var sala : salas) {
			if (salaRepositorio.existePorIdentificador(sala)) {
				lerSala(salaRepositorio.buscarPorIdentificador(sala), avulsas, postadas);
			}
		}
		avulsas.sort(Comparator.comparing(AvaliacaoLida::enviadaEm).reversed());
		postadas.sort(Comparator.comparing(PostadaResumo::prazo).reversed());
		return new AvaliacoesLidas(Optional.empty(), Optional.empty(), avulsas, postadas, false);
	}

	private PostadaParaAluno paraAluno(AvaliacaoPostada avaliacao) {
		var eu = eu();
		var respondida = avaliacao.getRespostas().stream().anyMatch(resposta -> resposta.getAutor().equals(eu));
		return new PostadaParaAluno(avaliacao.getIdentificador().orElseThrow().toString(), avaliacao.getTitulo(),
				avaliacao.getPostadaEm(), avaliacao.getPrazo(), avaliacao.getInstrucoes(),
				postadaServico.situacao(avaliacao), respondida);
	}

	/** Aba "Avaliar" da sala (RN002, RN003 e RN005), só para os alunos da sala. */
	public PaginaAvaliar paginaAvaliar(SalaIdentificador identificador) {
		Objects.requireNonNull(identificador);
		var sala = sala(identificador);
		var aluno = sala.ehAluno(eu());
		if (!aluno && !sala.getMonitores().contains(eu())) {
			throw new NaoAutorizadoExcecao(NAO_E_ALUNO_DA_SALA);
		}
		var postada = postadaServico.postadaNaSala(identificador)
				? Optional.of(paraAluno(postadaRepositorio.buscarPorSala(identificador)))
				: Optional.<PostadaParaAluno>empty();
		return new PaginaAvaliar(identificador.toString(), sala.getNome(), ativa(sala), aluno, monitores(sala),
				aluno ? avulsaServico.proximoEnvio(identificador) : Optional.empty(), postada);
	}

	/** RN004: se quem está logado pode postar a avaliação na sala. */
	public PaginaPostar paginaPostar(SalaIdentificador identificador) {
		Objects.requireNonNull(identificador);
		var sala = sala(identificador);
		Optional<String> motivo = Optional.empty();
		if (!segurancaServico.possuiAutorizacao(Autorizacao.PROFESSOR.name()) || !sala.ehProfessor(eu())) {
			motivo = Optional.of(AvaliacaoPostadaServico.SO_PROFESSOR_DA_SALA);
		} else if (!ativa(sala)) {
			motivo = Optional.of(AvaliacaoPostadaServico.SALA_NAO_ATIVA);
		} else if (postadaServico.postadaNaSala(identificador)) {
			motivo = Optional.of(AvaliacaoPostadaServico.JA_POSTADA);
		}
		return new PaginaPostar(identificador.toString(), sala.getNome(), motivo.isEmpty(), motivo);
	}

	/** Página "Avaliar monitor" da avaliação postada (RN006 e RN010), só para os alunos da sala. */
	public PaginaResposta paginaResposta(AvaliacaoPostadaIdentificador identificador) {
		Objects.requireNonNull(identificador);
		if (!postadaRepositorio.existePorIdentificador(identificador)) {
			throw new AgregadoInexistenteExcecao(
					AvaliacaoPostadaServico.IDENTIFICADOR_INEXISTENTE_MODELO.formatted(identificador));
		}
		var avaliacao = postadaRepositorio.buscarPorIdentificador(identificador);
		var sala = sala(avaliacao.getSala());
		var eu = eu();
		if (!sala.ehAluno(eu)) {
			throw new NaoAutorizadoExcecao(AvaliacaoPostadaServico.NAO_E_ALUNO_DA_SALA);
		}
		var monitores = new HashSet<>(sala.getMonitores());
		var minhas = avaliacao.getRespostas().stream().filter(resposta -> resposta.getAutor().equals(eu)).toList();
		minhas.forEach(resposta -> monitores.add(resposta.getMonitor()));
		var nomes = nomes(monitores);
		var aberta = postadaServico.situacao(avaliacao) == SituacaoAvaliacaoPostada.ABERTA;
		var respostas = minhas.stream()
				.map(resposta -> new MinhaResposta(pessoa(resposta.getMonitor(), nomes), resposta.getNota(),
						resposta.getTexto(), resposta.getSituacao(), resposta.getAlteradaEm(),
						resposta.isOcultaDoAutor()))
				.toList();
		return new PaginaResposta(sala.getIdentificador().orElseThrow().toString(), sala.getNome(),
				paraAluno(avaliacao), monitores(sala), respostas, aberta && minhas.isEmpty(), aberta);
	}

	/** RN011: as avaliações que o aluno logado enviou e não ocultou, avulsas e respostas. */
	public List<MinhaAvaliacao> minhas() {
		var eu = eu();
		var resultado = new ArrayList<MinhaAvaliacao>();
		for (var avaliacao : avulsaServico.minhas()) {
			var sala = sala(avaliacao.getSala());
			var nomes = nomes(List.of(avaliacao.getMonitor()));
			var editavel = avaliacao.getSituacao() != SituacaoAvaliacao.EXCLUIDA;
			resultado.add(new MinhaAvaliacao(AVULSA, avaliacao.getIdentificador().orElseThrow().toString(),
					sala.getIdentificador().orElseThrow().toString(), sala.getNome(), Optional.empty(),
					pessoa(avaliacao.getMonitor(), nomes), avaliacao.getTexto(), Optional.empty(),
					avaliacao.getEnviadaEm(), avaliacao.getSituacao(), avaliacao.getAlteradaEm(),
					editavel && ativa(sala), editavel));
		}
		for (var avaliacao : postadaServico.respondidasPorMim()) {
			var sala = sala(avaliacao.getSala());
			var aberta = postadaServico.situacao(avaliacao) == SituacaoAvaliacaoPostada.ABERTA;
			var minhas = avaliacao.getRespostas().stream()
					.filter(resposta -> resposta.getAutor().equals(eu) && !resposta.isOcultaDoAutor()).toList();
			var nomes = nomes(minhas.stream().map(IAvaliacao::getMonitor).toList());
			for (var resposta : minhas) {
				var editavel = aberta && !resposta.excluida();
				resultado.add(new MinhaAvaliacao(RESPOSTA, avaliacao.getIdentificador().orElseThrow().toString(),
						sala.getIdentificador().orElseThrow().toString(), sala.getNome(),
						Optional.of(avaliacao.getTitulo()), pessoa(resposta.getMonitor(), nomes), resposta.getTexto(),
						Optional.of(resposta.getNota()), resposta.getEnviadaEm(), resposta.getSituacao(),
						resposta.getAlteradaEm(), editavel, editavel));
			}
		}
		resultado.sort(Comparator.comparing(MinhaAvaliacao::enviadaEm).reversed());
		return resultado;
	}
}
