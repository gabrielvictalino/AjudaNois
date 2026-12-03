package br.com.ajudanois.ajudanois.infraestrutura.sala.chamada;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import br.com.ajudanois.ajudanois.aplicacao.sala.chamada.ChamadaConsulta;
import br.com.ajudanois.ajudanois.aplicacao.sala.chamada.ChamadaOrdenacao;
import br.com.ajudanois.ajudanois.aplicacao.sala.chamada.ChamadaProjecao;
import br.com.ajudanois.ajudanois.dominio.Email;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.SalaIdentificador;
import br.com.ajudanois.ajudanois.dominio.sala.chamada.Chamada;
import br.com.ajudanois.ajudanois.dominio.sala.chamada.CodigoPresenca;
import br.com.ajudanois.ajudanois.dominio.sala.chamada.FormaRegistro;
import br.com.ajudanois.ajudanois.dominio.sala.chamada.SituacaoChamada;

@DataJpaTest
class ChamadaAplicacaoRepositorioTest {
	private static final Email HELENA = new Email("helena@ajudanois.edu");
	private static final Email LUCAS = new Email("lucas@aluno.edu");

	@Autowired
	private IChamadaRepositorioJpa repositorioJpa;

	private ChamadaRepositorio repositorio;
	private ChamadaAplicacaoRepositorio aplicacaoRepositorio;

	@BeforeEach
	void configurar() {
		repositorio = new ChamadaRepositorio(repositorioJpa);
		aplicacaoRepositorio = new ChamadaAplicacaoRepositorio(repositorioJpa);
	}

	private Chamada incluir(String sala, String titulo, LocalDateTime momento) {
		return repositorio.incluir(Chamada.abrir(new SalaIdentificador(sala), titulo, FormaRegistro.PELO_LINK,
				Optional.empty(), Set.of(LUCAS), HELENA, momento, CodigoPresenca::gerar, Optional.empty()));
	}

	private static ChamadaConsulta consulta(String sala) {
		return new ChamadaConsulta(Optional.of(ChamadaOrdenacao.DIA), Optional.of(true), Optional.empty(),
				Optional.empty(), Optional.of(sala));
	}

	@Test
	void pesquisaAsChamadasDaSalaDaMaisRecente() {
		var agora = LocalDateTime.now().withSecond(0).withNano(0);
		var antiga = incluir("1", "Antiga", agora.minusDays(2));
		repositorio.alterar(antiga.marcarManualmente(LUCAS, HELENA, agora));
		var cancelada = incluir("1", "Cancelada", agora.minusDays(1));
		repositorio.alterar(cancelada.cancelar());
		incluir("1", "Hoje", agora);
		incluir("2", "Outra sala", agora);

		var resultado = aplicacaoRepositorio.pesquisar(consulta("1"));

		assertEquals(3, resultado.getTotal());
		assertEquals(List.of("Hoje", "Cancelada", "Antiga"),
				resultado.getProjecoes().stream().map(ChamadaProjecao::getTitulo).toList());
		assertEquals(List.of(SituacaoChamada.ENCERRADA, SituacaoChamada.CANCELADA, SituacaoChamada.ENCERRADA),
				resultado.getProjecoes().stream().map(ChamadaProjecao::getSituacao).toList());
		var primeira = resultado.getProjecoes().getLast();
		assertEquals(1, primeira.getQuantidadeAlunos());
		assertEquals(1, primeira.getQuantidadePresentes());
	}

	@Test
	void salaInvalidaNaoTemChamadas() {
		assertEquals(0, aplicacaoRepositorio.pesquisar(consulta("abc")).getTotal());
	}
}
