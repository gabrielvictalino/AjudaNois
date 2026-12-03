package br.com.ajudanois.ajudanois.aplicacao.comunicacao.mensagem;

import java.util.Objects;

/** Nome, tipo e tamanho do anexo; imagens e PDFs têm prévia (RN005). */
public record AnexoResumo(String nome, String tipoConteudo, long tamanhoEmBytes) {
	public AnexoResumo {
		Objects.requireNonNull(nome);
		Objects.requireNonNull(tipoConteudo);
	}

	public boolean temPrevia() {
		return tipoConteudo.startsWith("image/") || tipoConteudo.equals("application/pdf");
	}
}
