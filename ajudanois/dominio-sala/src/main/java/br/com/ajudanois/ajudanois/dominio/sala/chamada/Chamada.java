package br.com.ajudanois.ajudanois.dominio.sala.chamada;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.function.Supplier;

import org.apache.commons.lang3.Validate;

import br.com.ajudanois.ajudanois.dominio.Email;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.SalaIdentificador;
import br.com.ajudanois.ajudanois.dominio.sala.postagem.PostagemIdentificador;
import dev.sauloaraujo.d5.framework.dominio.IAgregado;

/**
 * Chamada de uma monitoria (F11), ligada a uma única sala (RN001). Guarda os alunos da sala no
 * momento da abertura (RN010) e as presenças registradas pelo link ou à mão (RN005 e RN007). A forma
 * de registro (pelo link ou manual) decide o link e quem marca a presença, pela estratégia de
 * {@link FormaRegistro} (RN014).
 *
 * <p>A chamada aberta passa a contar como encerrada quando alguém a encerra ou quando termina o tempo
 * limite, que nunca passa de {@value #LIMITE_MAXIMO_HORAS} horas (RN006).
 */
public final class Chamada implements IAgregado<ChamadaIdentificador> {
	public static final int TITULO_TAMANHO = 120;
	public static final int LIMITE_MINIMO_HORAS = 1;
	public static final int LIMITE_MAXIMO_HORAS = 24;

	public static final String SEM_LINK = "A chamada pelo link precisa ter o link de presença";
	public static final String COM_LINK = "A chamada manual não tem link de presença";
	public static final String SOMENTE_MANUAL = "Nesta chamada a presença é marcada pelo monitor ou pelo professor";
	public static final String TITULO_EM_BRANCO = "Informe o título da chamada";
	public static final String TITULO_LONGO = "O título da chamada tem no máximo " + TITULO_TAMANHO + " caracteres";
	public static final String LIMITE_FORA = "O tempo limite da chamada vai de " + LIMITE_MINIMO_HORAS + " a "
			+ LIMITE_MAXIMO_HORAS + " horas";
	public static final String DIA_DIFERENTE = "A data da chamada é o dia em que ela foi aberta";
	public static final String ENCERRAMENTO_ANTES = "A chamada não é encerrada antes de ser aberta";
	public static final String PRESENCA_REPETIDA = "Cada aluno tem no máximo uma presença por chamada";
	public static final String CANCELADA = "A chamada foi cancelada";
	public static final String JA_CANCELADA = "A chamada já foi cancelada";
	public static final String ENCERRADA = "A chamada já foi encerrada";
	public static final String JA_PRESENTE_LINK = "Você já marcou presença nesta chamada";
	public static final String JA_PRESENTE_MODELO = "%s já está presente nesta chamada";
	public static final String NAO_PRESENTE_MODELO = "%s não está presente nesta chamada";

	private final Optional<ChamadaIdentificador> identificador;
	private final SalaIdentificador sala;
	private final String titulo;
	private final LocalDate dia;
	private final FormaRegistro forma;
	private final Optional<Integer> limiteHoras;
	private final Optional<CodigoPresenca> codigo;
	private final Email abertaPor;
	private final LocalDateTime abertaEm;
	private final Optional<LocalDateTime> encerradaEm;
	private final boolean cancelada;
	private final Set<Email> alunos;
	private final List<Presenca> presencas;
	private final Optional<PostagemIdentificador> aula;

	public Chamada(Optional<ChamadaIdentificador> identificador, SalaIdentificador sala, String titulo, LocalDate dia,
			FormaRegistro forma, Optional<Integer> limiteHoras, Optional<CodigoPresenca> codigo, Email abertaPor,
			LocalDateTime abertaEm, Optional<LocalDateTime> encerradaEm, boolean cancelada, Set<Email> alunos,
			List<Presenca> presencas, Optional<PostagemIdentificador> aula) {
		this.identificador = Objects.requireNonNull(identificador);
		this.sala = Objects.requireNonNull(sala);
		this.titulo = validarTitulo(titulo);
		this.forma = Objects.requireNonNull(forma);
		this.limiteHoras = Objects.requireNonNull(limiteHoras);
		this.limiteHoras.ifPresent(horas -> Validate.isTrue(
				horas >= LIMITE_MINIMO_HORAS && horas <= LIMITE_MAXIMO_HORAS, LIMITE_FORA));
		this.codigo = Objects.requireNonNull(codigo);
		// RN003 e RN014: só a chamada pelo link tem link.
		Validate.isTrue(forma.temLink() == codigo.isPresent(), forma.temLink() ? SEM_LINK : COM_LINK);
		this.abertaPor = Objects.requireNonNull(abertaPor);
		this.abertaEm = Objects.requireNonNull(abertaEm);
		// RN002: a data é o dia da abertura.
		this.dia = Objects.requireNonNull(dia);
		Validate.isTrue(dia.equals(abertaEm.toLocalDate()), DIA_DIFERENTE);
		this.encerradaEm = Objects.requireNonNull(encerradaEm);
		this.encerradaEm.ifPresent(momento -> Validate.isTrue(!momento.isBefore(abertaEm), ENCERRAMENTO_ANTES));
		this.cancelada = cancelada;
		this.presencas = List.copyOf(presencas);
		var presentes = new HashSet<Email>();
		this.presencas.forEach(presenca -> Validate.isTrue(presentes.add(presenca.aluno()), PRESENCA_REPETIDA));
		// Quem tem presença faz parte da chamada (RN010).
		var todos = new HashSet<>(Objects.requireNonNull(alunos));
		todos.addAll(presentes);
		this.alunos = Set.copyOf(todos);
		// RN003: a chamada pode ser ligada a uma aula da sala; sem ela, é avulsa.
		this.aula = Objects.requireNonNull(aula);
	}

	private static String validarTitulo(String titulo) {
		var texto = Validate.notBlank(titulo, TITULO_EM_BRANCO).strip();
		Validate.isTrue(texto.length() <= TITULO_TAMANHO, TITULO_LONGO);
		return texto;
	}

	/**
	 * Chamada nova (RN001, RN003, RN006 e RN010): aberta agora, por quem está logado, com os alunos
	 * atuais da sala, com o link gerado só se a forma de registro tiver link e, se for o caso, ligada a
	 * uma aula da sala.
	 */
	public static Chamada abrir(SalaIdentificador sala, String titulo, FormaRegistro forma,
			Optional<Integer> limiteHoras, Set<Email> alunos, Email abertaPor, LocalDateTime agora,
			Supplier<CodigoPresenca> gerador, Optional<PostagemIdentificador> aula) {
		Objects.requireNonNull(forma);
		Objects.requireNonNull(agora);
		Objects.requireNonNull(gerador);
		return new Chamada(Optional.empty(), sala, titulo, agora.toLocalDate(), forma, limiteHoras,
				forma.temLink() ? Optional.of(Objects.requireNonNull(gerador.get())) : Optional.empty(), abertaPor, agora, Optional.empty(), false, alunos, List.of(),
				aula);
	}

	private Chamada copiar(String novoTitulo, Optional<LocalDateTime> novoEncerramento, boolean novaCancelada,
			Set<Email> novosAlunos, List<Presenca> novasPresencas) {
		return new Chamada(identificador, sala, novoTitulo, dia, forma, limiteHoras, codigo, abertaPor, abertaEm,
				novoEncerramento, novaCancelada, novosAlunos, novasPresencas, aula);
	}

	public Optional<PostagemIdentificador> getAula() {
		return aula;
	}

	/** RN006: o fim do tempo limite ou, sem limite, das {@value #LIMITE_MAXIMO_HORAS} horas. */
	public LocalDateTime getPrazo() {
		return abertaEm.plusHours(limiteHoras.orElse(LIMITE_MAXIMO_HORAS));
	}

	/** Situação no momento: a chamada aberta fecha sozinha no prazo (RN006). */
	public SituacaoChamada situacaoEm(LocalDateTime agora) {
		Objects.requireNonNull(agora);
		if (cancelada) {
			return SituacaoChamada.CANCELADA;
		}
		return encerradaEm.isPresent() || !agora.isBefore(getPrazo()) ? SituacaoChamada.ENCERRADA
				: SituacaoChamada.ABERTA;
	}

	public boolean abertaEm(LocalDateTime agora) {
		return situacaoEm(agora) == SituacaoChamada.ABERTA;
	}

	/** Quando a chamada foi encerrada, por alguém ou pelo prazo. */
	public Optional<LocalDateTime> encerramentoEm(LocalDateTime agora) {
		if (cancelada || encerradaEm.isPresent()) {
			return encerradaEm;
		}
		return agora.isBefore(getPrazo()) ? Optional.empty() : Optional.of(getPrazo());
	}

	private void validarNaoCancelada() {
		Validate.validState(!cancelada, CANCELADA);
	}

	public boolean presente(Email aluno) {
		return presenca(aluno).isPresent();
	}

	public Optional<Presenca> presenca(Email aluno) {
		Objects.requireNonNull(aluno);
		return presencas.stream().filter(presenca -> presenca.aluno().equals(aluno)).findFirst();
	}

	/** Se o botão "Estou presente" aparece para os alunos (RN013 e RN014). */
	public boolean alunoMarcaPresenca(LocalDateTime agora) {
		return forma.temLink() && abertaEm(agora);
	}

	/** Edição: só o título muda (RN001). */
	public Chamada comTitulo(String novoTitulo) {
		validarNaoCancelada();
		return copiar(validarTitulo(novoTitulo), encerradaEm, cancelada, alunos, presencas);
	}

	/**
	 * RN004, RN005 e RN014: o próprio aluno marca a presença, uma vez, com a chamada pelo link aberta.
	 * Quem é aluno da sala é conferido pelo serviço.
	 */
	public Chamada marcarPeloLink(Email aluno, LocalDateTime agora) {
		validarNaoCancelada();
		Validate.validState(forma.temLink(), SOMENTE_MANUAL);
		Validate.validState(abertaEm(agora), ENCERRADA);
		Validate.validState(!presente(aluno), JA_PRESENTE_LINK);
		return comPresenca(Presenca.peloLink(aluno, agora));
	}

	/** RN007: quem gerencia marca a presença, com a chamada aberta ou encerrada. */
	public Chamada marcarManualmente(Email aluno, Email responsavel, LocalDateTime agora) {
		validarNaoCancelada();
		Validate.validState(!presente(aluno), JA_PRESENTE_MODELO, aluno);
		return comPresenca(Presenca.manual(aluno, responsavel, agora));
	}

	private Chamada comPresenca(Presenca presenca) {
		var novosAlunos = new HashSet<>(alunos);
		novosAlunos.add(presenca.aluno());
		var novasPresencas = new ArrayList<>(presencas);
		novasPresencas.add(presenca);
		return copiar(titulo, encerradaEm, cancelada, novosAlunos, novasPresencas);
	}

	/** RN007: o aluno continua na chamada, agora como ausente. */
	public Chamada retirarPresenca(Email aluno) {
		validarNaoCancelada();
		Validate.validState(presente(aluno), NAO_PRESENTE_MODELO, aluno);
		var novasPresencas = presencas.stream().filter(presenca -> !presenca.aluno().equals(aluno)).toList();
		return copiar(titulo, encerradaEm, cancelada, alunos, novasPresencas);
	}

	/** RN006: depois de encerrada, quem não tem presença fica ausente. */
	public Chamada encerrar(LocalDateTime agora) {
		validarNaoCancelada();
		Validate.validState(abertaEm(agora), ENCERRADA);
		return copiar(titulo, Optional.of(agora), cancelada, alunos, presencas);
	}

	/** RN008: aberta ou encerrada, a chamada cancelada deixa de contar. */
	public Chamada cancelar() {
		Validate.validState(!cancelada, JA_CANCELADA);
		return copiar(titulo, encerradaEm, true, alunos, presencas);
	}

	@Override
	public Optional<ChamadaIdentificador> getIdentificador() {
		return identificador;
	}

	public SalaIdentificador getSala() {
		return sala;
	}

	public String getTitulo() {
		return titulo;
	}

	public LocalDate getDia() {
		return dia;
	}

	public FormaRegistro getForma() {
		return forma;
	}

	public Optional<Integer> getLimiteHoras() {
		return limiteHoras;
	}

	public Optional<CodigoPresenca> getCodigo() {
		return codigo;
	}

	public Email getAbertaPor() {
		return abertaPor;
	}

	public LocalDateTime getAbertaEm() {
		return abertaEm;
	}

	public Optional<LocalDateTime> getEncerradaEm() {
		return encerradaEm;
	}

	public boolean isCancelada() {
		return cancelada;
	}

	public Set<Email> getAlunos() {
		return alunos;
	}

	public List<Presenca> getPresencas() {
		return presencas;
	}
}
