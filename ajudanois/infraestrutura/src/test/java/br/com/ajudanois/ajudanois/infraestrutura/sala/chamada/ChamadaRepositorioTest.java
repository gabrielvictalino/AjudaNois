package br.com.ajudanois.ajudanois.infraestrutura.sala.chamada;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import br.com.ajudanois.ajudanois.dominio.Email;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.SalaIdentificador;
import br.com.ajudanois.ajudanois.dominio.sala.chamada.Chamada;
import br.com.ajudanois.ajudanois.dominio.sala.chamada.ChamadaIdentificador;
import br.com.ajudanois.ajudanois.dominio.sala.chamada.CodigoPresenca;
import br.com.ajudanois.ajudanois.dominio.sala.chamada.FormaRegistro;
import dev.sauloaraujo.d5.framework.dominio.AgregadoInexistenteExcecao;

@DataJpaTest
class ChamadaRepositorioTest {
	private static final SalaIdentificador SALA = new SalaIdentificador("1");
	private static final Email HELENA = new Email("helena@ajudanois.edu");
	private static final Email LUCAS = new Email("lucas@aluno.edu");
	private static final Email ANA = new Email("ana@aluno.edu");
	private static final LocalDateTime ABERTURA = LocalDateTime.of(2026, 11, 12, 14, 0);

	@Autowired
	private IChamadaRepositorioJpa repositorioJpa;

	private ChamadaRepositorio repositorio;

	@BeforeEach
	void configurar() {
		repositorio = new ChamadaRepositorio(repositorioJpa);
	}

	private static Chamada abrir(String titulo, FormaRegistro forma, LocalDateTime momento) {
		return Chamada.abrir(SALA, titulo, forma, Optional.of(2), Set.of(LUCAS, ANA), HELENA, momento,
				() -> new CodigoPresenca("K7P2QX"), Optional.empty());
	}

	@Test
	void incluiEBuscaComPresencas() {
		var incluida = repositorio.incluir(abrir("Monitoria", FormaRegistro.PELO_LINK, ABERTURA));
		var identificador = incluida.getIdentificador().orElseThrow();
		repositorio.alterar(incluida.marcarPeloLink(LUCAS, ABERTURA.plusMinutes(5))
				.marcarManualmente(ANA, HELENA, ABERTURA.plusMinutes(10)));

		var chamada = repositorio.buscarPorIdentificador(identificador);

		assertEquals("Monitoria", chamada.getTitulo());
		assertEquals(Optional.of(new CodigoPresenca("K7P2QX")), chamada.getCodigo());
		assertEquals(Set.of(LUCAS, ANA), chamada.getAlunos());
		assertEquals(2, chamada.getPresencas().size());
		assertFalse(chamada.presenca(LUCAS).orElseThrow().manual());
		assertEquals(Optional.of(HELENA), chamada.presenca(ANA).orElseThrow().responsavel());
		assertEquals(Optional.of(2), chamada.getLimiteHoras());
	}

	@Test
	void buscaPorIdentificadorInexistenteLancaExcecao() {
		assertThrows(AgregadoInexistenteExcecao.class,
				() -> repositorio.buscarPorIdentificador(new ChamadaIdentificador("99")));
		assertFalse(repositorio.existePorIdentificador(new ChamadaIdentificador("abc")));
	}

	@Test
	void chamadaCanceladaNaoContaNoDia() {
		var incluida = repositorio.incluir(abrir("Por engano", FormaRegistro.MANUAL, ABERTURA));
		assertTrue(repositorio.existeNaoCanceladaNoDia(SALA, ABERTURA.toLocalDate()));

		repositorio.alterar(incluida.cancelar());

		assertFalse(repositorio.existeNaoCanceladaNoDia(SALA, ABERTURA.toLocalDate()));
	}

	@Test
	void buscaPeloCodigoEListaPorSalaEAluno() {
		repositorio.incluir(abrir("Primeira", FormaRegistro.MANUAL, ABERTURA.minusDays(1)));
		repositorio.incluir(abrir("Segunda", FormaRegistro.PELO_LINK, ABERTURA));

		assertTrue(repositorio.existeCodigo(new CodigoPresenca("K7P2QX")));
		assertEquals("Segunda", repositorio.buscarPorCodigo(new CodigoPresenca("k7p2qx")).orElseThrow().getTitulo());
		assertEquals(List.of("Segunda", "Primeira"),
				repositorio.listarPorSala(SALA).stream().map(Chamada::getTitulo).toList());
		assertEquals(2, repositorio.listarPorAluno(LUCAS).size());
		assertTrue(repositorio.listarPorAluno(new Email("bruno@aluno.edu")).isEmpty());
	}
}
