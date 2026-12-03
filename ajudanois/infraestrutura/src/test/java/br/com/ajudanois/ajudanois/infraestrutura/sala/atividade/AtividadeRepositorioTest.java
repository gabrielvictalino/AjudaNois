package br.com.ajudanois.ajudanois.infraestrutura.sala.atividade;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import br.com.ajudanois.ajudanois.aplicacao.sala.atividade.AtividadeConsulta;
import br.com.ajudanois.ajudanois.dominio.Email;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.SalaIdentificador;
import br.com.ajudanois.ajudanois.dominio.sala.atividade.Atividade;
import br.com.ajudanois.ajudanois.dominio.sala.atividade.Questao;
import br.com.ajudanois.ajudanois.dominio.sala.atividade.RegraAtraso;
import br.com.ajudanois.ajudanois.dominio.sala.atividade.TipoPenalidade;
import br.com.ajudanois.ajudanois.dominio.sala.atividade.TipoQuestao;
import br.com.ajudanois.ajudanois.dominio.sala.entrega.ArquivoPdf;
import br.com.ajudanois.ajudanois.dominio.sala.entrega.Entrega;
import br.com.ajudanois.ajudanois.dominio.sala.entrega.RespostaQuestao;
import br.com.ajudanois.ajudanois.infraestrutura.sala.entrega.EntregaRepositorio;
import br.com.ajudanois.ajudanois.infraestrutura.sala.entrega.IEntregaRepositorioJpa;

@DataJpaTest
class AtividadeRepositorioTest {
	private static final SalaIdentificador SALA = new SalaIdentificador("1");
	private static final Email HELENA = new Email("helena@ajudanois.edu");
	private static final Email LUCAS = new Email("lucas@aluno.edu");
	private static final Email ANA = new Email("ana@aluno.edu");
	private static final LocalDateTime PUBLICACAO = LocalDateTime.of(2026, 11, 20, 10, 0);
	private static final LocalDateTime PRAZO = LocalDateTime.of(2026, 11, 25, 23, 59);

	@Autowired
	private IAtividadeRepositorioJpa repositorioJpa;

	@Autowired
	private IEntregaRepositorioJpa entregaRepositorioJpa;

	private AtividadeRepositorio repositorio;
	private EntregaRepositorio entregaRepositorio;

	@BeforeEach
	void configurar() {
		repositorio = new AtividadeRepositorio(repositorioJpa, entregaRepositorioJpa);
		entregaRepositorio = new EntregaRepositorio(entregaRepositorioJpa);
	}

	private Atividade publicar() {
		var questoes = List.of(
				new Questao("Qual laço testa no fim?", TipoQuestao.MULTIPLA_ESCOLHA, new BigDecimal("2.5"),
						List.of("for", "while", "do-while"), Set.of(2)),
				new Questao("Quais são laços?", TipoQuestao.CAIXAS_SELECAO, new BigDecimal("2.5"),
						List.of("for", "if", "while"), Set.of(0, 2)),
				new Questao("Envie o relatório", TipoQuestao.ENVIO_PDF, new BigDecimal("5"), List.of(), Set.of()));
		var atraso = new RegraAtraso(true, TipoPenalidade.PERCENTUAL_POR_DIA, Optional.of(10), Optional.empty(),
				Optional.of(PRAZO.plusDays(5)));
		return repositorio.incluir(Atividade.publicar(SALA, "Lista 03", Optional.of("Leia antes"), PRAZO, questoes,
				atraso, HELENA, PUBLICACAO));
	}

	@Test
	void incluiEBuscaComQuestoesEGabarito() {
		var incluida = publicar();
		var atividade = repositorio.buscarPorIdentificador(incluida.getIdentificador().orElseThrow());

		assertEquals("Lista 03", atividade.getTitulo());
		assertEquals(incluida.getQuestoes(), atividade.getQuestoes());
		assertEquals(Set.of(0, 2), atividade.getQuestoes().get(1).getGabarito());
		assertEquals(incluida.getAtraso(), atividade.getAtraso());
		assertEquals(0, new BigDecimal("10").compareTo(atividade.totalPontos()));
		assertEquals(List.of(atividade.getIdentificador().orElseThrow()),
				repositorio.listarPorSala(SALA).stream().map(registro -> registro.getIdentificador().orElseThrow())
						.toList());
	}

	@Test
	void guardaEntregasECalculaAtraso() {
		var atividade = publicar();
		var identificador = atividade.getIdentificador().orElseThrow();
		assertFalse(repositorio.possuiEntrega(identificador));

		var pdf = new ArquivoPdf("lista.pdf", "%PDF-1.4 lista".getBytes(StandardCharsets.US_ASCII));
		var respostas = List.of(RespostaQuestao.deMarcar(Set.of(2)), RespostaQuestao.deMarcar(Set.of(0, 2)),
				RespostaQuestao.dePdf(pdf));
		var noPrazo = entregaRepositorio.incluir(Entrega.entregar(atividade, LUCAS, respostas, PRAZO.minusHours(1)));

		assertTrue(repositorio.possuiEntrega(identificador));
		assertTrue(repositorio.possuiEntregaDe(identificador, LUCAS));
		assertFalse(repositorio.possuiEntregaDe(identificador, ANA));
		assertFalse(repositorio.possuiEntregaAtrasada(identificador));

		entregaRepositorio.incluir(Entrega.entregar(atividade, ANA, respostas, PRAZO.plusHours(1)));
		assertTrue(repositorio.possuiEntregaAtrasada(identificador));

		var guardada = entregaRepositorio.buscarPorIdentificador(noPrazo.getIdentificador().orElseThrow());
		assertEquals(Optional.of(pdf), guardada.getRespostas().get(2).arquivo());
		assertEquals(Set.of(0, 2), guardada.getRespostas().get(1).marcadas());
		assertFalse(guardada.corrigida());

		entregaRepositorio.alterar(guardada.corrigir(atividade, Map.of(2, new BigDecimal("4")), Optional.of("Bom"),
				PRAZO));
		var corrigida = entregaRepositorio.buscarPorAtividadeEAluno(identificador, LUCAS).orElseThrow();
		assertTrue(corrigida.corrigida());
		assertEquals("9.00", corrigida.nota(atividade).orElseThrow().valor().toPlainString());
		assertEquals(2, entregaRepositorio.listarPorAtividade(identificador).size());
	}

	@Test
	void pesquisaAsAtividadesDaSalaComAsEntregas() {
		var atividade = publicar();
		var respostas = List.of(RespostaQuestao.deMarcar(Set.of(2)), RespostaQuestao.deMarcar(Set.of(0)),
				RespostaQuestao.dePdf(new ArquivoPdf("a.pdf", "%PDF-1.4".getBytes(StandardCharsets.US_ASCII))));
		entregaRepositorio.incluir(Entrega.entregar(atividade, LUCAS, respostas, PRAZO.minusHours(1)));

		var resultado = new AtividadeAplicacaoRepositorio(repositorioJpa).pesquisar(new AtividadeConsulta(
				Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty(), Optional.of("1")));

		assertEquals(1, resultado.getProjecoes().size());
		assertEquals(1, resultado.getProjecoes().get(0).getEntregas());
	}
}
