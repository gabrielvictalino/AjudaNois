package br.com.ajudanois.ajudanois.dominio.administrativo.usuario.spi;

import java.util.Optional;

import br.com.ajudanois.ajudanois.dominio.Email;
import br.com.ajudanois.ajudanois.dominio.administrativo.usuario.Usuario;

import dev.sauloaraujo.d5.framework.dominio.spi.IAgregadoRepositorio;

public interface IUsuarioRepositorio extends IAgregadoRepositorio<Email, Usuario> {
	/** Coordenadores na situação ativo (RN007). */
	long contarCoordenadoresAtivos();

	/** Se outro professor, não removido, leciona a matéria (RN006 e RN011). */
	boolean existeOutroProfessor(String materia, Email ignorado);

	/** Se outro usuário já usa a matrícula (RN005). */
	boolean existePorMatricula(String matricula, Email ignorado);

	void definirSenha(Email email, String senhaCodificada);

	Optional<String> buscarSenhaCodificada(Email email);
}
