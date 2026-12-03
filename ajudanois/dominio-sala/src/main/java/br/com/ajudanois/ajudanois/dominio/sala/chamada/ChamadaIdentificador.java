package br.com.ajudanois.ajudanois.dominio.sala.chamada;

import org.apache.commons.lang3.Validate;

import dev.sauloaraujo.d5.framework.dominio.IIdentificador;
import dev.sauloaraujo.d5.framework.dominio.impl.ObjetoValorStringAbstrato;

/** Identificador artificial da chamada, gerado pelo banco. */
public final class ChamadaIdentificador extends ObjetoValorStringAbstrato implements IIdentificador {
	public ChamadaIdentificador(String valor) {
		super(Validate.notBlank(valor, "Identificador da chamada em branco"));
	}
}
