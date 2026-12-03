package br.com.ajudanois.ajudanois.dominio.comunicacao.mensagem;

import org.apache.commons.lang3.Validate;

import dev.sauloaraujo.d5.framework.dominio.IIdentificador;
import dev.sauloaraujo.d5.framework.dominio.impl.ObjetoValorStringAbstrato;

/** Identificador artificial da mensagem, gerado pelo banco. */
public final class MensagemIdentificador extends ObjetoValorStringAbstrato implements IIdentificador {
	public MensagemIdentificador(String valor) {
		super(Validate.notBlank(valor, "Identificador da mensagem em branco"));
	}
}
