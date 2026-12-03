package br.com.ajudanois.ajudanois.dominio.sala.entrega;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Objects;

import org.apache.commons.lang3.Validate;
import org.jspecify.annotations.Nullable;

import dev.sauloaraujo.d5.framework.dominio.IObjetoValor;

/** PDF enviado como resposta de uma questão de envio de PDF, com até 5 MB (RN004). */
public record ArquivoPdf(String nome, byte[] conteudo) implements IObjetoValor {
	public static final int NOME_TAMANHO = 255;
	public static final int TAMANHO_MAXIMO = 5 * 1024 * 1024;
	public static final String TIPO_CONTEUDO = "application/pdf";
	private static final byte[] ASSINATURA = "%PDF".getBytes(StandardCharsets.US_ASCII);

	public static final String SEM_NOME = "Informe o nome do arquivo";
	public static final String NOME_LONGO = "O nome do arquivo tem no máximo " + NOME_TAMANHO + " caracteres";
	public static final String VAZIO = "O arquivo está vazio";
	public static final String GRANDE = "O PDF tem no máximo 5 MB";
	public static final String NAO_PDF = "O arquivo enviado precisa ser um PDF";

	public ArquivoPdf {
		nome = Validate.notBlank(nome, SEM_NOME).strip();
		Validate.isTrue(nome.length() <= NOME_TAMANHO, NOME_LONGO);
		Objects.requireNonNull(conteudo, VAZIO);
		Validate.isTrue(conteudo.length > 0, VAZIO);
		Validate.isTrue(conteudo.length <= TAMANHO_MAXIMO, GRANDE);
		Validate.isTrue(conteudo.length >= ASSINATURA.length
				&& Arrays.equals(Arrays.copyOf(conteudo, ASSINATURA.length), ASSINATURA), NAO_PDF);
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
		return objeto instanceof ArquivoPdf outro && nome.equals(outro.nome) && Arrays.equals(conteudo, outro.conteudo);
	}

	@Override
	public int hashCode() {
		return Objects.hash(nome, Arrays.hashCode(conteudo));
	}

	@Override
	public String toString() {
		return nome + " (" + conteudo.length + " bytes)";
	}
}
