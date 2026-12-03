package br.com.ajudanois.ajudanois.infraestrutura.selecao.historico;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Objects;

import org.junit.jupiter.api.Test;

import br.com.ajudanois.ajudanois.dominio.selecao.historico.DisciplinaAprovada;
import br.com.ajudanois.ajudanois.dominio.selecao.historico.FormatoHistoricoAnterior;
import br.com.ajudanois.ajudanois.dominio.selecao.historico.FormatoHistoricoAtual;
import br.com.ajudanois.ajudanois.dominio.selecao.historico.HistoricoAcademicoServico;

/** Leitura do PDF do histórico com o PDFBox e extração pela estratégia do formato (F03, RN002 e RN004). */
class LeitorPdfBoxTest {
	private final LeitorPdfBox leitor = new LeitorPdfBox();

	private static List<String> resumo(List<DisciplinaAprovada> disciplinas) {
		return disciplinas.stream().map(DisciplinaAprovada::toString).toList();
	}

	@Test
	void extraiAsDisciplinasAprovadasDoPdfNoFormatoAtual() {
		var texto = leitor.lerTexto(HistoricoPdfExemplo.gerar(HistoricoPdfExemplo.LUCAS));
		var formato = new FormatoHistoricoAtual();

		assertTrue(formato.reconhece(texto));
		assertFalse(new FormatoHistoricoAnterior().reconhece(texto));
		var extraido = formato.extrair(texto);
		assertEquals("2024100010", extraido.matricula());
		assertEquals(List.of("00008 ALGORITMOS E ESTRUTURA DE DADOS 7.86", "00030 CÁLCULO I 6.10",
				"00012 PROGRAMAÇÃO ORIENTADA A OBJETOS 9.25", "00050 ENGENHARIA DE SOFTWARE 8.40"),
				resumo(extraido.aprovadas()));
	}

	@Test
	void extraiDoPdfNoFormatoAnterior() {
		var texto = leitor.lerTexto(HistoricoPdfExemplo.gerar(List.of("HISTORICO ESCOLAR", "MATRICULA 2024100010",
				"DISCIPLINAS CURSADAS", "PERIODO | CODIGO | DISCIPLINA | MEDIA | SIT",
				"2023.2 | 00008 | ALGORITMOS E ESTRUTURA DE DADOS | 7.86 | APR", "2023.2 | 00030 | CALCULO I | 4.20 | REP")));
		var formato = new FormatoHistoricoAnterior();

		assertTrue(formato.reconhece(texto));
		var aprovadas = formato.extrair(texto).aprovadas();
		assertEquals(1, aprovadas.size());
		assertEquals(new BigDecimal("7.86"), aprovadas.getFirst().getMedia());
	}

	@Test
	void pdfSemTextoDevolveTextoEmBranco() {
		assertTrue(leitor.lerTexto(HistoricoPdfExemplo.gerar(List.of())).isBlank());
	}

	@Test
	void arquivoQueNaoEPdfERecusado() {
		var excecao = assertThrows(IllegalArgumentException.class,
				() -> leitor.lerTexto("não sou um PDF".getBytes(StandardCharsets.UTF_8)));
		assertEquals(HistoricoAcademicoServico.PDF_INVALIDO, excecao.getMessage());
	}

	/** O PDF de exemplo guardado no repositório, usado também para testar o envio pelo site. */
	@Test
	void pdfDeExemploDoRepositorioTemOHistoricoDoLucas() throws IOException {
		byte[] pdf;
		try (var entrada = Objects.requireNonNull(getClass().getResourceAsStream("/historico/historico-academico-lucas.pdf"))) {
			pdf = entrada.readAllBytes();
		}
		var texto = leitor.lerTexto(pdf);

		var extraido = new FormatoHistoricoAtual().extrair(texto);
		assertEquals("2024100010", extraido.matricula());
		assertEquals(4, extraido.aprovadas().size());
	}

	/** Grava em target/ os PDFs gerados, para conferir à mão ou atualizar o exemplo do repositório. */
	@Test
	void gravaOsPdfsGerados() throws IOException {
		var pasta = Files.createDirectories(Path.of("target", "historico"));
		Files.write(pasta.resolve("historico-academico-lucas.pdf"), HistoricoPdfExemplo.gerar(HistoricoPdfExemplo.LUCAS));
		Files.write(pasta.resolve("historico-outra-matricula.pdf"), HistoricoPdfExemplo.gerar(HistoricoPdfExemplo.LUCAS
				.stream().map(linha -> linha.replace("2024100010", "2024999999")).toList()));
		Files.write(pasta.resolve("sem-texto.pdf"), HistoricoPdfExemplo.gerar(List.of()));
	}
}
