package br.com.ajudanois.ajudanois.dominio.selecao.processoseletivo;

import org.apache.commons.lang3.Validate;

import dev.sauloaraujo.d5.framework.dominio.IIdentificador;
import dev.sauloaraujo.d5.framework.dominio.impl.ObjetoValorStringAbstrato;

/** Identificador artificial do processo seletivo, gerado pelo banco. */
public final class ProcessoSeletivoIdentificador extends ObjetoValorStringAbstrato implements IIdentificador {
	public ProcessoSeletivoIdentificador(String valor) {
		super(Validate.notBlank(valor, "Identificador do processo seletivo em branco"));
	}
}
