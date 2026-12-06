package br.com.ajudanois.ajudanois.infraestrutura.administrativo.sala;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import br.com.ajudanois.ajudanois.aplicacao.administrativo.sala.SalaAba;
import br.com.ajudanois.ajudanois.aplicacao.administrativo.sala.SalaConsulta;
import br.com.ajudanois.ajudanois.dominio.Autorizacao;
import br.com.ajudanois.ajudanois.dominio.Email;
import br.com.ajudanois.ajudanois.dominio.administrativo.materia.MateriaIdentificador;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.CodigoConvite;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.Sala;
import br.com.ajudanois.ajudanois.dominio.administrativo.usuario.SituacaoUsuario;
import br.com.ajudanois.ajudanois.infraestrutura.administrativo.materia.IMateriaRepositorioJpa;
import br.com.ajudanois.ajudanois.infraestrutura.administrativo.materia.MateriaJpa;
import br.com.ajudanois.ajudanois.infraestrutura.administrativo.materia.MateriaRepositorio;
import br.com.ajudanois.ajudanois.infraestrutura.administrativo.usuario.IUsuarioRepositorioJpa;
import br.com.ajudanois.ajudanois.infraestrutura.administrativo.usuario.UsuarioJpa;
import br.com.ajudanois.ajudanois.infraestrutura.selecao.processoseletivo.IProcessoSeletivoRepositorioJpa;
import br.com.ajudanois.ajudanois.infraestrutura.selecao.processoseletivo.ProcessoSeletivoJpa;

@DataJpaTest
class SalaRepositorioTest {
	private static final Email HELENA = new Email("helena@ajudanois.edu");
	private static final Email LUCAS = new Email("lucas@aluno.edu");

	@Autowired
	private ISalaRepositorioJpa repositorioJpa;

	@Autowired
	private IMateriaRepositorioJpa materiaRepositorioJpa;

	@Autowired
	private IUsuarioRepositorioJpa usuarioRepositorioJpa;

	@Autowired
	private IProcessoSeletivoRepositorioJpa processoRepositorioJpa;

	private SalaRepositorio repositorio;
	private MateriaIdentificador materia;

	@BeforeEach
	void configurar() {
		repositorio = new SalaRepositorio(repositorioJpa);
		var salva = materiaRepositorioJpa
				.save(new MateriaJpa(null, "00008", "Algoritmos", null, false, Set.of(HELENA.toString())));
		materia = new MateriaIdentificador(salva.getIdentificador().toString());
	}

	@Test
	void incluiBuscaPorCodigoParticipacaoEPesquisa() {
		usuarioRepositorioJpa.save(new UsuarioJpa(LUCAS.toString(), Autorizacao.ALUNO, SituacaoUsuario.ATIVO,
				"Lucas Lima", "2024100010", null, null, List.of()));
		var codigo = new CodigoConvite("ALG-1234");
		var sala = repositorio.incluir(
				Sala.nova("Algoritmos · Turma A", materia, Optional.of("Monitoria"), Set.of(), 2, codigo, HELENA));
		var id = sala.getIdentificador().orElseThrow();

		assertTrue(repositorio.existeCodigo(codigo));
		assertEquals(Optional.of(id), repositorio.buscarPorCodigo(codigo).flatMap(Sala::getIdentificador));
		assertTrue(repositorio.existeAlunoAtivo(LUCAS));

		var novoCodigo = new CodigoConvite("ALG-5678");
		var comLucas = sala.comNovoCodigo(novoCodigo).convidar(LUCAS, LocalDate.of(2026, 12, 1));
		repositorio.alterar(comLucas);

		assertTrue(repositorio.existeCodigoAnterior(codigo));
		assertEquals(1, repositorio.participadasPor(HELENA).size());

		var aplicacao = new SalaAplicacaoRepositorio(repositorioJpa, new MateriaRepositorio(materiaRepositorioJpa));
		assertEquals(1, aplicacao.convitesPendentes(LUCAS.toString()).size());
		var pagina = aplicacao.pesquisar(new SalaConsulta(Optional.empty(), Optional.empty(), Optional.empty(),
				Optional.empty(), Optional.of("Algoritmos"), Optional.of(SalaAba.ATIVAS),
				Optional.of(HELENA.toString())));
		assertEquals(1, pagina.getProjecoes().size());
	}

	@Test
	void detectaVinculoComProcessoSeletivoComInicioFuturoESoLiberaAposFinalizadoOuCancelado() {
		var sala = repositorio.incluir(Sala.nova("Algoritmos · Turma B", materia, Optional.empty(), Set.of(), 1,
				new CodigoConvite("ALG-9999"), HELENA));
		var id = sala.getIdentificador().orElseThrow();
		var idNum = Long.valueOf(id.toString());

		var processo = processoRepositorioJpa.save(new ProcessoSeletivoJpa(null, "Seleção futura",
				Long.valueOf(materia.toString()), "2027.1", 1, LocalDate.now().plusDays(5),
				LocalDate.now().plusDays(15), null, null, 0, HELENA.toString(), false, false, false, List.of(idNum),
				List.of(), List.of()));

		assertTrue(repositorio.vinculadaAProcessoSeletivo(id));
		// F02 RN003: inscrições abrem desde a criação, mesmo antes da data de início (F04 RN013).
		assertTrue(repositorio.vinculadaAProcessoSeletivoEmAndamento(id));

		processoRepositorioJpa.save(new ProcessoSeletivoJpa(processo.getIdentificador(), processo.getTitulo(),
				processo.getMateria(), processo.getSemestre(), processo.getVagas(), processo.getInicio(),
				processo.getFim(), processo.getNotaMinima(), processo.getDescricao(), processo.getVersaoFormulario(),
				processo.getResponsavel(), false, true, true, processo.getSalas(), List.of(), List.of()));

		assertTrue(repositorio.vinculadaAProcessoSeletivo(id));
		assertFalse(repositorio.vinculadaAProcessoSeletivoEmAndamento(id));
	}
}
