package br.com.ajudanois.ajudanois.dominio.selecao.processoseletivo;

import java.util.HashSet;
import java.util.List;
import java.util.Objects;

import org.apache.commons.lang3.Validate;
import org.jspecify.annotations.Nullable;

import dev.sauloaraujo.d5.framework.dominio.IObjetoValor;

/** Pergunta do formulário de inscrição (RN007, RN008). */
public final class Pergunta implements IObjetoValor {
	public static final int ENUNCIADO_TAMANHO = 300;
	public static final int OPCAO_TAMANHO = 120;
	public static final String ENUNCIADO_EM_BRANCO = "Informe o enunciado da pergunta";
	public static final String ENUNCIADO_LONGO = "O enunciado da pergunta tem no máximo " + ENUNCIADO_TAMANHO
			+ " caracteres";
	public static final String POUCAS_OPCOES = "Perguntas de múltipla escolha e de caixas de seleção têm pelo menos duas opções";
	public static final String OPCAO_EM_BRANCO = "As opções da pergunta não podem ficar em branco";
	public static final String OPCAO_LONGA = "Cada opção tem no máximo " + OPCAO_TAMANHO + " caracteres";
	public static final String OPCAO_REPETIDA = "A pergunta tem opções repetidas";
	public static final String OPCOES_INDEVIDAS = "Só perguntas de múltipla escolha e de caixas de seleção têm opções";

	private final String enunciado;
	private final TipoPergunta tipo;
	private final boolean obrigatoria;
	private final List<String> opcoes;

	public Pergunta(String enunciado, TipoPergunta tipo, boolean obrigatoria, List<String> opcoes) {
		this.enunciado = Validate.notBlank(enunciado, ENUNCIADO_EM_BRANCO).strip();
		Validate.isTrue(this.enunciado.length() <= ENUNCIADO_TAMANHO, ENUNCIADO_LONGO);
		this.tipo = Objects.requireNonNull(tipo);
		this.obrigatoria = obrigatoria;
		Objects.requireNonNull(opcoes);
		var vistas = new HashSet<String>();
		for (var opcao : opcoes) {
			Validate.isTrue(opcao != null && !opcao.isBlank(), OPCAO_EM_BRANCO);
			Validate.isTrue(opcao.strip().length() <= OPCAO_TAMANHO, OPCAO_LONGA);
			Validate.isTrue(vistas.add(opcao.strip().toLowerCase(java.util.Locale.ROOT)), OPCAO_REPETIDA);
		}
		this.opcoes = opcoes.stream().map(String::strip).toList();
		if (tipo.isDeMarcar()) {
			Validate.isTrue(this.opcoes.size() >= 2, POUCAS_OPCOES);
		} else {
			Validate.isTrue(this.opcoes.isEmpty(), OPCOES_INDEVIDAS);
		}
	}

	public String getEnunciado() {
		return enunciado;
	}

	public TipoPergunta getTipo() {
		return tipo;
	}

	public boolean isObrigatoria() {
		return obrigatoria;
	}

	public List<String> getOpcoes() {
		return opcoes;
	}

	@Override
	public boolean equals(@Nullable Object outro) {
		return outro instanceof Pergunta pergunta && pergunta.enunciado.equals(enunciado) && pergunta.tipo == tipo
				&& pergunta.obrigatoria == obrigatoria && pergunta.opcoes.equals(opcoes);
	}

	@Override
	public int hashCode() {
		return Objects.hash(enunciado, tipo, obrigatoria, opcoes);
	}

	@Override
	public String toString() {
		return enunciado;
	}
}
