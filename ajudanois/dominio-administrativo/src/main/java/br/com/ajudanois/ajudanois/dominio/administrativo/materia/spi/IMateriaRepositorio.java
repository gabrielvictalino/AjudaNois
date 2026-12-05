package br.com.ajudanois.ajudanois.dominio.administrativo.materia.spi;

import java.util.List;
import java.util.Optional;

import br.com.ajudanois.ajudanois.dominio.Email;
import br.com.ajudanois.ajudanois.dominio.administrativo.materia.Materia;
import br.com.ajudanois.ajudanois.dominio.administrativo.materia.MateriaCodigo;
import br.com.ajudanois.ajudanois.dominio.administrativo.materia.MateriaIdentificador;
import dev.sauloaraujo.d5.framework.dominio.spi.IAgregadoRepositorio;

public interface IMateriaRepositorio extends IAgregadoRepositorio<MateriaIdentificador, Materia> {
	/** RN002: o código é único, contando também as matérias arquivadas. */
	boolean existePorCodigo(MateriaCodigo codigo, Optional<MateriaIdentificador> identificadorIgnorado);

	/** RN004 e RN009: a matéria está em uso quando tem sala ou processo seletivo. */
	boolean estaEmUso(MateriaIdentificador identificador);

	/** RN011: só professores que não foram removidos (F09) podem lecionar uma matéria. */
	boolean existeProfessorAtivo(Email professor);

	/** RN012: nomes das salas ativas da matéria de que o professor participa. */
	List<String> salasAtivasDoProfessor(MateriaIdentificador identificador, Email professor);

	/** F09 (RN011): a matéria com o código, ativa ou arquivada. */
	Optional<Materia> buscarPorCodigo(MateriaCodigo codigo);

	/** F09 (RN006): as matérias, ativas ou arquivadas, que o professor leciona. */
	List<Materia> lecionadasPor(Email professor);
}
