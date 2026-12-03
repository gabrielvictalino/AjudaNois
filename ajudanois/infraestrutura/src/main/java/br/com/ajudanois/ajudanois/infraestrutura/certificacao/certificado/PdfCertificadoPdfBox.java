package br.com.ajudanois.ajudanois.infraestrutura.certificacao.certificado;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDFont;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;
import org.apache.pdfbox.pdmodel.graphics.image.PDImageXObject;

import br.com.ajudanois.ajudanois.dominio.certificacao.certificado.ConteudoCertificado;
import br.com.ajudanois.ajudanois.dominio.certificacao.certificado.ModeloPdfCertificado;

/** RN014: escreve cada parte do certificado numa página A4 em paisagem, com o Apache PDFBox. */
public class PdfCertificadoPdfBox extends ModeloPdfCertificado<PdfCertificadoPdfBox.Pagina> {
	private static final PDFont NEGRITO = new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD);
	private static final PDFont NORMAL = new PDType1Font(Standard14Fonts.FontName.HELVETICA);
	private static final float MARGEM = 72;
	private static final float LARGURA_TEXTO = PDRectangle.A4.getHeight() - 2 * MARGEM;

	/** O documento em montagem e a altura em que a próxima linha é escrita. */
	public static final class Pagina {
		private final PDDocument documento;
		private final PDPageContentStream conteudo;
		private final float largura;
		private float y;

		private Pagina(PDDocument documento, PDPageContentStream conteudo, float largura, float altura) {
			this.documento = documento;
			this.conteudo = conteudo;
			this.largura = largura;
			this.y = altura - MARGEM;
		}
	}

	private static void escrever(Pagina pagina, String texto, PDFont fonte, float tamanho, boolean centralizado)
			throws IOException {
		var x = centralizado ? (pagina.largura - fonte.getStringWidth(texto) / 1000 * tamanho) / 2 : MARGEM;
		pagina.conteudo.beginText();
		pagina.conteudo.setFont(fonte, tamanho);
		pagina.conteudo.newLineAtOffset(x, pagina.y);
		pagina.conteudo.showText(texto);
		pagina.conteudo.endText();
		pagina.y -= tamanho * 1.6f;
	}

	/** Quebra o texto em linhas que cabem na largura da página. */
	private static void escreverParagrafo(Pagina pagina, String texto, PDFont fonte, float tamanho)
			throws IOException {
		var linha = new StringBuilder();
		for (var palavra : texto.split(" ")) {
			var candidata = linha.isEmpty() ? palavra : linha + " " + palavra;
			if (fonte.getStringWidth(candidata) / 1000 * tamanho > LARGURA_TEXTO && !linha.isEmpty()) {
				escrever(pagina, linha.toString(), fonte, tamanho, true);
				linha = new StringBuilder(palavra);
			} else {
				linha = new StringBuilder(candidata);
			}
		}
		if (!linha.isEmpty()) {
			escrever(pagina, linha.toString(), fonte, tamanho, true);
		}
	}

	@FunctionalInterface
	private interface Escrita {
		void executar() throws IOException;
	}

	private static void tentar(Escrita escrita) {
		try {
			escrita.executar();
		} catch (IOException excecao) {
			throw new UncheckedIOException("Não foi possível gerar o PDF do certificado", excecao);
		}
	}

	@Override
	protected Pagina abrirPaginaPaisagem() {
		var documento = new PDDocument();
		var tamanho = new PDRectangle(PDRectangle.A4.getHeight(), PDRectangle.A4.getWidth());
		var pagina = new PDPage(tamanho);
		documento.addPage(pagina);
		try {
			return new Pagina(documento, new PDPageContentStream(documento, pagina), tamanho.getWidth(),
					tamanho.getHeight());
		} catch (IOException excecao) {
			throw new UncheckedIOException("Não foi possível gerar o PDF do certificado", excecao);
		}
	}

	@Override
	protected void escreverTitulo(Pagina pagina, String titulo) {
		tentar(() -> {
			pagina.y -= 20;
			escrever(pagina, titulo.toUpperCase(), NEGRITO, 30, true);
			pagina.y -= 24;
		});
	}

	@Override
	protected void escreverTexto(Pagina pagina, String texto) {
		tentar(() -> {
			escreverParagrafo(pagina, texto, NORMAL, 16);
			pagina.y -= 16;
		});
	}

	@Override
	protected void escreverDado(Pagina pagina, String rotulo, String valor) {
		tentar(() -> escreverParagrafo(pagina, rotulo + ": " + valor, NORMAL, 13));
	}

	@Override
	protected void escreverAssinatura(Pagina pagina, ConteudoCertificado conteudo) {
		tentar(() -> {
			pagina.y -= 30;
			var imagem = conteudo.assinaturaImagem();
			if (imagem.isPresent()) {
				var figura = PDImageXObject.createFromByteArray(pagina.documento, imagem.get().getConteudo(),
						"assinatura");
				var altura = 50f;
				var largura = figura.getWidth() * altura / figura.getHeight();
				pagina.conteudo.drawImage(figura, (pagina.largura - largura) / 2, pagina.y - altura + 14, largura,
						altura);
				pagina.y -= altura;
			} else {
				escrever(pagina, conteudo.assinaturaNome(), NEGRITO, 18, true);
			}
			pagina.conteudo.moveTo(pagina.largura / 2 - 140, pagina.y + 6);
			pagina.conteudo.lineTo(pagina.largura / 2 + 140, pagina.y + 6);
			pagina.conteudo.stroke();
			pagina.y -= 10;
			escrever(pagina, conteudo.assinaturaNome(), NORMAL, 13, true);
			escrever(pagina, conteudo.assinaturaCargo(), NORMAL, 12, true);
		});
	}

	@Override
	protected void escreverCodigo(Pagina pagina, String codigo) {
		tentar(() -> {
			pagina.y = MARGEM;
			escrever(pagina, codigo + " · verifique em /certificacao/certificado/verificacao", NORMAL, 10, true);
		});
	}

	@Override
	protected byte[] fechar(Pagina pagina) {
		try (var documento = pagina.documento) {
			pagina.conteudo.close();
			var saida = new ByteArrayOutputStream();
			documento.save(saida);
			return saida.toByteArray();
		} catch (IOException excecao) {
			throw new UncheckedIOException("Não foi possível gerar o PDF do certificado", excecao);
		}
	}
}
