package br.com.ajudanois.ajudanois.dominio.comunicacao.notificacao;

import org.apache.commons.lang3.Validate;

import dev.sauloaraujo.d5.framework.dominio.IIdentificador;
import dev.sauloaraujo.d5.framework.dominio.impl.ObjetoValorStringAbstrato;

/** Identificador artificial do e-mail enviado, gerado pelo banco. */
public final class NotificacaoIdentificador extends ObjetoValorStringAbstrato implements IIdentificador {
	public NotificacaoIdentificador(String valor) {
		super(Validate.notBlank(valor, "Identificador do e-mail em branco"));
	}
}
