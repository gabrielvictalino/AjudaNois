package br.com.ajudanois.ajudanois.aplicacao.sala.relatoriomonitoria;

import java.util.List;

/** Dados da página de inclusão: as salas em que quem está logado pode escrever relatórios. */
public record InclusaoRelatorio(List<SalaDoMonitor> salas) {
	public InclusaoRelatorio {
		salas = List.copyOf(salas);
	}
}
