package br.com.ajudanois.ajudanois.dominio.certificacao.assinatura;

import java.util.Arrays;
import java.util.Objects;

import org.apache.commons.lang3.Validate;
import org.jspecify.annotations.Nullable;

import dev.sauloaraujo.d5.framework.dominio.IObjetoValor;

/** Imagem da assinatura (RN001): PNG ou JPG de até 500 KB. O tipo é conferido pelo conteúdo. */
public final class ImagemAssinatura implements IObjetoValor {
	public static final int TAMANHO_MAXIMO = 500 * 1024;
	public static final String PNG = "image/png";
	public static final String JPG = "image/jpeg";
	public static final String IMAGEM_INVALIDA = "A imagem da assinatura deve ser PNG ou JPG de até 500 KB";

	private static final byte[] INICIO_PNG = { (byte) 0x89, 'P', 'N', 'G' };
	private static final byte[] INICIO_JPG = { (byte) 0xFF, (byte) 0xD8, (byte) 0xFF };

	private final String tipo;
	private final byte[] conteudo;

	public ImagemAssinatura(String tipo, byte[] conteudo) {
		Objects.requireNonNull(conteudo, IMAGEM_INVALIDA);
		Validate.isTrue(conteudo.length > 0 && conteudo.length <= TAMANHO_MAXIMO, IMAGEM_INVALIDA);
		var valido = switch (Objects.requireNonNull(tipo, IMAGEM_INVALIDA)) {
		case PNG -> comecaCom(conteudo, INICIO_PNG);
		case JPG -> comecaCom(conteudo, INICIO_JPG);
		default -> false;
		};
		Validate.isTrue(valido, IMAGEM_INVALIDA);
		this.tipo = tipo;
		this.conteudo = conteudo.clone();
	}

	private static boolean comecaCom(byte[] conteudo, byte[] inicio) {
		return conteudo.length >= inicio.length
				&& Arrays.equals(Arrays.copyOf(conteudo, inicio.length), inicio);
	}

	public String getTipo() {
		return tipo;
	}

	public byte[] getConteudo() {
		return conteudo.clone();
	}

	@Override
	public boolean equals(@Nullable Object objeto) {
		return objeto instanceof ImagemAssinatura outra && tipo.equals(outra.tipo)
				&& Arrays.equals(conteudo, outra.conteudo);
	}

	@Override
	public int hashCode() {
		return 31 * tipo.hashCode() + Arrays.hashCode(conteudo);
	}

	@Override
	public String toString() {
		return tipo + " (" + conteudo.length + " bytes)";
	}
}
