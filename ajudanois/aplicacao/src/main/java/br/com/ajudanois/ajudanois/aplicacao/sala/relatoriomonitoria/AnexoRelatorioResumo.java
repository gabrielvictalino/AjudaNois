package br.com.ajudanois.ajudanois.aplicacao.sala.relatoriomonitoria;

import java.util.Objects;

/** Anexo listado na página do relatório (RN003); o conteúdo é baixado à parte, pela posição. */
public record AnexoRelatorioResumo(int indice, String nome, String tipoConteudo, long tamanho) {
	public AnexoRelatorioResumo {
		Objects.requireNonNull(nome);
		Objects.requireNonNull(tipoConteudo);
	}
}
