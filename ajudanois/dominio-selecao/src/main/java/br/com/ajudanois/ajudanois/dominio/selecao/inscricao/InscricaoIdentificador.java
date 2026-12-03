package br.com.ajudanois.ajudanois.dominio.selecao.inscricao;

import org.apache.commons.lang3.Validate;

import dev.sauloaraujo.d5.framework.dominio.IIdentificador;
import dev.sauloaraujo.d5.framework.dominio.impl.ObjetoValorStringAbstrato;

/** Identificador artificial da inscrição, gerado pelo banco. */
public final class InscricaoIdentificador extends ObjetoValorStringAbstrato implements IIdentificador {
	public InscricaoIdentificador(String valor) {
		super(Validate.notBlank(valor, "Identificador da inscrição em branco"));
	}
}
