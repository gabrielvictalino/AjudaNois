package br.com.ajudanois.ajudanois.dominio.comunicacao.mensagem;

import java.util.Arrays;
import java.util.Objects;

import org.apache.commons.lang3.Validate;
import org.jspecify.annotations.Nullable;

import dev.sauloaraujo.d5.framework.dominio.IObjetoValor;

/**
 * O arquivo anexado à mensagem: um só, de qualquer formato, com até 10 MB (RN005). O conteúdo é
 * lido por {@link #conteudo()}, e não por um getter, para não ir junto quando a mensagem é mostrada.
 */
public final class AnexoMensagem implements IObjetoValor {
	public static final int NOME_TAMANHO = 200;
	public static final int TIPO_TAMANHO = 100;
	public static final long TAMANHO_MAXIMO = 10L * 1024 * 1024;
	public static final String TIPO_PADRAO = "application/octet-stream";

	public static final String SEM_NOME = "Informe o nome do anexo";
	public static final String NOME_LONGO = "O nome do anexo tem no máximo " + NOME_TAMANHO + " caracteres";
	public static final String VAZIO = "O anexo está vazio";
	public static final String GRANDE = "O anexo tem no máximo 10 MB";

	private final String nome;
	private final String tipoConteudo;
	private final byte[] conteudo;

	public AnexoMensagem(String nome, String tipoConteudo, byte[] conteudo) {
		this.nome = Validate.notBlank(nome, SEM_NOME).strip();
		Validate.isTrue(this.nome.length() <= NOME_TAMANHO, NOME_LONGO);
		var tipo = Objects.requireNonNull(tipoConteudo).strip();
		this.tipoConteudo = tipo.isEmpty() || tipo.length() > TIPO_TAMANHO ? TIPO_PADRAO : tipo;
		Objects.requireNonNull(conteudo);
		Validate.isTrue(conteudo.length > 0, VAZIO);
		Validate.isTrue(conteudo.length <= TAMANHO_MAXIMO, GRANDE);
		this.conteudo = conteudo.clone();
	}

	public String getNome() {
		return nome;
	}

	public String getTipoConteudo() {
		return tipoConteudo;
	}

	public long getTamanhoEmBytes() {
		return conteudo.length;
	}

	/** Imagens e PDFs têm prévia (RN005). */
	public boolean isTemPrevia() {
		return tipoConteudo.startsWith("image/") || tipoConteudo.equals("application/pdf");
	}

	public byte[] conteudo() {
		return conteudo.clone();
	}

	@Override
	public boolean equals(@Nullable Object objeto) {
		return objeto instanceof AnexoMensagem outro && nome.equals(outro.nome)
				&& tipoConteudo.equals(outro.tipoConteudo) && Arrays.equals(conteudo, outro.conteudo);
	}

	@Override
	public int hashCode() {
		return Objects.hash(nome, tipoConteudo, Arrays.hashCode(conteudo));
	}

	@Override
	public String toString() {
		return nome;
	}
}
