package br.com.ajudanois.ajudanois.ui.backend.seguranca;

import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;

import br.com.ajudanois.ajudanois.dominio.administrativo.materia.MateriaServico;
import br.com.ajudanois.ajudanois.dominio.administrativo.materia.MateriasIniciais;
import br.com.ajudanois.ajudanois.dominio.administrativo.materia.MateriasIniciais.MateriaInicial;
import br.com.ajudanois.ajudanois.dominio.administrativo.usuario.UsuarioServico;

/**
 * Ao criar o site, cadastra os usuários iniciais, já ativos e com a senha "senha": o coordenador
 * coord@email.com (F09, RN008), o professor prof@email.com, que leciona todas as matérias iniciais,
 * e o aluno aluno@email.com. Também cadastra as matérias iniciais (F10). As outras pessoas entram
 * pelos convites.
 */
@Configuration
public class UsuariosIniciaisConfiguracao {
	@Bean
	@Order(0)
	ApplicationRunner cadastrarUsuariosIniciais(UsuarioServico usuarios, MateriaServico materias) {
		return argumentos -> {
			usuarios.cadastrarCoordenadorInicial();
			usuarios.cadastrarProfessorInicial(MateriasIniciais.TODAS.stream().map(MateriaInicial::codigo).toList());
			usuarios.cadastrarAlunoInicial();
			materias.cadastrarMateriasIniciais(UsuarioServico.PROFESSOR_INICIAL);
		};
	}
}
