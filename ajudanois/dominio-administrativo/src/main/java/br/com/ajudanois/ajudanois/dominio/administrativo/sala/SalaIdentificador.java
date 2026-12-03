package br.com.ajudanois.ajudanois.dominio.administrativo.sala;

import org.apache.commons.lang3.Validate;

import dev.sauloaraujo.d5.framework.dominio.IIdentificador;
import dev.sauloaraujo.d5.framework.dominio.impl.ObjetoValorStringAbstrato;

/** Identificador artificial da sala, gerado pelo banco. O nome pode repetir (RN002); ele não. */
public final class SalaIdentificador extends ObjetoValorStringAbstrato implements IIdentificador {
	public SalaIdentificador(String valor) {
		super(Validate.notBlank(valor, "Identificador da sala em branco"));
	}
}
