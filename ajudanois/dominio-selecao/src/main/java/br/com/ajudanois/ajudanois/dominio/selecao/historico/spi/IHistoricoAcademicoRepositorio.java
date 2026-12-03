package br.com.ajudanois.ajudanois.dominio.selecao.historico.spi;

import java.util.Optional;

import br.com.ajudanois.ajudanois.dominio.Email;
import br.com.ajudanois.ajudanois.dominio.selecao.historico.HistoricoAcademico;
import dev.sauloaraujo.d5.framework.dominio.spi.IAgregadoRepositorio;

public interface IHistoricoAcademicoRepositorio extends IAgregadoRepositorio<Email, HistoricoAcademico> {
	/** RN003: matrícula do aluno informada no primeiro acesso (F09). */
	Optional<String> buscarMatricula(Email aluno);
}
