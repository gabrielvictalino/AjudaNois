package br.com.ajudanois.ajudanois.dominio.administrativo.usuario;

import org.apache.commons.lang3.Validate;

/**
 * Convite de primeiro acesso (F09, RN003). O código vai no link do convite, que vale até a pessoa
 * criar a senha ou a coordenação cancelar o convite.
 */
public record Convite(String codigo) {
	public Convite {
		Validate.notBlank(codigo, "Código do convite em branco");
	}
}
