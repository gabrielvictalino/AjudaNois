package br.com.ajudanois.ajudanois.dominio.sala.relatoriomonitoria;

import org.apache.commons.lang3.Validate;

import dev.sauloaraujo.d5.framework.dominio.IIdentificador;
import dev.sauloaraujo.d5.framework.dominio.impl.ObjetoValorStringAbstrato;

/** Identificador artificial do relatório de monitoria, gerado pelo banco de dados. */
public final class RelatorioMonitoriaIdentificador extends ObjetoValorStringAbstrato implements IIdentificador {
	public RelatorioMonitoriaIdentificador(String valor) {
		super(Validate.notBlank(valor, "Identificador do relatório de monitoria em branco"));
	}
}
