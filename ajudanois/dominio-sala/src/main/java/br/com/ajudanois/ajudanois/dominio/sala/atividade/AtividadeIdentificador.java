package br.com.ajudanois.ajudanois.dominio.sala.atividade;

import org.apache.commons.lang3.Validate;

import dev.sauloaraujo.d5.framework.dominio.IIdentificador;
import dev.sauloaraujo.d5.framework.dominio.impl.ObjetoValorStringAbstrato;

/** Identificador artificial da atividade, gerado pelo banco. */
public final class AtividadeIdentificador extends ObjetoValorStringAbstrato implements IIdentificador {
	public AtividadeIdentificador(String valor) {
		super(Validate.notBlank(valor, "Identificador da atividade em branco"));
	}
}
