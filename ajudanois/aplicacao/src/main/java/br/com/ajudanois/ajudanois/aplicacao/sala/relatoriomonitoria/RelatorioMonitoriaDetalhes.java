package br.com.ajudanois.ajudanois.aplicacao.sala.relatoriomonitoria;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import br.com.ajudanois.ajudanois.dominio.Email;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.SalaIdentificador;
import br.com.ajudanois.ajudanois.dominio.sala.relatoriomonitoria.RelatorioMonitoriaAutorizacoes;
import br.com.ajudanois.ajudanois.dominio.sala.relatoriomonitoria.RelatorioMonitoriaIdentificador;
import br.com.ajudanois.ajudanois.dominio.sala.relatoriomonitoria.SituacaoRelatorio;

/**
 * Página do relatório, com o que quem está logado pode fazer. No excluído (RN008), o nome da sala, o
 * título, o período, o texto e os anexos vêm vazios.
 */
public record RelatorioMonitoriaDetalhes(RelatorioMonitoriaIdentificador identificador, SalaIdentificador sala,
		Optional<String> salaNome, Email monitor, String monitorNome, Optional<String> titulo,
		Optional<LocalDate> inicio, Optional<LocalDate> fim, Optional<String> texto, List<AnexoRelatorioResumo> anexos, SituacaoRelatorio situacao,
		Optional<LocalDateTime> enviadoEm, Optional<LocalDateTime> excluidoEm,
		RelatorioMonitoriaAutorizacoes autorizacoes) {
	public RelatorioMonitoriaDetalhes {
		Objects.requireNonNull(identificador);
		Objects.requireNonNull(sala);
		Objects.requireNonNull(salaNome);
		Objects.requireNonNull(monitor);
		Objects.requireNonNull(monitorNome);
		Objects.requireNonNull(titulo);
		Objects.requireNonNull(inicio);
		Objects.requireNonNull(fim);
		Objects.requireNonNull(texto);
		anexos = List.copyOf(anexos);
		Objects.requireNonNull(situacao);
		Objects.requireNonNull(enviadoEm);
		Objects.requireNonNull(excluidoEm);
		Objects.requireNonNull(autorizacoes);
	}
}
