package br.com.ajudanois.ajudanois.infraestrutura.selecao.historico;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.List;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;

/** Gera PDFs de histórico para os testes, uma linha de texto por item da lista. */
final class HistoricoPdfExemplo {
	/** Histórico de lucas@aluno.edu no modelo atual da instituição. */
	static final List<String> LUCAS = List.of(
			"UNIVERSIDADE AJUDANOIS",
			"HISTÓRICO ACADÊMICO",
			"Matrícula: 2024100010",
			"Aluno: Lucas Lima",
			"Curso: Ciência da Computação",
			"",
			"Código Disciplina Média Situação",
			"2024.1 00008 ALGORITMOS E ESTRUTURA DE DADOS 7,86 Aprovado",
			"2024.1 00030 CÁLCULO I 4,20 Reprovado",
			"2024.2 00030 CÁLCULO I 6,10 Aprovado",
			"2024.2 00012 PROGRAMAÇÃO ORIENTADA A OBJETOS 9,25 Aprovado",
			"2025.1 00040 BANCO DE DADOS 0,00 Trancado",
			"2025.2 00050 ENGENHARIA DE SOFTWARE 8,40 Aprovado");

	private HistoricoPdfExemplo() {
	}

	static byte[] gerar(List<String> linhas) {
		try (var documento = new PDDocument(); var saida = new ByteArrayOutputStream()) {
			var pagina = new PDPage(PDRectangle.A4);
			documento.addPage(pagina);
			if (!linhas.isEmpty()) {
				try (var conteudo = new PDPageContentStream(documento, pagina)) {
					conteudo.beginText();
					conteudo.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA), 11);
					conteudo.setLeading(16);
					conteudo.newLineAtOffset(50, 780);
					for (var linha : linhas) {
						conteudo.showText(linha);
						conteudo.newLine();
					}
					conteudo.endText();
				}
			}
			documento.save(saida);
			return saida.toByteArray();
		} catch (IOException excecao) {
			throw new UncheckedIOException(excecao);
		}
	}
}
