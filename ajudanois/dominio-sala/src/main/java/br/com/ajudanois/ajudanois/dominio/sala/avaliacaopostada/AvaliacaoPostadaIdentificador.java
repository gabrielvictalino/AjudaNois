package br.com.ajudanois.ajudanois.dominio.sala.avaliacaopostada;

import org.apache.commons.lang3.Validate;

import dev.sauloaraujo.d5.framework.dominio.IIdentificador;
import dev.sauloaraujo.d5.framework.dominio.impl.ObjetoValorStringAbstrato;

/** Identificador artificial da avaliação postada, gerado pelo banco de dados. */
public final class AvaliacaoPostadaIdentificador extends ObjetoValorStringAbstrato implements IIdentificador {
	public AvaliacaoPostadaIdentificador(String valor) {
		super(Validate.notBlank(valor, "Identificador da avaliação postada em branco"));
	}
}
