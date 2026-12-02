package br.com.ajudanois.ajudanois.aplicacao.administrativo.materia;

import br.com.ajudanois.ajudanois.aplicacao.administrativo.materia.spi.IMateriaAplicacaoRepositorio;
import br.com.ajudanois.ajudanois.dominio.administrativo.materia.Materia;
import br.com.ajudanois.ajudanois.dominio.administrativo.materia.MateriaAutorizacoes;
import br.com.ajudanois.ajudanois.dominio.administrativo.materia.MateriaIdentificador;
import br.com.ajudanois.ajudanois.dominio.administrativo.materia.MateriaServico;
import dev.sauloaraujo.d5.framework.aplicacao.impl.AgregadoAplicacaoServicoAbstrato;

public final class MateriaAplicacaoServico extends
		AgregadoAplicacaoServicoAbstrato<MateriaIdentificador, Materia, MateriaAutorizacoes, MateriaProjecao, MateriaConsulta> {
	public MateriaAplicacaoServico(IMateriaAplicacaoRepositorio repositorio, MateriaServico servico) {
		super(repositorio, servico);
	}
}
