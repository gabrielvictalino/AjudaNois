package br.com.ajudanois.ajudanois.aplicacao.sala.relatoriomonitoria;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.Optional;

import org.jspecify.annotations.Nullable;

import br.com.ajudanois.ajudanois.dominio.Email;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.SalaIdentificador;
import br.com.ajudanois.ajudanois.dominio.sala.relatoriomonitoria.RelatorioMonitoria;
import br.com.ajudanois.ajudanois.dominio.sala.relatoriomonitoria.RelatorioMonitoriaIdentificador;
import br.com.ajudanois.ajudanois.dominio.sala.relatoriomonitoria.SituacaoRelatorio;
import dev.sauloaraujo.d5.framework.aplicacao.IProjecao;

/**
 * Linha da lista de relatórios. O relatório excluído (RN008) vem sem o nome da sala, o título e o
 * período: aparece só como "Relatório excluído pelo monitor em [data]".
 */
public final class RelatorioMonitoriaProjecao implements IProjecao<RelatorioMonitoria> {
	private final RelatorioMonitoriaIdentificador identificador;
	private final SalaIdentificador sala;
	private final Optional<String> salaNome;
	private final Email monitor;
	private final String monitorNome;
	private final Optional<String> titulo;
	private final Optional<LocalDate> inicio;
	private final Optional<LocalDate> fim;
	private final SituacaoRelatorio situacao;
	private final Optional<LocalDateTime> enviadoEm;
	private final Optional<LocalDateTime> excluidoEm;

	public RelatorioMonitoriaProjecao(RelatorioMonitoriaIdentificador identificador, SalaIdentificador sala,
			String salaNome, Email monitor, String monitorNome, String titulo, LocalDate inicio, LocalDate fim,
			SituacaoRelatorio situacao, Optional<LocalDateTime> enviadoEm, Optional<LocalDateTime> excluidoEm) {
		this.identificador = Objects.requireNonNull(identificador);
		this.sala = Objects.requireNonNull(sala);
		this.monitor = Objects.requireNonNull(monitor);
		this.monitorNome = Objects.requireNonNull(monitorNome);
		this.situacao = Objects.requireNonNull(situacao);
		var visivel = situacao != SituacaoRelatorio.EXCLUIDO;
		this.salaNome = Optional.of(Objects.requireNonNull(salaNome)).filter(nome -> visivel);
		this.titulo = Optional.of(Objects.requireNonNull(titulo)).filter(texto -> visivel);
		this.inicio = Optional.of(Objects.requireNonNull(inicio)).filter(data -> visivel);
		this.fim = Optional.of(Objects.requireNonNull(fim)).filter(data -> visivel);
		this.enviadoEm = Objects.requireNonNull(enviadoEm);
		this.excluidoEm = Objects.requireNonNull(excluidoEm);
	}

	/** Chamado pela consulta JPQL; sem nome cadastrado, o monitor aparece pelo e-mail. */
	public RelatorioMonitoriaProjecao(Long identificador, Long sala, String salaNome, String monitor,
			@Nullable String monitorNome, String titulo, LocalDate inicio, LocalDate fim, SituacaoRelatorio situacao,
			@Nullable LocalDateTime enviadoEm, @Nullable LocalDateTime excluidoEm) {
		this(new RelatorioMonitoriaIdentificador(identificador.toString()), new SalaIdentificador(sala.toString()),
				salaNome, new Email(monitor), monitorNome == null ? monitor : monitorNome, titulo, inicio, fim, situacao,
				Optional.ofNullable(enviadoEm), Optional.ofNullable(excluidoEm));
	}

	public RelatorioMonitoriaIdentificador getIdentificador() {
		return identificador;
	}

	public SalaIdentificador getSala() {
		return sala;
	}

	public Optional<String> getSalaNome() {
		return salaNome;
	}

	public Email getMonitor() {
		return monitor;
	}

	public String getMonitorNome() {
		return monitorNome;
	}

	public Optional<String> getTitulo() {
		return titulo;
	}

	public Optional<LocalDate> getInicio() {
		return inicio;
	}

	public Optional<LocalDate> getFim() {
		return fim;
	}

	public SituacaoRelatorio getSituacao() {
		return situacao;
	}

	public Optional<LocalDateTime> getEnviadoEm() {
		return enviadoEm;
	}

	public Optional<LocalDateTime> getExcluidoEm() {
		return excluidoEm;
	}
}
