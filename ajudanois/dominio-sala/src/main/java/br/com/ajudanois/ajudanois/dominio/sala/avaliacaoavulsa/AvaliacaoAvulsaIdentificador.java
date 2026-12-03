package br.com.ajudanois.ajudanois.dominio.sala.avaliacaoavulsa;

import org.apache.commons.lang3.Validate;

import dev.sauloaraujo.d5.framework.dominio.IIdentificador;
import dev.sauloaraujo.d5.framework.dominio.impl.ObjetoValorStringAbstrato;

/** Identificador artificial da avaliação avulsa, gerado pelo banco de dados. */
public final class AvaliacaoAvulsaIdentificador extends ObjetoValorStringAbstrato implements IIdentificador {
	public AvaliacaoAvulsaIdentificador(String valor) {
		super(Validate.notBlank(valor, "Identificador da avaliação avulsa em branco"));
	}
}
