package br.com.ajudanois.ajudanois.dominio.certificacao.configuracaohoras;

import org.apache.commons.lang3.Validate;

import dev.sauloaraujo.d5.framework.dominio.IIdentificador;
import dev.sauloaraujo.d5.framework.dominio.impl.ObjetoValorStringAbstrato;

/** Identificador artificial da configuração de horas, gerado pelo banco de dados. */
public final class ConfiguracaoHorasIdentificador extends ObjetoValorStringAbstrato implements IIdentificador {
	public ConfiguracaoHorasIdentificador(String valor) {
		super(Validate.notBlank(valor, "Identificador da configuração de horas em branco"));
	}
}
