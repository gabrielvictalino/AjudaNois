package br.com.ajudanois.ajudanois.dominio.sala.atividade;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;
import java.util.TreeSet;

import org.apache.commons.lang3.Validate;
import org.jspecify.annotations.Nullable;

import dev.sauloaraujo.d5.framework.dominio.IObjetoValor;

/**
 * Questão da atividade (RN002 e RN003). As questões de marcar têm pelo menos duas opções e o
 * gabarito, pelo índice das opções corretas (começando em 0); a múltipla escolha tem exatamente uma
 * correta. As escritas e as de PDF não têm opções nem gabarito.
 */
public final class Questao implements IObjetoValor {
	public static final int ENUNCIADO_TAMANHO = 1000;
	public static final int OPCAO_TAMANHO = 300;
	public static final int OPCOES_MAXIMO = 10;
	public static final BigDecimal PONTOS_MAXIMO = new BigDecimal("1000");

	public static final String ENUNCIADO_EM_BRANCO = "Informe o enunciado de cada questão";
	public static final String ENUNCIADO_LONGO = "O enunciado tem no máximo " + ENUNCIADO_TAMANHO + " caracteres";
	public static final String PONTOS_OBRIGATORIOS = "Cada questão precisa valer mais que zero pontos";
	public static final String PONTOS_FORA = "Os pontos da questão têm no máximo duas casas e vão até 1000";
	public static final String POUCAS_OPCOES = "Questões de múltipla escolha e de caixas de seleção têm pelo menos duas opções";
	public static final String MUITAS_OPCOES = "A questão tem no máximo " + OPCOES_MAXIMO + " opções";
	public static final String OPCAO_EM_BRANCO = "As opções da questão não podem ficar em branco";
	public static final String OPCAO_LONGA = "Cada opção tem no máximo " + OPCAO_TAMANHO + " caracteres";
	public static final String OPCAO_REPETIDA = "A questão tem opções repetidas";
	public static final String OPCOES_INDEVIDAS = "Só questões de múltipla escolha e de caixas de seleção têm opções e gabarito";
	public static final String SEM_GABARITO = "Marque o gabarito das questões de marcar";
	public static final String GABARITO_UNICO = "Marque exatamente uma alternativa correta na múltipla escolha";
	public static final String GABARITO_FORA = "O gabarito aponta para uma opção que não existe";

	private final String enunciado;
	private final TipoQuestao tipo;
	private final BigDecimal pontos;
	private final List<String> opcoes;
	private final Set<Integer> gabarito;

	public Questao(String enunciado, TipoQuestao tipo, BigDecimal pontos, List<String> opcoes, Set<Integer> gabarito) {
		this.enunciado = Validate.notBlank(enunciado, ENUNCIADO_EM_BRANCO).strip();
		Validate.isTrue(this.enunciado.length() <= ENUNCIADO_TAMANHO, ENUNCIADO_LONGO);
		this.tipo = Objects.requireNonNull(tipo);
		Validate.isTrue(pontos != null && pontos.signum() > 0, PONTOS_OBRIGATORIOS);
		Validate.isTrue(pontos.compareTo(PONTOS_MAXIMO) <= 0 && pontos.stripTrailingZeros().scale() <= 2, PONTOS_FORA);
		this.pontos = pontos.setScale(2);
		Objects.requireNonNull(opcoes);
		Objects.requireNonNull(gabarito);
		var vistas = new HashSet<String>();
		for (var opcao : opcoes) {
			Validate.isTrue(opcao != null && !opcao.isBlank(), OPCAO_EM_BRANCO);
			Validate.isTrue(opcao.strip().length() <= OPCAO_TAMANHO, OPCAO_LONGA);
			Validate.isTrue(vistas.add(opcao.strip().toLowerCase(Locale.ROOT)), OPCAO_REPETIDA);
		}
		this.opcoes = opcoes.stream().map(String::strip).toList();
		this.gabarito = java.util.Collections.unmodifiableSet(new TreeSet<>(gabarito));
		if (tipo.isDeMarcar()) {
			Validate.isTrue(this.opcoes.size() >= 2, POUCAS_OPCOES);
			Validate.isTrue(this.opcoes.size() <= OPCOES_MAXIMO, MUITAS_OPCOES);
			Validate.isTrue(!this.gabarito.isEmpty(), SEM_GABARITO);
			this.gabarito.forEach(indice -> Validate.isTrue(indice >= 0 && indice < this.opcoes.size(), GABARITO_FORA));
			if (tipo == TipoQuestao.MULTIPLA_ESCOLHA) {
				Validate.isTrue(this.gabarito.size() == 1, GABARITO_UNICO);
			}
		} else {
			Validate.isTrue(this.opcoes.isEmpty() && this.gabarito.isEmpty(), OPCOES_INDEVIDAS);
		}
	}

	/** Questão corrigida pelo gabarito (RN006). */
	public boolean deMarcar() {
		return tipo.isDeMarcar();
	}

	/** RN003: só ganha os pontos quem marca exatamente as alternativas corretas. */
	public boolean acertou(Set<Integer> marcadas) {
		Objects.requireNonNull(marcadas);
		return deMarcar() && gabarito.equals(new TreeSet<>(marcadas));
	}

	/** Os pontos pelo gabarito: o valor da questão ou zero. */
	public BigDecimal pontosPeloGabarito(Set<Integer> marcadas) {
		return acertou(marcadas) ? pontos : BigDecimal.ZERO.setScale(2);
	}

	public String getEnunciado() {
		return enunciado;
	}

	public TipoQuestao getTipo() {
		return tipo;
	}

	public BigDecimal getPontos() {
		return pontos;
	}

	public List<String> getOpcoes() {
		return opcoes;
	}

	public Set<Integer> getGabarito() {
		return gabarito;
	}

	@Override
	public boolean equals(@Nullable Object outro) {
		return outro instanceof Questao questao && questao.enunciado.equals(enunciado) && questao.tipo == tipo
				&& questao.pontos.compareTo(pontos) == 0 && questao.opcoes.equals(opcoes)
				&& questao.gabarito.equals(gabarito);
	}

	@Override
	public int hashCode() {
		return Objects.hash(enunciado, tipo, pontos.stripTrailingZeros(), opcoes, gabarito);
	}

	@Override
	public String toString() {
		return enunciado;
	}
}
