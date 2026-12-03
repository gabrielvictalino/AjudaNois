package br.com.ajudanois.ajudanois.dominio.certificacao.assinatura;

import org.apache.commons.lang3.Validate;

import dev.sauloaraujo.d5.framework.dominio.IIdentificador;
import dev.sauloaraujo.d5.framework.dominio.impl.ObjetoValorStringAbstrato;

/** Identificador artificial da assinatura, gerado pelo banco de dados. */
public final class AssinaturaIdentificador extends ObjetoValorStringAbstrato implements IIdentificador {
	public AssinaturaIdentificador(String valor) {
		super(Validate.notBlank(valor, "Identificador da assinatura em branco"));
	}
}
