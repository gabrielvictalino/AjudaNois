package br.com.ajudanois.ajudanois.dominio.sala.atividade;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import org.apache.commons.lang3.Validate;

import br.com.ajudanois.ajudanois.dominio.Email;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.SalaIdentificador;
import dev.sauloaraujo.d5.framework.dominio.IAgregado;

/**
 * Atividade de uma sala (F05), ligada a uma única sala pelo identificador (RN001). Guarda as questões
 * com os pontos e o gabarito (RN002 e RN003), o prazo e as regras de atraso (RN005, RN015 e RN016).
 * O atraso e a penalidade de cada entrega são calculados pelo prazo e pelas regras atuais (RN018).
 */
public final class Atividade implements IAgregado<AtividadeIdentificador> {
	public static final int TITULO_TAMANHO = 120;
	public static final int INSTRUCOES_TAMANHO = 5000;
	public static final int QUESTOES_MAXIMO = 50;
	private static final long SEGUNDOS_DIA = Duration.ofDays(1).toSeconds();

	public static final String TITULO_EM_BRANCO = "Informe o título da atividade";
	public static final String TITULO_LONGO = "O título da atividade tem no máximo " + TITULO_TAMANHO + " caracteres";
	public static final String INSTRUCOES_LONGAS = "As instruções têm no máximo " + INSTRUCOES_TAMANHO + " caracteres";
	public static final String SEM_QUESTOES = "Inclua pelo menos uma questão na atividade";
	public static final String MUITAS_QUESTOES = "A atividade tem no máximo " + QUESTOES_MAXIMO + " questões";
	public static final String PRAZO_FINAL_ANTES = "O prazo final para atrasos precisa ser depois do prazo da atividade";
	public static final String EDICAO_ANTES = "A edição não pode ser anterior à publicação";
	public static final String PRAZO_TERMINOU = "O prazo da atividade terminou";
	public static final String PRAZO_FINAL_TERMINOU = "O prazo final para entregas atrasadas terminou";

	private final Optional<AtividadeIdentificador> identificador;
	private final SalaIdentificador sala;
	private final Email autor;
	private final String titulo;
	private final Optional<String> instrucoes;
	private final LocalDateTime prazo;
	private final List<Questao> questoes;
	private final RegraAtraso atraso;
	private final LocalDateTime publicadaEm;
	private final Optional<LocalDateTime> editadaEm;

	public Atividade(Optional<AtividadeIdentificador> identificador, SalaIdentificador sala, Email autor, String titulo,
			Optional<String> instrucoes, LocalDateTime prazo, List<Questao> questoes, RegraAtraso atraso,
			LocalDateTime publicadaEm, Optional<LocalDateTime> editadaEm) {
		this.identificador = Objects.requireNonNull(identificador);
		this.sala = Objects.requireNonNull(sala);
		this.autor = Objects.requireNonNull(autor);
		this.titulo = validarTitulo(titulo);
		this.instrucoes = Objects.requireNonNull(instrucoes).map(String::strip).filter(texto -> !texto.isEmpty());
		this.instrucoes.ifPresent(texto -> Validate.isTrue(texto.length() <= INSTRUCOES_TAMANHO, INSTRUCOES_LONGAS));
		this.prazo = Objects.requireNonNull(prazo).withSecond(0).withNano(0);
		Validate.isTrue(questoes != null && !questoes.isEmpty(), SEM_QUESTOES);
		Validate.isTrue(questoes.size() <= QUESTOES_MAXIMO, MUITAS_QUESTOES);
		this.questoes = List.copyOf(questoes);
		this.atraso = Objects.requireNonNull(atraso);
		this.atraso.prazoFinal().ifPresent(prazoFinal -> Validate.isTrue(prazoFinal.isAfter(this.prazo), PRAZO_FINAL_ANTES));
		this.publicadaEm = Objects.requireNonNull(publicadaEm);
		this.editadaEm = Objects.requireNonNull(editadaEm);
		this.editadaEm.ifPresent(momento -> Validate.isTrue(!momento.isBefore(publicadaEm), EDICAO_ANTES));
	}

	private static String validarTitulo(String titulo) {
		var texto = Validate.notBlank(titulo, TITULO_EM_BRANCO).strip();
		Validate.isTrue(texto.length() <= TITULO_TAMANHO, TITULO_LONGO);
		return texto;
	}

	/** Atividade nova, publicada agora por quem está logado (RN001). */
	public static Atividade publicar(SalaIdentificador sala, String titulo, Optional<String> instrucoes,
			LocalDateTime prazo, List<Questao> questoes, RegraAtraso atraso, Email autor, LocalDateTime agora) {
		return new Atividade(Optional.empty(), sala, autor, titulo, instrucoes, prazo, questoes, atraso, agora,
				Optional.empty());
	}

	/** Edição (RN009, RN017 e RN018): o que pode mudar é conferido pelo serviço. */
	public Atividade editada(String novoTitulo, Optional<String> novasInstrucoes, LocalDateTime novoPrazo,
			List<Questao> novasQuestoes, RegraAtraso novoAtraso, LocalDateTime agora) {
		return new Atividade(identificador, sala, autor, novoTitulo, novasInstrucoes, novoPrazo, novasQuestoes,
				novoAtraso, publicadaEm, Optional.of(agora));
	}

	/** As questões na ordem, com o número de cada uma. */
	public List<QuestaoNumerada> questoesNumeradas() {
		var numeradas = new ArrayList<QuestaoNumerada>();
		for (var indice = 0; indice < questoes.size(); indice++) {
			numeradas.add(new QuestaoNumerada(indice, questoes.get(indice)));
		}
		return List.copyOf(numeradas);
	}

	public int quantidadeQuestoes() {
		return questoes.size();
	}

	public Questao questao(int indice) {
		Validate.validIndex(questoes, indice, "A questão %d não existe na atividade", indice + 1);
		return questoes.get(indice);
	}

	/** RN002. */
	public BigDecimal totalPontos() {
		return questoes.stream().map(Questao::getPontos).reduce(BigDecimal.ZERO, BigDecimal::add);
	}

	/** RN006: a nota sai na entrega quando todas as questões são de marcar. */
	public boolean correcaoAutomatica() {
		return questoes.stream().allMatch(Questao::deMarcar);
	}

	/** RN005 e RN018: atrasada é a entrega feita depois do prazo atual. */
	public boolean atrasada(LocalDateTime entregueEm) {
		return Objects.requireNonNull(entregueEm).isAfter(prazo);
	}

	/** RN015: cada período de 24 horas iniciado depois do prazo conta como um dia. */
	public long diasAtraso(LocalDateTime entregueEm) {
		if (!atrasada(entregueEm)) {
			return 0;
		}
		var segundos = Duration.between(prazo, entregueEm).toSeconds();
		return (segundos + SEGUNDOS_DIA - 1) / SEGUNDOS_DIA;
	}

	/** Se o prazo normal terminou (RN010): quem não entregou fica "Não entregue". */
	public boolean prazoTerminou(LocalDateTime agora) {
		return Objects.requireNonNull(agora).isAfter(prazo);
	}

	/** RN005 e RN016: se uma entrega feita agora é recebida. */
	public boolean aceitaEntregaEm(LocalDateTime agora) {
		if (!prazoTerminou(agora)) {
			return true;
		}
		return atraso.aceita() && atraso.prazoFinal().map(prazoFinal -> !agora.isAfter(prazoFinal)).orElse(true);
	}

	/** RN005 e RN016, com a mensagem de cada caso. */
	public void validarEntregaEm(LocalDateTime agora) {
		if (!prazoTerminou(agora)) {
			return;
		}
		Validate.validState(atraso.aceita(), PRAZO_TERMINOU);
		atraso.prazoFinal().ifPresent(prazoFinal -> Validate.validState(!agora.isAfter(prazoFinal), PRAZO_FINAL_TERMINOU));
	}

	/**
	 * RN002 e RN015: a nota pelos pontos obtidos (obtidos ÷ total × 10, duas casas) e, na entrega
	 * atrasada, a penalidade atual.
	 */
	public Nota nota(BigDecimal pontosObtidos, LocalDateTime entregueEm) {
		Objects.requireNonNull(pontosObtidos);
		var calculada = pontosObtidos.multiply(BigDecimal.TEN).divide(totalPontos(), 2, RoundingMode.HALF_UP);
		var dias = diasAtraso(entregueEm);
		var valor = dias > 0 ? atraso.aplicar(calculada, dias) : calculada;
		valor = valor.setScale(2, RoundingMode.HALF_UP);
		return new Nota(calculada, calculada.subtract(valor), valor, dias);
	}

	@Override
	public Optional<AtividadeIdentificador> getIdentificador() {
		return identificador;
	}

	public SalaIdentificador getSala() {
		return sala;
	}

	public Email getAutor() {
		return autor;
	}

	public String getTitulo() {
		return titulo;
	}

	public Optional<String> getInstrucoes() {
		return instrucoes;
	}

	public LocalDateTime getPrazo() {
		return prazo;
	}

	public List<Questao> getQuestoes() {
		return questoes;
	}

	public RegraAtraso getAtraso() {
		return atraso;
	}

	public LocalDateTime getPublicadaEm() {
		return publicadaEm;
	}

	public Optional<LocalDateTime> getEditadaEm() {
		return editadaEm;
	}
}
