package br.com.ajudanois.ajudanois.dominio.selecao.historico.spi;

/** Lê o texto selecionável de um PDF (RN002). */
public interface ILeitorPdf {
	/**
	 * Devolve o texto do PDF, página por página, com uma linha por linha do documento. Um PDF só com
	 * imagens (digitalizado) devolve texto em branco.
	 *
	 * @throws IllegalArgumentException se o arquivo não for um PDF que possa ser lido.
	 */
	String lerTexto(byte[] pdf);
}
