package br.com.ajudanois.ajudanois.dominio.selecao.processoseletivo.spi;

import br.com.ajudanois.ajudanois.dominio.selecao.processoseletivo.ProcessoSeletivo;
import br.com.ajudanois.ajudanois.dominio.selecao.processoseletivo.ProcessoSeletivoIdentificador;
import dev.sauloaraujo.d5.framework.dominio.spi.IAgregadoRepositorio;

/**
 * Repositório dos processos seletivos. As regras que dependem das inscrições usam o repositório da
 * inscrição; as de matéria e sala, os repositórios do subdomínio administrativo.
 */
public interface IProcessoSeletivoRepositorio
		extends IAgregadoRepositorio<ProcessoSeletivoIdentificador, ProcessoSeletivo> {
	/** Quantidade de processos cadastrados, em qualquer situação. */
	long contar();
}
