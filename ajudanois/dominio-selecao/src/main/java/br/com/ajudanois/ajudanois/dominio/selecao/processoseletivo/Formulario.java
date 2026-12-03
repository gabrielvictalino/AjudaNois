package br.com.ajudanois.ajudanois.dominio.selecao.processoseletivo;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import org.apache.commons.lang3.Validate;
import org.jspecify.annotations.Nullable;

import dev.sauloaraujo.d5.framework.dominio.IObjetoValor;

/**
 * Formulário de inscrição versionado (RN007 a RN009): cada vez que é salvo, ganha uma nova versão. A
 * versão 0 é o formulário ainda não montado, sem perguntas. As perguntas são percorridas pelo
 * {@link IteradorPerguntas} (padrão Iterator), sem expor a lista.
 */
public final class Formulario implements IObjetoValor, Iterable<Pergunta> {
	public static final String VERSAO_NEGATIVA = "A versão do formulário não pode ser negativa";
	public static final String SEM_PERGUNTAS = "O formulário precisa ter pelo menos uma pergunta";
	public static final String VERSAO_ZERO_COM_PERGUNTAS = "Só o formulário ainda não montado tem a versão 0";

	private final int versao;
	private final List<Pergunta> perguntas;

	public Formulario(int versao, List<Pergunta> perguntas) {
		Validate.isTrue(versao >= 0, VERSAO_NEGATIVA);
		this.versao = versao;
		this.perguntas = List.copyOf(Objects.requireNonNull(perguntas));
		Validate.isTrue(versao > 0 || this.perguntas.isEmpty(), VERSAO_ZERO_COM_PERGUNTAS);
		Validate.isTrue(versao == 0 || !this.perguntas.isEmpty(), SEM_PERGUNTAS);
	}

	/** Formulário do processo recém-criado, ainda não montado (RN007). */
	public static Formulario vazio() {
		return new Formulario(0, List.of());
	}

	/** RN007 e RN009: o formulário salvo de novo ganha a próxima versão. */
	public Formulario salvar(List<Pergunta> novasPerguntas) {
		Objects.requireNonNull(novasPerguntas);
		Validate.isTrue(!novasPerguntas.isEmpty(), SEM_PERGUNTAS);
		return new Formulario(versao + 1, novasPerguntas);
	}

	@Override
	public IteradorPerguntas iterator() {
		return new IteradorPerguntas(perguntas);
	}

	/** Perguntas obrigatórias, percorridas pelo iterador (F03, RN010). */
	public List<Integer> numerosObrigatorios() {
		var numeros = new ArrayList<Integer>();
		for (var iterador = iterator(); iterador.hasNext();) {
			if (iterador.next().isObrigatoria()) {
				numeros.add(iterador.getNumero());
			}
		}
		return numeros;
	}

	public int getVersao() {
		return versao;
	}

	public int getQuantidade() {
		return perguntas.size();
	}

	public boolean isMontado() {
		return versao > 0;
	}

	@Override
	public boolean equals(@Nullable Object outro) {
		return outro instanceof Formulario formulario && formulario.versao == versao
				&& formulario.perguntas.equals(perguntas);
	}

	@Override
	public int hashCode() {
		return Objects.hash(versao, perguntas);
	}

	@Override
	public String toString() {
		return "Formulário versão " + versao;
	}
}
