package br.com.ajudanois.ajudanois.dominio.sala.entrega;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

import org.apache.commons.lang3.Validate;

import br.com.ajudanois.ajudanois.dominio.Email;
import br.com.ajudanois.ajudanois.dominio.sala.atividade.Atividade;
import br.com.ajudanois.ajudanois.dominio.sala.atividade.AtividadeIdentificador;
import br.com.ajudanois.ajudanois.dominio.sala.atividade.Nota;
import br.com.ajudanois.ajudanois.dominio.sala.atividade.Questao;
import br.com.ajudanois.ajudanois.dominio.sala.atividade.TipoQuestao;
import dev.sauloaraujo.d5.framework.dominio.IAgregado;

/**
 * A entrega única de um aluno numa atividade (RN004) e a sua correção (RN006 a RN008). Há uma resposta
 * por questão, na ordem das questões. As de marcar são pontuadas pelo gabarito na entrega; as escritas e
 * as de PDF, por quem corrige. A nota sai quando todas as questões têm pontos.
 */
public final class Entrega implements IAgregado<EntregaIdentificador> {
	public static final int COMENTARIO_TAMANHO = 2000;

	public static final String RESPONDA_TODAS = "Responda todas as questões da atividade";
	public static final String MARQUE_UMA = "Na questão %d, marque uma alternativa";
	public static final String MARQUE_PELO_MENOS_UMA = "Na questão %d, marque pelo menos uma alternativa";
	public static final String ALTERNATIVA_INEXISTENTE = "Na questão %d, a alternativa marcada não existe";
	public static final String RESPONDA_QUESTAO = "Responda a questão %d";
	public static final String RESPOSTA_LONGA = "A resposta da questão %d tem no máximo %d caracteres";
	public static final String ENVIE_PDF = "Envie o PDF da questão %d";
	public static final String PELO_GABARITO = "A questão %d é corrigida pelo gabarito";
	public static final String PONTOS_FORA = "Os pontos da questão %d vão de 0 a %s";
	public static final String PONTOS_CASAS = "Os pontos têm no máximo duas casas decimais";
	public static final String COMENTARIO_LONGO = "O comentário de correção tem no máximo " + COMENTARIO_TAMANHO
			+ " caracteres";
	public static final String CORRECAO_VAZIA = "Informe os pontos de pelo menos uma questão ou o comentário";
	public static final String CORRECAO_ANTES = "A correção não pode ser anterior à entrega";

	private final Optional<EntregaIdentificador> identificador;
	private final AtividadeIdentificador atividade;
	private final Email aluno;
	private final LocalDateTime entregueEm;
	private final List<RespostaQuestao> respostas;
	private final Optional<String> comentario;
	private final Optional<LocalDateTime> corrigidaEm;

	public Entrega(Optional<EntregaIdentificador> identificador, AtividadeIdentificador atividade, Email aluno,
			LocalDateTime entregueEm, List<RespostaQuestao> respostas, Optional<String> comentario,
			Optional<LocalDateTime> corrigidaEm) {
		this.identificador = Objects.requireNonNull(identificador);
		this.atividade = Objects.requireNonNull(atividade);
		this.aluno = Objects.requireNonNull(aluno);
		this.entregueEm = Objects.requireNonNull(entregueEm);
		Validate.isTrue(respostas != null && !respostas.isEmpty(), RESPONDA_TODAS);
		this.respostas = List.copyOf(respostas);
		this.comentario = Objects.requireNonNull(comentario).map(String::strip).filter(texto -> !texto.isEmpty());
		this.comentario.ifPresent(texto -> Validate.isTrue(texto.length() <= COMENTARIO_TAMANHO, COMENTARIO_LONGO));
		this.corrigidaEm = Objects.requireNonNull(corrigidaEm);
		this.corrigidaEm.ifPresent(momento -> Validate.isTrue(!momento.isBefore(entregueEm), CORRECAO_ANTES));
	}

	/**
	 * RN004 e RN006: a entrega do aluno, agora, com uma resposta para cada questão. As de marcar já
	 * saem pontuadas; se todas forem de marcar, a nota sai na hora.
	 */
	public static Entrega entregar(Atividade atividade, Email aluno, List<RespostaQuestao> respostas,
			LocalDateTime agora) {
		Objects.requireNonNull(atividade);
		Objects.requireNonNull(respostas);
		Objects.requireNonNull(agora);
		Validate.isTrue(respostas.size() == atividade.quantidadeQuestoes(), RESPONDA_TODAS);
		var normalizadas = new ArrayList<RespostaQuestao>();
		for (var iterador = atividade.percorrerQuestoes(); iterador.hasNext();) {
			var atual = iterador.next();
			var resposta = Objects.requireNonNull(respostas.get(atual.indice()), RESPONDA_TODAS);
			normalizadas.add(normalizar(atual.questao(), atual.numero(), resposta));
		}
		var todasPontuadas = normalizadas.stream().allMatch(RespostaQuestao::pontuada);
		return new Entrega(Optional.empty(), atividade.getIdentificador().orElseThrow(), aluno, agora, normalizadas,
				Optional.empty(), todasPontuadas ? Optional.of(agora) : Optional.empty());
	}

	/** Confere a resposta pelo tipo da questão e guarda só o que vale para ele. */
	private static RespostaQuestao normalizar(Questao questao, int numero, RespostaQuestao resposta) {
		var tipo = questao.getTipo();
		if (tipo.isDeMarcar()) {
			var marcadas = resposta.marcadas();
			if (tipo == TipoQuestao.MULTIPLA_ESCOLHA) {
				Validate.isTrue(marcadas.size() == 1, MARQUE_UMA, numero);
			} else {
				Validate.isTrue(!marcadas.isEmpty(), MARQUE_PELO_MENOS_UMA, numero);
			}
			marcadas.forEach(indice -> Validate.isTrue(indice >= 0 && indice < questao.getOpcoes().size(),
					ALTERNATIVA_INEXISTENTE, numero));
			return RespostaQuestao.deMarcar(marcadas).comPontos(questao.pontosPeloGabarito(marcadas));
		}
		if (tipo == TipoQuestao.ENVIO_PDF) {
			Validate.isTrue(resposta.arquivo().isPresent(), ENVIE_PDF, numero);
			return RespostaQuestao.dePdf(resposta.arquivo().get());
		}
		var texto = resposta.texto().orElse("");
		Validate.isTrue(!texto.isEmpty(), RESPONDA_QUESTAO, numero);
		Validate.isTrue(texto.length() <= tipo.tamanhoResposta(), RESPOSTA_LONGA, numero, tipo.tamanhoResposta());
		return RespostaQuestao.deTexto(texto);
	}

	/**
	 * RN007 e RN008: quem gerencia dá os pontos das questões escritas e de PDF, de zero até o valor de
	 * cada uma (as chaves são as posições das questões, começando em 0), e o comentário. A correção pode
	 * ser feita aos poucos e revisada depois de concluída.
	 */
	public Entrega corrigir(Atividade atividade, Map<Integer, BigDecimal> pontos, Optional<String> novoComentario,
			LocalDateTime agora) {
		Objects.requireNonNull(atividade);
		Objects.requireNonNull(pontos);
		Objects.requireNonNull(novoComentario);
		Objects.requireNonNull(agora);
		Validate.isTrue(!pontos.isEmpty() || novoComentario.filter(texto -> !texto.isBlank()).isPresent(),
				CORRECAO_VAZIA);
		var novas = new ArrayList<>(respostas);
		pontos.forEach((indice, valor) -> {
			var questao = atividade.questao(indice);
			var numero = indice + 1;
			Validate.isTrue(!questao.deMarcar(), PELO_GABARITO, numero);
			Objects.requireNonNull(valor);
			Validate.isTrue(valor.signum() >= 0 && valor.compareTo(questao.getPontos()) <= 0, PONTOS_FORA, numero,
					questao.getPontos().stripTrailingZeros().toPlainString().replace('.', ','));
			Validate.isTrue(valor.stripTrailingZeros().scale() <= 2, PONTOS_CASAS);
			novas.set(indice, novas.get(indice).comPontos(valor));
		});
		var completa = novas.stream().allMatch(RespostaQuestao::pontuada);
		return new Entrega(identificador, this.atividade, aluno, entregueEm, novas, novoComentario,
				completa ? Optional.of(agora) : Optional.empty());
	}

	/** RN007: a nota é liberada quando todas as questões têm pontos. */
	public boolean corrigida() {
		return respostas.stream().allMatch(RespostaQuestao::pontuada);
	}

	public SituacaoEntrega situacao() {
		return corrigida() ? SituacaoEntrega.CORRIGIDA : SituacaoEntrega.AGUARDANDO_CORRECAO;
	}

	public BigDecimal pontosObtidos() {
		return respostas.stream().map(resposta -> resposta.pontos().orElse(BigDecimal.ZERO)).reduce(BigDecimal.ZERO,
				BigDecimal::add);
	}

	/** RN002 e RN015: a nota, só depois de corrigida, com a penalidade atual da atividade. */
	public Optional<Nota> nota(Atividade atividade) {
		Objects.requireNonNull(atividade);
		Validate.isTrue(atividade.getIdentificador().equals(Optional.of(this.atividade)),
				"A entrega é de outra atividade");
		return corrigida() ? Optional.of(atividade.nota(pontosObtidos(), entregueEm)) : Optional.empty();
	}

	@Override
	public Optional<EntregaIdentificador> getIdentificador() {
		return identificador;
	}

	public AtividadeIdentificador getAtividade() {
		return atividade;
	}

	public Email getAluno() {
		return aluno;
	}

	public LocalDateTime getEntregueEm() {
		return entregueEm;
	}

	public List<RespostaQuestao> getRespostas() {
		return respostas;
	}

	public Optional<String> getComentario() {
		return comentario;
	}

	public Optional<LocalDateTime> getCorrigidaEm() {
		return corrigidaEm;
	}
}
