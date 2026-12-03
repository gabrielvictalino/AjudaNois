package br.com.ajudanois.ajudanois.infraestrutura.sala.relatoriomonitoria;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import br.com.ajudanois.ajudanois.dominio.Email;
import br.com.ajudanois.ajudanois.dominio.administrativo.materia.MateriaIdentificador;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.CodigoConvite;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.Sala;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.SalaIdentificador;
import br.com.ajudanois.ajudanois.dominio.sala.relatoriomonitoria.PeriodoCoberto;
import br.com.ajudanois.ajudanois.dominio.sala.relatoriomonitoria.RelatorioMonitoria;
import br.com.ajudanois.ajudanois.dominio.sala.relatoriomonitoria.RelatorioMonitoriaIdentificador;
import br.com.ajudanois.ajudanois.dominio.sala.relatoriomonitoria.SituacaoRelatorio;
import br.com.ajudanois.ajudanois.infraestrutura.administrativo.sala.ISalaRepositorioJpa;
import br.com.ajudanois.ajudanois.infraestrutura.administrativo.sala.SalaRepositorio;
import dev.sauloaraujo.d5.framework.dominio.AgregadoInexistenteExcecao;

@DataJpaTest
class RelatorioMonitoriaRepositorioTest {
	static final Email HELENA = new Email("helena@ajudanois.edu");
	static final Email BRUNO = new Email("bruno@aluno.edu");

	@Autowired
	private IRelatorioMonitoriaRepositorioJpa repositorioJpa;

	@Autowired
	private ISalaRepositorioJpa salaRepositorioJpa;

	private RelatorioMonitoriaRepositorio repositorio;
	private SalaIdentificador sala;

	static Sala sala(String nome, Set<Email> monitores, boolean arquivada) {
		return new Sala(Optional.empty(), nome, new MateriaIdentificador("1"), Optional.empty(), Set.of(HELENA),
				monitores, Set.of(), 2, CodigoConvite.gerar(), Set.of(), HELENA, arquivada, Optional.empty(), List.of());
	}

	static RelatorioMonitoria rascunho(SalaIdentificador sala, Email monitor, String titulo) {
		return new RelatorioMonitoria(Optional.empty(), sala, monitor, titulo,
				new PeriodoCoberto(LocalDate.of(2025, 10, 1), LocalDate.of(2025, 10, 31)), "Texto do relatório",
				List.of(), Optional.empty(), Optional.empty(), Optional.empty());
	}

	@BeforeEach
	void configurar() {
		repositorio = new RelatorioMonitoriaRepositorio(repositorioJpa, salaRepositorioJpa);
		var salaRepositorio = new SalaRepositorio(salaRepositorioJpa);
		sala = salaRepositorio.incluir(sala("Algoritmos · Turma A", Set.of(BRUNO), false)).getIdentificador()
				.orElseThrow();
		salaRepositorio.incluir(sala("Cálculo · Turma B", Set.of(new Email("ana@aluno.edu")), true));
	}

	@Test
	void incluiBuscaEAltera() {
		var incluido = repositorio.incluir(rascunho(sala, BRUNO, "Relatório de outubro"));
		var identificador = incluido.getIdentificador().orElseThrow();

		var enviado = repositorio.buscarPorIdentificador(identificador).enviar(LocalDateTime.of(2025, 11, 3, 14, 30));
		repositorio.alterar(enviado);

		var buscado = repositorio.buscarPorIdentificador(identificador);
		assertEquals("Relatório de outubro", buscado.getTitulo());
		assertEquals(sala, buscado.getSala());
		assertEquals(BRUNO, buscado.getMonitor());
		assertEquals(SituacaoRelatorio.ENVIADO, buscado.getSituacao());
		assertEquals(Optional.of(LocalDateTime.of(2025, 11, 3, 14, 30)), buscado.getEnviadoEm());
	}

	@Test
	void excluiORascunho() {
		var identificador = repositorio.incluir(rascunho(sala, BRUNO, "Rascunho")).getIdentificador().orElseThrow();
		repositorio.excluir(identificador);
		assertFalse(repositorio.existePorIdentificador(identificador));
	}

	@Test
	void identificadorQueNaoENumeroNaoExiste() {
		var identificador = new RelatorioMonitoriaIdentificador("abc");
		assertFalse(repositorio.existePorIdentificador(identificador));
		assertThrows(AgregadoInexistenteExcecao.class, () -> repositorio.buscarPorIdentificador(identificador));
	}

	@Test
	void existePorMonitor() {
		repositorio.incluir(rascunho(sala, BRUNO, "Relatório"));
		assertTrue(repositorio.existePorMonitor(BRUNO));
		assertFalse(repositorio.existePorMonitor(new Email("lucas@aluno.edu")));
	}

	@Test
	void existeSalaAtivaComMonitorIgnoraSalasArquivadas() {
		assertTrue(repositorio.existeSalaAtivaComMonitor(BRUNO));
		assertFalse(repositorio.existeSalaAtivaComMonitor(new Email("ana@aluno.edu")));
	}
}
