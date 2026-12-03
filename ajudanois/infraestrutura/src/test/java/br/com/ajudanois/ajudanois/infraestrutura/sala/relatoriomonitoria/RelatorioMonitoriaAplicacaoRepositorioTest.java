package br.com.ajudanois.ajudanois.infraestrutura.sala.relatoriomonitoria;

import static br.com.ajudanois.ajudanois.infraestrutura.sala.relatoriomonitoria.RelatorioMonitoriaRepositorioTest.BRUNO;
import static br.com.ajudanois.ajudanois.infraestrutura.sala.relatoriomonitoria.RelatorioMonitoriaRepositorioTest.rascunho;
import static br.com.ajudanois.ajudanois.infraestrutura.sala.relatoriomonitoria.RelatorioMonitoriaRepositorioTest.sala;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import br.com.ajudanois.ajudanois.aplicacao.sala.relatoriomonitoria.RelatorioMonitoriaConsulta;
import br.com.ajudanois.ajudanois.aplicacao.sala.relatoriomonitoria.RelatorioMonitoriaOrdenacao;
import br.com.ajudanois.ajudanois.aplicacao.sala.relatoriomonitoria.RelatorioMonitoriaProjecao;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.SalaIdentificador;
import br.com.ajudanois.ajudanois.dominio.sala.relatoriomonitoria.SituacaoRelatorio;
import br.com.ajudanois.ajudanois.infraestrutura.administrativo.sala.ISalaRepositorioJpa;
import br.com.ajudanois.ajudanois.infraestrutura.administrativo.sala.SalaRepositorio;

@DataJpaTest
class RelatorioMonitoriaAplicacaoRepositorioTest {
	@Autowired
	private IRelatorioMonitoriaRepositorioJpa repositorioJpa;

	@Autowired
	private ISalaRepositorioJpa salaRepositorioJpa;

	private RelatorioMonitoriaAplicacaoRepositorio aplicacaoRepositorio;
	private SalaIdentificador algoritmos;

	@BeforeEach
	void configurar() {
		aplicacaoRepositorio = new RelatorioMonitoriaAplicacaoRepositorio(repositorioJpa);
		var repositorio = new RelatorioMonitoriaRepositorio(repositorioJpa, salaRepositorioJpa);
		var salaRepositorio = new SalaRepositorio(salaRepositorioJpa);
		algoritmos = salaRepositorio.incluir(sala("Algoritmos · Turma A", Set.of(BRUNO), false)).getIdentificador()
				.orElseThrow();

		repositorio.incluir(rascunho(algoritmos, BRUNO, "Rascunho de novembro"));
		var enviado = repositorio.incluir(rascunho(algoritmos, BRUNO, "Relatório de outubro"));
		repositorio.alterar(enviado.enviar(LocalDateTime.of(2025, 11, 3, 14, 30)));
		var excluido = repositorio.incluir(rascunho(algoritmos, BRUNO, "Relatório de setembro"));
		repositorio.alterar(excluido.enviar(LocalDateTime.of(2025, 10, 3, 9, 0))
				.marcarExcluido(LocalDateTime.of(2025, 11, 15, 9, 10)));
	}

	private List<RelatorioMonitoriaProjecao> pesquisar(String leitor, boolean todas, Optional<String> monitor) {
		var consulta = new RelatorioMonitoriaConsulta(Optional.of(RelatorioMonitoriaOrdenacao.IDENTIFICADOR),
				Optional.of(false), Optional.empty(), Optional.empty(), Optional.empty(), monitor, Optional.empty(),
				Optional.of(leitor), Optional.of(todas));
		return aplicacaoRepositorio.pesquisar(consulta).getProjecoes();
	}

	@Test
	void oAutorVeTodosOsSeus() {
		assertEquals(3, pesquisar(BRUNO.toString(), false, Optional.empty()).size());
	}

	@Test
	void oProfessorDaSalaNaoVeORascunho() {
		var projecoes = pesquisar("helena@ajudanois.edu", false, Optional.empty());
		assertEquals(2, projecoes.size());
		assertEquals(Optional.of("Relatório de outubro"), projecoes.get(0).getTitulo());
		var excluido = projecoes.get(1);
		assertEquals(SituacaoRelatorio.EXCLUIDO, excluido.getSituacao());
		assertTrue(excluido.getTitulo().isEmpty());
		assertTrue(excluido.getSalaNome().isEmpty());
	}

	@Test
	void oProfessorDeOutraSalaNaoVeNada() {
		assertEquals(0, pesquisar("ricardo@ajudanois.edu", false, Optional.empty()).size());
	}

	@Test
	void aCoordenacaoFiltraPeloMonitor() {
		assertEquals(2, pesquisar("coordenacao@ajudanois.edu", true, Optional.of("BRUNO")).size());
		assertEquals(0, pesquisar("coordenacao@ajudanois.edu", true, Optional.of("ana")).size());
	}

	@Test
	void salasAtivasDoMonitor() {
		var salas = aplicacaoRepositorio.salasAtivasDoMonitor(BRUNO.toString());
		assertEquals(1, salas.size());
		assertEquals(algoritmos, salas.get(0).identificador());
		assertEquals(BRUNO.toString(), aplicacaoRepositorio.nome(BRUNO.toString()));
	}

}
