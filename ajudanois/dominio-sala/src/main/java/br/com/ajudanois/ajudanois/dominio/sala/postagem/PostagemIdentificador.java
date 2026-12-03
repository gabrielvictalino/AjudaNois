package br.com.ajudanois.ajudanois.dominio.sala.postagem;

import org.apache.commons.lang3.Validate;

import dev.sauloaraujo.d5.framework.dominio.IIdentificador;
import dev.sauloaraujo.d5.framework.dominio.impl.ObjetoValorStringAbstrato;

/** Identificador artificial da postagem, gerado pelo banco de dados. */
public final class PostagemIdentificador extends ObjetoValorStringAbstrato implements IIdentificador {
	public PostagemIdentificador(String valor) {
		super(Validate.notBlank(valor, "Identificador da postagem em branco"));
	}
}
