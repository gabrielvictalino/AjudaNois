package br.com.ajudanois.ajudanois.dominio.sala.tipopostagem;

import org.apache.commons.lang3.Validate;

import dev.sauloaraujo.d5.framework.dominio.IIdentificador;
import dev.sauloaraujo.d5.framework.dominio.impl.ObjetoValorStringAbstrato;

/** Identificador artificial do tipo de postagem, gerado pelo banco de dados. */
public final class TipoPostagemIdentificador extends ObjetoValorStringAbstrato implements IIdentificador {
	public TipoPostagemIdentificador(String valor) {
		super(Validate.notBlank(valor, "Identificador do tipo de postagem em branco"));
	}
}
