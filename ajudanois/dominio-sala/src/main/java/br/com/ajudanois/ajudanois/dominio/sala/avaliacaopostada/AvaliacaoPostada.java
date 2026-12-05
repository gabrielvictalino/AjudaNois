package br.com.ajudanois.ajudanois.dominio.sala.avaliacaopostada;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Optional;
import java.util.OptionalDouble;
import java.util.function.UnaryOperator;

import org.apache.commons.lang3.Validate;

import br.com.ajudanois.ajudanois.dominio.Email;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.SalaIdentificador;
import dev.sauloaraujo.d5.framework.dominio.IAgregado;

/**
 * Avaliação postada pelo professor da sala (F13, RN004), uma única por sala, com as respostas dos
 * alunos sobre cada monitor (RN006). É uma postagem do tipo "Avaliação" (F01): o cartão no mural é da
 * F06, que liga a postagem a esta avaliação pela sala.
 */
public final class AvaliacaoPostada implements IAgregado<AvaliacaoPostadaIdentificador> {
	public static final int TITULO_TAMANHO = 120;
	public static final int INSTRUCOES_TAMANHO = 1000;

	public static final String TITULO_EM_BRANCO = "Informe o título da avaliação";
	public static final String TITULO_LONGO = "O título tem no máximo " + TITULO_TAMANHO + " caracteres";
	public static final String INSTRUCOES_LONGAS = "As instruções têm no máximo " + INSTRUCOES_TAMANHO
			+ " caracteres";
	public static final String PRAZO_PASSADO = "O prazo não pode ser anterior a hoje";
	public static final String ENCERRADA = "A avaliação está encerrada e não recebe mais respostas";
	public static final String JA_RESPONDEU_MODELO = "Você já respondeu sobre o monitor %s";
	public static final String SEM_RESPOSTA_MODELO = "Você não tem resposta sobre o monitor %s";
	public static final String MONITOR_REPETIDO = "Responda uma única vez sobre cada monitor";

	private final Optional<AvaliacaoPostadaIdentificador> identificador;
	private final SalaIdentificador sala;
	private final Email professor;
	private final String titulo;
	private final LocalDate prazo;
	private final Optional<String> instrucoes;
	private final LocalDateTime postadaEm;
	private final List<RespostaAvaliacao> respostas;
	/** RN012: quando a sala foi arquivada com a avaliação aberta. */
	private final Optional<LocalDateTime> encerradaEm;

	public AvaliacaoPostada(Optional<AvaliacaoPostadaIdentificador> identificador, SalaIdentificador sala,
			Email professor, String titulo, LocalDate prazo, Optional<String> instrucoes, LocalDateTime postadaEm,
			List<RespostaAvaliacao> respostas, Optional<LocalDateTime> encerradaEm) {
		this.identificador = Objects.requireNonNull(identificador);
		this.sala = Objects.requireNonNull(sala);
		this.professor = Objects.requireNonNull(professor);
		Objects.requireNonNull(titulo);
		var tituloLimpo = titulo.strip();
		Validate.isTrue(!tituloLimpo.isEmpty(), TITULO_EM_BRANCO);
		Validate.isTrue(tituloLimpo.length() <= TITULO_TAMANHO, TITULO_LONGO);
		this.titulo = tituloLimpo;
		this.prazo = Objects.requireNonNull(prazo);
		var instrucoesLimpas = Objects.requireNonNull(instrucoes).map(String::strip).filter(texto -> !texto.isEmpty());
		Validate.isTrue(instrucoesLimpas.map(String::length).orElse(0) <= INSTRUCOES_TAMANHO, INSTRUCOES_LONGAS);
		this.instrucoes = instrucoesLimpas;
		this.postadaEm = Objects.requireNonNull(postadaEm);
		this.respostas = List.copyOf(Objects.requireNonNull(respostas));
		this.encerradaEm = Objects.requireNonNull(encerradaEm);
	}

	/** RN004: a avaliação recém-postada, sem respostas, com prazo a partir de hoje. */
	public static AvaliacaoPostada nova(SalaIdentificador sala, Email professor, String titulo, LocalDate prazo,
			Optional<String> instrucoes, LocalDateTime agora) {
		Objects.requireNonNull(prazo);
		Objects.requireNonNull(agora);
		Validate.isTrue(!prazo.isBefore(agora.toLocalDate()), PRAZO_PASSADO);
		return new AvaliacaoPostada(Optional.empty(), sala, professor, titulo, prazo, instrucoes, agora, List.of(),
				Optional.empty());
	}

	/**
	 * RN005: aberta até o fim do dia do prazo, se a sala está ativa e não foi arquivada com ela aberta
	 * (RN012).
	 */
	public SituacaoAvaliacaoPostada situacao(LocalDate hoje, boolean salaAtiva) {
		Objects.requireNonNull(hoje);
		return salaAtiva && encerradaEm.isEmpty() && !hoje.isAfter(prazo) ? SituacaoAvaliacaoPostada.ABERTA
				: SituacaoAvaliacaoPostada.ENCERRADA;
	}

	/** RN012: a sala foi arquivada; a avaliação aberta se encerra e não reabre com o desarquivamento. */
	public AvaliacaoPostada encerrarPeloArquivamento(LocalDateTime agora) {
		Objects.requireNonNull(agora);
		if (encerradaEm.isPresent() || agora.toLocalDate().isAfter(prazo)) {
			return this;
		}
		return new AvaliacaoPostada(identificador, sala, professor, titulo, prazo, instrucoes, postadaEm, respostas,
				Optional.of(agora));
	}

	private void validarAberta(LocalDate hoje, boolean salaAtiva) {
		Validate.validState(situacao(hoje, salaAtiva) == SituacaoAvaliacaoPostada.ABERTA, ENCERRADA);
	}

	/** Se o aluno já respondeu sobre o monitor, mesmo que tenha excluído a resposta (RN006). */
	public boolean respondeu(Email aluno, Email monitor) {
		return respostas.stream().anyMatch(resposta -> resposta.de(aluno, monitor));
	}

	/** RN006: uma resposta por aluno e monitor; quem excluiu a resposta não responde de novo. */
	public AvaliacaoPostada responder(Email aluno, Collection<NotaMonitor> notas, LocalDateTime agora,
			boolean salaAtiva) {
		Objects.requireNonNull(aluno);
		Objects.requireNonNull(notas);
		Objects.requireNonNull(agora);
		Validate.isTrue(notas.stream().map(NotaMonitor::monitor).distinct().count() == notas.size(), MONITOR_REPETIDO);
		validarAberta(agora.toLocalDate(), salaAtiva);
		var novas = new ArrayList<>(respostas);
		for (var nota : notas) {
			Validate.validState(!respondeu(aluno, nota.monitor()), JA_RESPONDEU_MODELO, nota.monitor());
			novas.add(RespostaAvaliacao.nova(aluno, nota, agora));
		}
		return comRespostas(novas);
	}

	/** RN010: a resposta é editada enquanto a avaliação está aberta. */
	public AvaliacaoPostada editarResposta(Email aluno, NotaMonitor nota, LocalDateTime agora, boolean salaAtiva) {
		Objects.requireNonNull(nota);
		Objects.requireNonNull(agora);
		validarAberta(agora.toLocalDate(), salaAtiva);
		return trocar(aluno, nota.monitor(), resposta -> resposta.editar(nota, agora));
	}

	/** RN010: a resposta é excluída enquanto a avaliação está aberta, e não pode ser desfeita. */
	public AvaliacaoPostada excluirResposta(Email aluno, Email monitor, LocalDateTime agora, boolean salaAtiva) {
		Objects.requireNonNull(agora);
		validarAberta(agora.toLocalDate(), salaAtiva);
		return trocar(aluno, monitor, resposta -> resposta.excluir(agora));
	}

	/** RN011: a resposta some da lista do aluno, a qualquer momento. */
	public AvaliacaoPostada ocultarResposta(Email aluno, Email monitor) {
		return trocar(aluno, monitor, RespostaAvaliacao::ocultar);
	}

	public RespostaAvaliacao respostaDe(Email aluno, Email monitor) {
		Objects.requireNonNull(aluno);
		Objects.requireNonNull(monitor);
		return respostas.stream().filter(resposta -> resposta.de(aluno, monitor)).findFirst()
				.orElseThrow(() -> new NoSuchElementException(SEM_RESPOSTA_MODELO.formatted(monitor)));
	}

	private AvaliacaoPostada trocar(Email aluno, Email monitor, UnaryOperator<RespostaAvaliacao> troca) {
		var atual = respostaDe(aluno, monitor);
		var novas = new ArrayList<RespostaAvaliacao>();
		for (var resposta : respostas) {
			novas.add(resposta == atual ? troca.apply(resposta) : resposta);
		}
		return comRespostas(novas);
	}

	private AvaliacaoPostada comRespostas(List<RespostaAvaliacao> novas) {
		return new AvaliacaoPostada(identificador, sala, professor, titulo, prazo, instrucoes, postadaEm, novas,
				encerradaEm);
	}

	/** RN007: quantos alunos têm alguma resposta não excluída. */
	public long quantidadeRespondentes() {
		return respostas.stream().filter(resposta -> !resposta.excluida()).map(RespostaAvaliacao::getAutor)
				.distinct().count();
	}

	/** RN007: média das estrelas do monitor, sem as respostas excluídas. */
	public OptionalDouble mediaEstrelas(Email monitor) {
		Objects.requireNonNull(monitor);
		return respostas.stream().filter(resposta -> !resposta.excluida() && resposta.getMonitor().equals(monitor))
				.mapToInt(RespostaAvaliacao::getNota).average();
	}

	@Override
	public Optional<AvaliacaoPostadaIdentificador> getIdentificador() {
		return identificador;
	}

	public SalaIdentificador getSala() {
		return sala;
	}

	public Email getProfessor() {
		return professor;
	}

	public String getTitulo() {
		return titulo;
	}

	public LocalDate getPrazo() {
		return prazo;
	}

	public Optional<String> getInstrucoes() {
		return instrucoes;
	}

	public LocalDateTime getPostadaEm() {
		return postadaEm;
	}

	public Optional<LocalDateTime> getEncerradaEm() {
		return encerradaEm;
	}

	public List<RespostaAvaliacao> getRespostas() {
		return respostas;
	}
}
