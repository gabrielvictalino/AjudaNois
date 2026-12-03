package br.com.ajudanois.ajudanois.dominio.sala.entrega;

import org.apache.commons.lang3.Validate;

import dev.sauloaraujo.d5.framework.dominio.IIdentificador;
import dev.sauloaraujo.d5.framework.dominio.impl.ObjetoValorStringAbstrato;

/** Identificador artificial da entrega, gerado pelo banco. */
public final class EntregaIdentificador extends ObjetoValorStringAbstrato implements IIdentificador {
	public EntregaIdentificador(String valor) {
		super(Validate.notBlank(valor, "Identificador da entrega em branco"));
	}
}
