package br.com.ajudanois.ajudanois.infraestrutura.administrativo.usuario;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import br.com.ajudanois.ajudanois.aplicacao.administrativo.usuario.UsuarioConsulta;
import br.com.ajudanois.ajudanois.dominio.Autorizacao;
import br.com.ajudanois.ajudanois.dominio.Email;
import br.com.ajudanois.ajudanois.dominio.administrativo.usuario.AlteracaoUsuario;
import br.com.ajudanois.ajudanois.dominio.administrativo.usuario.Convite;
import br.com.ajudanois.ajudanois.dominio.administrativo.usuario.SituacaoUsuario;
import br.com.ajudanois.ajudanois.dominio.administrativo.usuario.Usuario;
import br.com.ajudanois.ajudanois.infraestrutura.administrativo.materia.IMateriaRepositorioJpa;
import br.com.ajudanois.ajudanois.infraestrutura.administrativo.materia.MateriaJpa;

@DataJpaTest
class UsuarioRepositorioTest {
	private static final Email COORD = new Email("coord@email.com");
	private static final Email HELENA = new Email("helena@ajudanois.edu");
	private static final Email ANA = new Email("ana@aluno.edu");

	@Autowired
	private IUsuarioRepositorioJpa repositorioJpa;

	@Autowired
	private IMateriaRepositorioJpa materiaRepositorioJpa;

	private UsuarioRepositorio repositorio;

	@BeforeEach
	void configurar() {
		repositorio = new UsuarioRepositorio(repositorioJpa);
	}

	@Test
	void incluiBuscaDefineSenhaEContaCoordenadores() {
		var coord = new Usuario(COORD, Autorizacao.COORDENADOR, SituacaoUsuario.ATIVO, Optional.of("Coordenação"),
				Optional.empty(), List.of(), Optional.empty(),
				List.of(new AlteracaoUsuario(LocalDateTime.of(2026, 11, 1, 9, 0), Usuario.PRIMEIRO_ACESSO,
						COORD.toString())));
		var ana = Usuario.autorizar(ANA, Autorizacao.ALUNO, "Ana Souza", Optional.of("2024100011"), List.of(),
				new Convite("convite-1"),
				new AlteracaoUsuario(LocalDateTime.of(2026, 11, 2, 10, 0), "Usuário adicionado", COORD.toString()));

		repositorio.incluir(coord);
		repositorio.incluir(ana);
		repositorio.definirSenha(COORD, "{bcrypt}segredo");

		assertEquals(1, repositorio.contarCoordenadoresAtivos());
		assertEquals(Optional.of("{bcrypt}segredo"), repositorio.buscarSenhaCodificada(COORD));
		assertTrue(repositorio.existePorMatricula("2024100011", COORD));
		assertFalse(repositorio.existePorMatricula("2024100011", ANA));

		var achada = repositorio.buscarPorIdentificador(ANA);
		assertEquals(Optional.of("Ana Souza"), achada.getNome());
		assertEquals(Optional.of(new Convite("convite-1")), achada.getConvite());
	}

	@Test
	void leMateriasAtivasDoProfessorEDevolveNaPesquisa() {
		repositorio.incluir(Usuario.autorizar(HELENA, Autorizacao.PROFESSOR, "Helena Prado", Optional.empty(),
				List.of(), new Convite("convite-2"),
				new AlteracaoUsuario(LocalDateTime.of(2026, 11, 2, 10, 0), "Adicionada", COORD.toString())));
		materiaRepositorioJpa.save(new MateriaJpa(null, "00008", "Algoritmos", null, false, Set.of(HELENA.toString())));
		materiaRepositorioJpa.save(new MateriaJpa(null, "00030", "Cálculo I", null, true, Set.of(HELENA.toString())));

		var helena = repositorio.buscarPorIdentificador(HELENA);
		assertEquals(List.of("00008"), helena.getMaterias());

		var resultado = new UsuarioAplicacaoRepositorio(repositorioJpa).pesquisar(new UsuarioConsulta(Optional.empty(),
				Optional.empty(), Optional.empty(), Optional.empty(), Optional.of("helena"),
				Optional.of(Autorizacao.PROFESSOR), Optional.of(SituacaoUsuario.CONVITE_PENDENTE)));
		assertEquals(1, resultado.getProjecoes().size());
		assertEquals(HELENA, resultado.getProjecoes().get(0).getIdentificador());
	}
}
