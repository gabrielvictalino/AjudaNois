package br.com.ajudanois.ajudanois.infraestrutura.sala.relatoriomonitoria;

import java.util.Objects;
import java.util.Optional;

import br.com.ajudanois.ajudanois.dominio.Email;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.SalaIdentificador;
import br.com.ajudanois.ajudanois.dominio.sala.relatoriomonitoria.AnexoRelatorio;
import br.com.ajudanois.ajudanois.dominio.sala.relatoriomonitoria.PeriodoCoberto;
import br.com.ajudanois.ajudanois.dominio.sala.relatoriomonitoria.RelatorioMonitoria;
import br.com.ajudanois.ajudanois.dominio.sala.relatoriomonitoria.RelatorioMonitoriaIdentificador;
import br.com.ajudanois.ajudanois.dominio.sala.relatoriomonitoria.RelatorioMonitoriaServico;
import br.com.ajudanois.ajudanois.dominio.sala.relatoriomonitoria.spi.IRelatorioMonitoriaRepositorio;
import br.com.ajudanois.ajudanois.infraestrutura.administrativo.sala.ISalaRepositorioJpa;
import dev.sauloaraujo.d5.framework.dominio.AgregadoInexistenteExcecao;
import dev.sauloaraujo.d5.framework.infraestrutura.AgregadoRepositorioAbstrato;

public class RelatorioMonitoriaRepositorio
		extends AgregadoRepositorioAbstrato<RelatorioMonitoriaIdentificador, RelatorioMonitoria, Long, RelatorioMonitoriaJpa>
		implements IRelatorioMonitoriaRepositorio {
	private final IRelatorioMonitoriaRepositorioJpa repositorioJpa;
	private final ISalaRepositorioJpa salaRepositorioJpa;

	public RelatorioMonitoriaRepositorio(IRelatorioMonitoriaRepositorioJpa repositorioJpa,
			ISalaRepositorioJpa salaRepositorioJpa) {
		super(repositorioJpa, RelatorioMonitoriaServico.IDENTIFICADOR_INEXISTENTE_MODELO);
		this.repositorioJpa = Objects.requireNonNull(repositorioJpa);
		this.salaRepositorioJpa = Objects.requireNonNull(salaRepositorioJpa);
	}

	private static Optional<Long> converter(String valor) {
		try {
			return Optional.of(Long.valueOf(valor));
		} catch (NumberFormatException excecao) {
			return Optional.empty();
		}
	}

	@Override
	protected RelatorioMonitoriaJpa paraJpa(RelatorioMonitoria agregado) {
		Objects.requireNonNull(agregado);
		var identificador = agregado.getIdentificador().map(this::paraIdentificadorJpa).orElse(null);
		var sala = converter(agregado.getSala().toString()).orElseThrow(() -> new AgregadoInexistenteExcecao(
				RelatorioMonitoriaServico.SALA_INEXISTENTE_MODELO.formatted(agregado.getSala())));
		return new RelatorioMonitoriaJpa(identificador, salaRepositorioJpa.getReferenceById(sala),
				agregado.getMonitor().toString(), agregado.getTitulo(), agregado.getPeriodo().getInicio(),
				agregado.getPeriodo().getFim(), agregado.getTexto(), agregado.getSituacao(),
				agregado.getEnviadoEm().orElse(null), agregado.getExcluidoEm().orElse(null),
				agregado.getAnexos().stream()
						.map(anexo -> new AnexoRelatorioJpa(anexo.nome(), anexo.tipoConteudo(), anexo.conteudo()))
						.toList());
	}

	@Override
	protected RelatorioMonitoria paraAgregado(RelatorioMonitoriaJpa agregadoJpa) {
		Objects.requireNonNull(agregadoJpa);
		var identificador = new RelatorioMonitoriaIdentificador(
				Objects.requireNonNull(agregadoJpa.getIdentificador()).toString());
		var sala = new SalaIdentificador(Objects.requireNonNull(agregadoJpa.getSala().getIdentificador()).toString());
		return new RelatorioMonitoria(Optional.of(identificador), sala, new Email(agregadoJpa.getMonitor()),
				agregadoJpa.getTitulo(), new PeriodoCoberto(agregadoJpa.getInicio(), agregadoJpa.getFim()),
				agregadoJpa.getTexto(),
				agregadoJpa.getAnexos().stream()
						.map(anexo -> new AnexoRelatorio(anexo.getNome(), anexo.getTipo(), anexo.getConteudo()))
						.toList(),
				Optional.of(agregadoJpa.getSituacao()),
				Optional.ofNullable(agregadoJpa.getEnviadoEm()), Optional.ofNullable(agregadoJpa.getExcluidoEm()));
	}

	@Override
	protected Long paraIdentificadorJpa(RelatorioMonitoriaIdentificador identificador) {
		Objects.requireNonNull(identificador);
		return converter(identificador.toString()).orElseThrow(() -> new AgregadoInexistenteExcecao(
				RelatorioMonitoriaServico.IDENTIFICADOR_INEXISTENTE_MODELO.formatted(identificador)));
	}

	/** Um valor que não é número não identifica nenhum relatório. */
	@Override
	public boolean existePorIdentificador(RelatorioMonitoriaIdentificador identificador) {
		Objects.requireNonNull(identificador);
		return converter(identificador.toString()).map(repositorioJpa::existsById).orElse(false);
	}

	@Override
	public boolean existePorMonitor(Email monitor) {
		Objects.requireNonNull(monitor);
		return repositorioJpa.existsByMonitor(monitor.toString());
	}

	@Override
	public boolean existeSalaAtivaComMonitor(Email monitor) {
		Objects.requireNonNull(monitor);
		return repositorioJpa.existeSalaAtivaComMonitor(monitor.toString());
	}
}
