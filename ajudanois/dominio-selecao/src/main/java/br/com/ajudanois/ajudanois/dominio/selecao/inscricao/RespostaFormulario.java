package br.com.ajudanois.ajudanois.dominio.selecao.inscricao;

import java.util.List;
import java.util.Objects;

import org.apache.commons.lang3.Validate;
import org.jspecify.annotations.Nullable;

import dev.sauloaraujo.d5.framework.dominio.IObjetoValor;

/**
 * Resposta a uma pergunta do formulário, apontada pelo número da pergunta (a partir de 1). Os valores
 * são o texto digitado, as opções marcadas ou o nome do arquivo enviado (F03).
 */
public final class RespostaFormulario implements IObjetoValor {
	public static final int VALOR_TAMANHO = 4000;
	public static final String PERGUNTA_INVALIDA = "O número da pergunta começa em 1";
	public static final String VALOR_LONGO = "Cada resposta tem no máximo " + VALOR_TAMANHO + " caracteres";

	private final int pergunta;
	private final List<String> valores;

	public RespostaFormulario(int pergunta, List<String> valores) {
		Validate.isTrue(pergunta >= 1, PERGUNTA_INVALIDA);
		this.pergunta = pergunta;
		this.valores = Objects.requireNonNull(valores).stream().map(Objects::requireNonNull)
				.filter(valor -> !valor.isBlank()).toList();
		this.valores.forEach(valor -> Validate.isTrue(valor.length() <= VALOR_TAMANHO, VALOR_LONGO));
	}

	public int getPergunta() {
		return pergunta;
	}

	public List<String> getValores() {
		return valores;
	}

	@Override
	public boolean equals(@Nullable Object outro) {
		return outro instanceof RespostaFormulario resposta && resposta.pergunta == pergunta
				&& resposta.valores.equals(valores);
	}

	@Override
	public int hashCode() {
		return Objects.hash(pergunta, valores);
	}

	@Override
	public String toString() {
		return pergunta + ": " + String.join(", ", valores);
	}
}
