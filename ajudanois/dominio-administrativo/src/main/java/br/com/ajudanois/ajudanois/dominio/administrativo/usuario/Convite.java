package br.com.ajudanois.ajudanois.dominio.administrativo.usuario;

import java.time.LocalDate;
import java.util.Objects;

import org.apache.commons.lang3.Validate;

/**
 * Convite de primeiro acesso (F09, RN003). O código vai no link do convite e o link vale por
 * {@value #DIAS_VALIDADE} dias.
 */
public record Convite(String codigo, LocalDate validade) {
	public static final int DIAS_VALIDADE = 7;

	public Convite {
		Validate.notBlank(codigo, "Código do convite em branco");
		Objects.requireNonNull(validade);
	}

	public static Convite novo(String codigo, LocalDate hoje) {
		return new Convite(codigo, hoje.plusDays(DIAS_VALIDADE));
	}

	public boolean vencido(LocalDate hoje) {
		return hoje.isAfter(validade);
	}
}
