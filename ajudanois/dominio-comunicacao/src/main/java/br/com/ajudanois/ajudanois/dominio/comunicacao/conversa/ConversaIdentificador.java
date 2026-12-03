package br.com.ajudanois.ajudanois.dominio.comunicacao.conversa;

import org.apache.commons.lang3.Validate;

import dev.sauloaraujo.d5.framework.dominio.IIdentificador;
import dev.sauloaraujo.d5.framework.dominio.impl.ObjetoValorStringAbstrato;

/** Identificador artificial da conversa, gerado pelo banco. */
public final class ConversaIdentificador extends ObjetoValorStringAbstrato implements IIdentificador {
	public ConversaIdentificador(String valor) {
		super(Validate.notBlank(valor, "Identificador da conversa em branco"));
	}
}
