package br.com.ajudanois.ajudanois.infraestrutura.certificacao.configuracaohoras;

import java.util.Objects;
import java.util.Optional;

import br.com.ajudanois.ajudanois.dominio.certificacao.configuracaohoras.ConfiguracaoHoras;
import br.com.ajudanois.ajudanois.dominio.certificacao.configuracaohoras.ConfiguracaoHorasIdentificador;
import br.com.ajudanois.ajudanois.dominio.certificacao.configuracaohoras.ConfiguracaoHorasServico;
import br.com.ajudanois.ajudanois.dominio.certificacao.configuracaohoras.spi.IConfiguracaoHorasRepositorio;
import dev.sauloaraujo.d5.framework.dominio.AgregadoInexistenteExcecao;
import dev.sauloaraujo.d5.framework.infraestrutura.AgregadoRepositorioAbstrato;

public class ConfiguracaoHorasRepositorio extends
		AgregadoRepositorioAbstrato<ConfiguracaoHorasIdentificador, ConfiguracaoHoras, Long, ConfiguracaoHorasJpa>
		implements IConfiguracaoHorasRepositorio {
	private final IConfiguracaoHorasRepositorioJpa repositorioJpa;

	public ConfiguracaoHorasRepositorio(IConfiguracaoHorasRepositorioJpa repositorioJpa) {
		super(repositorioJpa, ConfiguracaoHorasServico.IDENTIFICADOR_INEXISTENTE_MODELO);
		this.repositorioJpa = Objects.requireNonNull(repositorioJpa);
	}

	private static Optional<Long> converter(String valor) {
		try {
			return Optional.of(Long.valueOf(valor));
		} catch (NumberFormatException excecao) {
			return Optional.empty();
		}
	}

	@Override
	protected ConfiguracaoHorasJpa paraJpa(ConfiguracaoHoras agregado) {
		Objects.requireNonNull(agregado);
		return new ConfiguracaoHorasJpa(agregado.getIdentificador().map(this::paraIdentificadorJpa).orElse(null),
				agregado.getHorasPorMonitoria(), agregado.getMonitoriasComHoras());
	}

	@Override
	protected ConfiguracaoHoras paraAgregado(ConfiguracaoHorasJpa agregadoJpa) {
		Objects.requireNonNull(agregadoJpa);
		return new ConfiguracaoHoras(
				Optional.of(new ConfiguracaoHorasIdentificador(
						Objects.requireNonNull(agregadoJpa.getIdentificador()).toString())),
				agregadoJpa.getHorasPorMonitoria(), agregadoJpa.getMonitoriasComHoras());
	}

	@Override
	protected Long paraIdentificadorJpa(ConfiguracaoHorasIdentificador identificador) {
		Objects.requireNonNull(identificador);
		return converter(identificador.toString()).orElseThrow(() -> new AgregadoInexistenteExcecao(
				ConfiguracaoHorasServico.IDENTIFICADOR_INEXISTENTE_MODELO.formatted(identificador)));
	}

	@Override
	public boolean existePorIdentificador(ConfiguracaoHorasIdentificador identificador) {
		Objects.requireNonNull(identificador);
		return converter(identificador.toString()).map(repositorioJpa::existsById).orElse(false);
	}

	@Override
	public Optional<ConfiguracaoHoras> atual() {
		return repositorioJpa.findFirstByOrderByIdentificadorAsc().map(this::paraAgregado);
	}
}
