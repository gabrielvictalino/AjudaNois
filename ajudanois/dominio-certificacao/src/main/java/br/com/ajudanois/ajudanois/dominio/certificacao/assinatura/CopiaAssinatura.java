package br.com.ajudanois.ajudanois.dominio.certificacao.assinatura;

import java.util.Objects;
import java.util.Optional;

import org.apache.commons.lang3.Validate;

import dev.sauloaraujo.d5.framework.dominio.IObjetoValor;

/**
 * Cópia da assinatura usada num certificado (RN002): não muda quando a assinatura do sistema é
 * alterada ou excluída. Sem imagem, o certificado mostra o nome escrito (RN001).
 */
public record CopiaAssinatura(String nome, String cargo, Optional<ImagemAssinatura> imagem) implements IObjetoValor {
	public CopiaAssinatura {
		Validate.notBlank(nome, Assinatura.NOME_EM_BRANCO);
		Validate.notBlank(cargo, Assinatura.CARGO_EM_BRANCO);
		Objects.requireNonNull(imagem);
	}
}
