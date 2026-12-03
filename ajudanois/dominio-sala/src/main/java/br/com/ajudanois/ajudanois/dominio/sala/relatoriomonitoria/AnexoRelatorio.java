package br.com.ajudanois.ajudanois.dominio.sala.relatoriomonitoria;

import java.util.Arrays;
import java.util.Objects;

import org.apache.commons.lang3.Validate;
import org.jspecify.annotations.Nullable;

import dev.sauloaraujo.d5.framework.dominio.IObjetoValor;

/** Arquivo anexado ao relatório: um PDF ou uma imagem de até 10 MB (RN003). */
public record AnexoRelatorio(String nome, String tipoConteudo, byte[] conteudo) implements IObjetoValor {
	public static final int NOME_TAMANHO = 255;
	public static final int TIPO_CONTEUDO_TAMANHO = 100;
	public static final int TAMANHO_MAXIMO = 10 * 1024 * 1024;

	public static final String SEM_NOME = "Informe o nome do arquivo";
	public static final String NOME_LONGO = "O nome do arquivo tem no máximo " + NOME_TAMANHO + " caracteres";
	public static final String TIPO_INVALIDO = "O anexo do relatório deve ser um PDF ou uma imagem";
	public static final String VAZIO = "O arquivo está vazio";
	public static final String GRANDE = "Cada anexo tem no máximo 10 MB";

	public AnexoRelatorio {
		nome = Validate.notBlank(nome, SEM_NOME).strip();
		Validate.isTrue(nome.length() <= NOME_TAMANHO, NOME_LONGO);
		tipoConteudo = Validate.notBlank(tipoConteudo, TIPO_INVALIDO).strip().toLowerCase();
		Validate.isTrue(tipoConteudo.length() <= TIPO_CONTEUDO_TAMANHO, TIPO_INVALIDO);
		Validate.isTrue(tipoConteudo.equals("application/pdf") || tipoConteudo.startsWith("image/"), TIPO_INVALIDO);
		Objects.requireNonNull(conteudo, VAZIO);
		Validate.isTrue(conteudo.length > 0, VAZIO);
		Validate.isTrue(conteudo.length <= TAMANHO_MAXIMO, GRANDE);
		conteudo = conteudo.clone();
	}

	@Override
	public byte[] conteudo() {
		return conteudo.clone();
	}

	public long tamanhoEmBytes() {
		return conteudo.length;
	}

	@Override
	public boolean equals(@Nullable Object objeto) {
		return objeto instanceof AnexoRelatorio outro && nome.equals(outro.nome)
				&& tipoConteudo.equals(outro.tipoConteudo) && Arrays.equals(conteudo, outro.conteudo);
	}

	@Override
	public int hashCode() {
		return Objects.hash(nome, tipoConteudo, Arrays.hashCode(conteudo));
	}

	@Override
	public String toString() {
		return nome + " (" + conteudo.length + " bytes)";
	}
}
