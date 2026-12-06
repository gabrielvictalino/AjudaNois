package br.com.ajudanois.ajudanois.infraestrutura.administrativo.materia;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import br.com.ajudanois.ajudanois.aplicacao.administrativo.materia.MateriaConsulta;
import br.com.ajudanois.ajudanois.dominio.Autorizacao;
import br.com.ajudanois.ajudanois.dominio.Email;
import br.com.ajudanois.ajudanois.dominio.administrativo.materia.Materia;
import br.com.ajudanois.ajudanois.dominio.administrativo.materia.MateriaCodigo;
import br.com.ajudanois.ajudanois.dominio.administrativo.usuario.SituacaoUsuario;
import br.com.ajudanois.ajudanois.infraestrutura.administrativo.sala.ISalaRepositorioJpa;
import br.com.ajudanois.ajudanois.infraestrutura.administrativo.sala.SalaJpa;
import br.com.ajudanois.ajudanois.infraestrutura.administrativo.usuario.IUsuarioRepositorioJpa;
import br.com.ajudanois.ajudanois.infraestrutura.administrativo.usuario.UsuarioJpa;
import br.com.ajudanois.ajudanois.infraestrutura.selecao.processoseletivo.IProcessoSeletivoRepositorioJpa;
import br.com.ajudanois.ajudanois.infraestrutura.selecao.processoseletivo.ProcessoSeletivoJpa;

@DataJpaTest
class MateriaRepositorioTest {
	private static final Email HELENA = new Email("helena@ajudanois.edu");
	private static final Email REMOVIDA = new Email("antiga@ajudanois.edu");

	@Autowired
	private IMateriaRepositorioJpa repositorioJpa;

	@Autowired
	private IUsuarioRepositorioJpa usuarioRepositorioJpa;

	@Autowired
	private ISalaRepositorioJpa salaRepositorioJpa;

	@Autowired
	private IProcessoSeletivoRepositorioJpa processoRepositorioJpa;

	private MateriaRepositorio repositorio;

	@BeforeEach
	void configurar() {
		repositorio = new MateriaRepositorio(repositorioJpa);
	}

	@Test
	void verificaProfessorAtivoSalasECodigo() {
		usuarioRepositorioJpa.save(new UsuarioJpa(HELENA.toString(), Autorizacao.PROFESSOR, SituacaoUsuario.ATIVO,
				"Helena", null, null, null, List.of()));
		usuarioRepositorioJpa.save(new UsuarioJpa(REMOVIDA.toString(), Autorizacao.PROFESSOR, SituacaoUsuario.REMOVIDO,
				"Antiga", null, null, null, List.of()));

		var salva = repositorio.incluir(new Materia(Optional.empty(), new MateriaCodigo("00008"),
				"Algoritmos e estrutura de dados", Optional.of("Base"), Set.of(HELENA), Optional.of(false)));
		var id = salva.getIdentificador().orElseThrow();
		var idNum = Long.valueOf(id.toString());

		assertTrue(repositorio.existeProfessorAtivo(HELENA));
		assertFalse(repositorio.existeProfessorAtivo(REMOVIDA));
		assertTrue(repositorio.existePorCodigo(new MateriaCodigo("00008"), Optional.empty()));
		assertFalse(repositorio.existePorCodigo(new MateriaCodigo("00008"), Optional.of(id)));
		assertFalse(repositorio.estaEmUso(id));

		var sala = salaRepositorioJpa.save(new SalaJpa(null, "Algoritmos · Turma A", idNum, null, 2, "ALG-1111",
				HELENA.toString(), false, null, Set.of(HELENA.toString()), Set.of(), Set.of(), Set.of(), List.of()));
		salaRepositorioJpa.save(new SalaJpa(null, "Algoritmos · Arquivada", idNum, null, 1, "ALG-2222",
				HELENA.toString(), true, null, Set.of(HELENA.toString()), Set.of(), Set.of(), Set.of(), List.of()));
		processoRepositorioJpa.save(new ProcessoSeletivoJpa(null, "Seleção 2027.1", idNum, "2027.1", 1,
				LocalDate.now().plusDays(1), LocalDate.now().plusDays(10), BigDecimal.valueOf(7), null, 0,
				HELENA.toString(), false, false, false, List.of(sala.getIdentificador()), List.of(), List.of()));

		assertTrue(repositorio.estaEmUso(id));
		assertEquals(List.of("Algoritmos · Turma A"), repositorio.salasAtivasDoProfessor(id, HELENA));
		assertEquals(1, repositorio.lecionadasPor(HELENA).size());

		var pesquisa = new MateriaAplicacaoRepositorio(repositorioJpa).pesquisar(
				new MateriaConsulta(Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty(),
						Optional.of("00008"), Optional.of(false)));
		assertEquals(1, pesquisa.getProjecoes().size());
		var projecao = pesquisa.getProjecoes().get(0);
		assertEquals(1, projecao.getQuantidadeProfessores());
		assertEquals(2, projecao.getQuantidadeSalas());
		assertEquals(1, projecao.getQuantidadeProcessosSeletivos());
	}
}
