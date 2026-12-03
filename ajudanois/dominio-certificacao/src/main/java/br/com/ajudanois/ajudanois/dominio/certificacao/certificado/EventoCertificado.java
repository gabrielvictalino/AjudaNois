package br.com.ajudanois.ajudanois.dominio.certificacao.certificado;

import java.time.LocalDateTime;
import java.util.Objects;

import org.apache.commons.lang3.Validate;

import dev.sauloaraujo.d5.framework.dominio.IObjetoValor;

/**
 * Uma linha do histórico do certificado (RN016): o que aconteceu, quando e quem fez. O responsável é
 * o e-mail de quem agiu, ou "Sistema" na geração automática.
 */
public record EventoCertificado(TipoEventoCertificado tipo, LocalDateTime data, String responsavel)
		implements IObjetoValor {
	public static final String SISTEMA = "Sistema";

	public EventoCertificado {
		Objects.requireNonNull(tipo);
		Objects.requireNonNull(data);
		Validate.notBlank(responsavel);
	}
}
