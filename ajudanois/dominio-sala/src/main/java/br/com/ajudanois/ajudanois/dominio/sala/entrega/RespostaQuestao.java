package br.com.ajudanois.ajudanois.dominio.sala.entrega;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.TreeSet;

import dev.sauloaraujo.d5.framework.dominio.IObjetoValor;

/**
 * Resposta do aluno a uma questão, na mesma posição da questão na atividade (RN004): as opções
 * marcadas, o texto ou o PDF, conforme o tipo, e os pontos, quando a questão já foi pontuada pelo
 * gabarito ou por quem corrige (RN006 e RN007).
 */
public record RespostaQuestao(Optional<String> texto, Set<Integer> marcadas, Optional<ArquivoPdf> arquivo,
		Optional<BigDecimal> pontos) implements IObjetoValor {
	public RespostaQuestao {
		texto = Objects.requireNonNull(texto).map(String::strip).filter(valor -> !valor.isEmpty());
		marcadas = Collections.unmodifiableSet(new TreeSet<>(Objects.requireNonNull(marcadas)));
		Objects.requireNonNull(arquivo);
		pontos = Objects.requireNonNull(pontos).map(valor -> valor.setScale(2));
	}

	public static RespostaQuestao deTexto(String texto) {
		return new RespostaQuestao(Optional.of(texto), Set.of(), Optional.empty(), Optional.empty());
	}

	public static RespostaQuestao deMarcar(Set<Integer> marcadas) {
		return new RespostaQuestao(Optional.empty(), marcadas, Optional.empty(), Optional.empty());
	}

	public static RespostaQuestao dePdf(ArquivoPdf arquivo) {
		return new RespostaQuestao(Optional.empty(), Set.of(), Optional.of(arquivo), Optional.empty());
	}

	public RespostaQuestao comPontos(BigDecimal novosPontos) {
		return new RespostaQuestao(texto, marcadas, arquivo, Optional.of(novosPontos));
	}

	public boolean pontuada() {
		return pontos.isPresent();
	}
}
