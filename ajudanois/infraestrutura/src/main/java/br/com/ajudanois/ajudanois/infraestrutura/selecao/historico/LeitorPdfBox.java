package br.com.ajudanois.ajudanois.infraestrutura.selecao.historico;

import java.io.IOException;
import java.util.Objects;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.text.PDFTextStripper;

import br.com.ajudanois.ajudanois.dominio.selecao.historico.HistoricoAcademicoServico;
import br.com.ajudanois.ajudanois.dominio.selecao.historico.spi.ILeitorPdf;

/** Lê o texto do PDF com o Apache PDFBox, na ordem em que aparece na página. */
public class LeitorPdfBox implements ILeitorPdf {
	@Override
	public String lerTexto(byte[] pdf) {
		Objects.requireNonNull(pdf);
		try (var documento = Loader.loadPDF(pdf)) {
			var extrator = new PDFTextStripper();
			extrator.setSortByPosition(true);
			extrator.setLineSeparator("\n");
			return extrator.getText(documento);
		} catch (IOException excecao) {
			throw new IllegalArgumentException(HistoricoAcademicoServico.PDF_INVALIDO, excecao);
		}
	}
}
