package br.com.ajudanois.ajudanois.dominio.sala.avaliacaopostada;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import org.apache.commons.lang3.Validate;

import br.com.ajudanois.ajudanois.dominio.Autorizacao;
import br.com.ajudanois.ajudanois.dominio.Email;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.Sala;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.SalaIdentificador;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.SituacaoSala;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.spi.ISalaRepositorio;
import br.com.ajudanois.ajudanois.dominio.sala.avaliacao.AvaliacaoAnonima;
import br.com.ajudanois.ajudanois.dominio.sala.avaliacao.IAvaliacao;
import br.com.ajudanois.ajudanois.dominio.sala.avaliacaopostada.spi.IAvaliacaoPostadaRepositorio;
import dev.sauloaraujo.d5.framework.dominio.impl.AgregadoServicoAbstrato;
import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;
import dev.sauloaraujo.d5.framework.dominio.spi.NaoAutorizadoExcecao;

/** Regras da avaliação postada pelo professor da F13 - Avaliação. */
public final class AvaliacaoPostadaServico extends
		AgregadoServicoAbstrato<AvaliacaoPostadaIdentificador, AvaliacaoPostada, AvaliacaoPostadaAutorizacoes> {
	public static final String IDENTIFICADOR_INEXISTENTE_MODELO = "Não existe avaliação postada com o identificador %s";
	public static final String IDENTIFICADOR_EXISTENTE_MODELO = "Já existe uma avaliação postada com o identificador %s";
	public static final String SALA_INEXISTENTE_MODELO = "Não existe sala com o identificador %s";
	public static final String SEM_AVALIACAO_NA_SALA = "A sala não tem avaliação postada";
	public static final String SO_PROFESSOR_DA_SALA = "Só o professor da sala posta a avaliação";
	public static final String JA_POSTADA = "A avaliação já foi postada nesta sala";
	public static final String POSTAGEM_INDEVIDA = "A avaliação é postada agora, em nome de quem está logado e sem respostas";
	public static final String SALA_NAO_ATIVA = "A sala não está ativa";
	public static final String NAO_E_ALUNO_DA_SALA = "Só os alunos ativos da sala respondem à avaliação";
	public static final String NAO_E_MONITOR_DA_SALA_MODELO = "%s não é monitor da sala";
	public static final String RESPONDA_TODOS = "Responda sobre cada monitor da sala";

	private final IAvaliacaoPostadaRepositorio repositorio;
	private final ISalaRepositorio salaRepositorio;

	public AvaliacaoPostadaServico(ISegurancaServico segurancaServico, IAvaliacaoPostadaRepositorio repositorio,
			ISalaRepositorio salaRepositorio) {
		super(segurancaServico, repositorio, IDENTIFICADOR_EXISTENTE_MODELO, IDENTIFICADOR_INEXISTENTE_MODELO);
		this.repositorio = Objects.requireNonNull(repositorio);
		this.salaRepositorio = Objects.requireNonNull(salaRepositorio);
	}

	private boolean possui(Autorizacao autorizacao) {
		return getSegurancaServico().possuiAutorizacao(autorizacao.name());
	}

	private Email usuario() {
		return new Email(getSegurancaServico().getUsuario());
	}

	private static LocalDateTime agora() {
		return LocalDateTime.now();
	}

	private Sala sala(SalaIdentificador identificador) {
		validarExistencia(salaRepositorio::existePorIdentificador, identificador, SALA_INEXISTENTE_MODELO);
		return salaRepositorio.buscarPorIdentificador(identificador);
	}

	private static boolean ativa(Sala sala) {
		return sala.getSituacao() == SituacaoSala.ATIVA;
	}

	/**
	 * RN004, RN006 e RN009. Ninguém busca uma avaliação inteira, que guarda quem respondeu (sem
	 * identificador, buscar vale para a lista anônima do professor e da coordenação); a edição e a
	 * exclusão da postagem são do mural (F06).
	 */
	@Override
	public AvaliacaoPostadaAutorizacoes criarAutorizacoes(Optional<AvaliacaoPostadaIdentificador> identificador) {
		Objects.requireNonNull(identificador);
		var coordenador = possui(Autorizacao.COORDENADOR);
		var professor = possui(Autorizacao.PROFESSOR);
		var aluno = possui(Autorizacao.ALUNO);
		var avaliacao = identificador.filter(repositorio::existePorIdentificador)
				.map(repositorio::buscarPorIdentificador);
		if (avaliacao.isEmpty()) {
			return new AvaliacaoPostadaAutorizacoes(professor, professor || coordenador, false, false,
					professor || coordenador, aluno);
		}
		var atual = avaliacao.get();
		var sala = salaRepositorio.existePorIdentificador(atual.getSala())
				? Optional.of(salaRepositorio.buscarPorIdentificador(atual.getSala()))
				: Optional.<Sala>empty();
		var eu = usuario();
		var acompanhar = coordenador || (professor && sala.map(s -> s.ehProfessor(eu)).orElse(false));
		var responder = aluno && sala.map(s -> s.ehAluno(eu)).orElse(false)
				&& atual.situacao(LocalDate.now(), sala.map(AvaliacaoPostadaServico::ativa).orElse(false))
						== SituacaoAvaliacaoPostada.ABERTA;
		return new AvaliacaoPostadaAutorizacoes(professor, false, false, false, acompanhar, responder);
	}

	/** RN004: o professor da sala posta a avaliação, uma única vez por sala. */
	public AvaliacaoPostada postar(SalaIdentificador sala, String titulo, LocalDate prazo,
			Optional<String> instrucoes) {
		Objects.requireNonNull(sala);
		return incluir(AvaliacaoPostada.nova(sala, usuario(), titulo, prazo, instrucoes, agora()));
	}

	@Override
	protected void validarInclusao(AvaliacaoPostada agregado) {
		Objects.requireNonNull(agregado);
		Validate.isTrue(agregado.getProfessor().equals(usuario()) && agregado.getRespostas().isEmpty()
				&& agregado.getPostadaEm().toLocalDate().equals(LocalDate.now())
				&& !agregado.getPrazo().isBefore(LocalDate.now()), POSTAGEM_INDEVIDA);
		var sala = sala(agregado.getSala());
		Validate.validState(sala.ehProfessor(agregado.getProfessor()), SO_PROFESSOR_DA_SALA);
		Validate.validState(ativa(sala), SALA_NAO_ATIVA);
		Validate.validState(!repositorio.existePorSala(agregado.getSala()), JA_POSTADA);
	}

	/** Se a sala já tem a avaliação postada (RN004: a opção de postar outra deixa de aparecer). */
	public boolean postadaNaSala(SalaIdentificador sala) {
		return repositorio.existePorSala(Objects.requireNonNull(sala));
	}

	/** A avaliação postada da sala, se houver; quem pede precisa participar da sala ou ser coordenador. */
	public AvaliacaoPostadaIdentificador daSala(SalaIdentificador identificador) {
		Objects.requireNonNull(identificador);
		var sala = sala(identificador);
		Validate.validState(possui(Autorizacao.COORDENADOR) || sala.participa(usuario()), SEM_AVALIACAO_NA_SALA);
		validarExistencia(repositorio::existePorSala, identificador, SEM_AVALIACAO_NA_SALA);
		return repositorio.buscarPorSala(identificador).getIdentificador().orElseThrow();
	}

	private AvaliacaoPostada validarResposta(AvaliacaoPostadaIdentificador identificador) {
		Objects.requireNonNull(identificador);
		validarExistencia(identificador);
		var avaliacao = repositorio.buscarPorIdentificador(identificador);
		Validate.validState(sala(avaliacao.getSala()).ehAluno(usuario()), NAO_E_ALUNO_DA_SALA);
		return avaliacao;
	}

	/** RN006: o aluno responde, de uma vez, sobre cada monitor da sala. */
	public void responder(AvaliacaoPostadaIdentificador identificador, Collection<NotaMonitor> notas) {
		Objects.requireNonNull(identificador);
		Objects.requireNonNull(notas);
		var avaliacao = validarResposta(identificador);
		var sala = sala(avaliacao.getSala());
		for (var nota : notas) {
			Validate.isTrue(sala.getMonitores().contains(nota.monitor()), NAO_E_MONITOR_DA_SALA_MODELO,
					nota.monitor());
		}
		var monitores = new HashSet<>(sala.getMonitores());
		notas.forEach(nota -> monitores.remove(nota.monitor()));
		Validate.isTrue(!notas.isEmpty() && monitores.isEmpty(), RESPONDA_TODOS);
		validarAutorizacao(Optional.of(identificador), AvaliacaoPostadaAutorizacoes::getResponder);
		repositorio.alterar(avaliacao.responder(usuario(), notas, agora(), ativa(sala)));
	}

	/** RN010: o aluno edita a própria resposta enquanto a avaliação está aberta. */
	public void editarResposta(AvaliacaoPostadaIdentificador identificador, NotaMonitor nota) {
		Objects.requireNonNull(nota);
		var avaliacao = validarResposta(identificador);
		repositorio.alterar(
				avaliacao.editarResposta(usuario(), nota, agora(), ativa(sala(avaliacao.getSala()))));
	}

	/** RN010: o aluno exclui a própria resposta enquanto a avaliação está aberta. */
	public void excluirResposta(AvaliacaoPostadaIdentificador identificador, Email monitor) {
		Objects.requireNonNull(monitor);
		var avaliacao = validarResposta(identificador);
		repositorio.alterar(
				avaliacao.excluirResposta(usuario(), monitor, agora(), ativa(sala(avaliacao.getSala()))));
	}

	/** RN011: o aluno oculta a própria resposta da sua lista; quem lê continua vendo. */
	public void ocultarResposta(AvaliacaoPostadaIdentificador identificador, Email monitor) {
		Objects.requireNonNull(identificador);
		Objects.requireNonNull(monitor);
		validarExistencia(identificador);
		var avaliacao = repositorio.buscarPorIdentificador(identificador);
		repositorio.alterar(avaliacao.ocultarResposta(usuario(), monitor));
	}

	/**
	 * RN007 a RN009: o acompanhamento do professor da sala e da coordenação, com as respostas pelo
	 * proxy {@link AvaliacaoAnonima}, que não entrega o autor.
	 */
	public AcompanhamentoAvaliacao acompanhar(AvaliacaoPostadaIdentificador identificador) {
		Objects.requireNonNull(identificador);
		validarExistencia(identificador);
		validarAutorizacao(Optional.of(identificador), AvaliacaoPostadaAutorizacoes::getAcompanhar);
		var avaliacao = repositorio.buscarPorIdentificador(identificador);
		var sala = sala(avaliacao.getSala());
		var monitores = new HashSet<>(sala.getMonitores());
		avaliacao.getRespostas().forEach(resposta -> monitores.add(resposta.getMonitor()));
		var medias = monitores.stream().sorted(Comparator.comparing(Email::toString))
				.map(monitor -> new MediaMonitor(monitor, avaliacao.mediaEstrelas(monitor),
						avaliacao.getRespostas().stream()
								.filter(resposta -> !resposta.excluida() && resposta.getMonitor().equals(monitor))
								.count()))
				.toList();
		List<IAvaliacao> respostas = avaliacao.getRespostas().stream()
				.sorted(Comparator.comparing(RespostaAvaliacao::getEnviadaEm).reversed())
				.<IAvaliacao>map(AvaliacaoAnonima::new).toList();
		return new AcompanhamentoAvaliacao(identificador, avaliacao.getSala(), avaliacao.getTitulo(),
				avaliacao.getPostadaEm(), avaliacao.getPrazo(), avaliacao.getInstrucoes(),
				avaliacao.situacao(LocalDate.now(), ativa(sala)),
				avaliacao.quantidadeRespondentes(), sala.getAlunos().size(), medias, respostas);
	}

	/** RN009: as salas com avaliação postada, só para a coordenação, que acompanha todas. */
	public List<SalaIdentificador> salasComAvaliacao() {
		if (!possui(Autorizacao.COORDENADOR)) {
			throw new NaoAutorizadoExcecao("Só a coordenação vê as avaliações de todas as salas");
		}
		return repositorio.salasComAvaliacao();
	}

	/** RN011: as avaliações postadas que o aluno logado respondeu. */
	public List<AvaliacaoPostada> respondidasPorMim() {
		return repositorio.respondidasPor(usuario());
	}

	/** A situação da avaliação agora, considerando a sala (RN005 e RN012). */
	public SituacaoAvaliacaoPostada situacao(AvaliacaoPostada avaliacao) {
		Objects.requireNonNull(avaliacao);
		var sala = salaRepositorio.existePorIdentificador(avaliacao.getSala())
				&& ativa(salaRepositorio.buscarPorIdentificador(avaliacao.getSala()));
		return avaliacao.situacao(LocalDate.now(), sala);
	}
}
