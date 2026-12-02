package br.com.ajudanois.ajudanois.dominio.administrativo.materia;

import org.apache.commons.lang3.Validate;

import dev.sauloaraujo.d5.framework.dominio.IIdentificador;
import dev.sauloaraujo.d5.framework.dominio.impl.ObjetoValorStringAbstrato;

/** Identificador artificial da matéria, gerado pelo banco. O código pode mudar (RN004); ele não. */
public final class MateriaIdentificador extends ObjetoValorStringAbstrato implements IIdentificador {
	public MateriaIdentificador(String valor) {
		super(Validate.notBlank(valor, "Identificador da matéria em branco"));
	}
}
