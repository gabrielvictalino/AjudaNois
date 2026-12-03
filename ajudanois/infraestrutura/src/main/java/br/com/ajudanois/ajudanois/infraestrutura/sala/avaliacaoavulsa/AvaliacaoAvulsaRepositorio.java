package br.com.ajudanois.ajudanois.infraestrutura.sala.avaliacaoavulsa;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import br.com.ajudanois.ajudanois.dominio.Email;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.SalaIdentificador;
import br.com.ajudanois.ajudanois.dominio.sala.avaliacaoavulsa.AvaliacaoAvulsa;
import br.com.ajudanois.ajudanois.dominio.sala.avaliacaoavulsa.AvaliacaoAvulsaIdentificador;
import br.com.ajudanois.ajudanois.dominio.sala.avaliacaoavulsa.AvaliacaoAvulsaServico;
import br.com.ajudanois.ajudanois.dominio.sala.avaliacaoavulsa.spi.IAvaliacaoAvulsaRepositorio;
import br.com.ajudanois.ajudanois.infraestrutura.administrativo.sala.ISalaRepositorioJpa;
import dev.sauloaraujo.d5.framework.dominio.AgregadoInexistenteExcecao;
import dev.sauloaraujo.d5.framework.infraestrutura.AgregadoRepositorioAbstrato;

public class AvaliacaoAvulsaRepositorio
		extends AgregadoRepositorioAbstrato<AvaliacaoAvulsaIdentificador, AvaliacaoAvulsa, Long, AvaliacaoAvulsaJpa>
		implements IAvaliacaoAvulsaRepositorio {
	private final IAvaliacaoAvulsaRepositorioJpa repositorioJpa;
	private final ISalaRepositorioJpa salaRepositorioJpa;

	public AvaliacaoAvulsaRepositorio(IAvaliacaoAvulsaRepositorioJpa repositorioJpa,
			ISalaRepositorioJpa salaRepositorioJpa) {
		super(repositorioJpa, AvaliacaoAvulsaServico.IDENTIFICADOR_INEXISTENTE_MODELO);
		this.repositorioJpa = Objects.requireNonNull(repositorioJpa);
		this.salaRepositorioJpa = Objects.requireNonNull(salaRepositorioJpa);
	}

	static Optional<Long> converter(String texto) {
		try {
			return Optional.of(Long.valueOf(texto));
		} catch (NumberFormatException excecao) {
			return Optional.empty();
		}
	}

	static Long sala(SalaIdentificador sala) {
		return converter(sala.toString()).orElseThrow(() -> new AgregadoInexistenteExcecao(
				AvaliacaoAvulsaServico.SALA_INEXISTENTE_MODELO.formatted(sala)));
	}

	@Override
	protected AvaliacaoAvulsaJpa paraJpa(AvaliacaoAvulsa agregado) {
		Objects.requireNonNull(agregado);
		return new AvaliacaoAvulsaJpa(agregado.getIdentificador().map(this::paraIdentificadorJpa).orElse(null),
				salaRepositorioJpa.getReferenceById(sala(agregado.getSala())), agregado.getAutor().toString(),
				agregado.getMonitor().toString(), agregado.getTexto(), agregado.getEnviadaEm(),
				agregado.getEditadaEm().orElse(null), agregado.getExcluidaEm().orElse(null),
				agregado.isOcultaDoAutor());
	}

	@Override
	protected AvaliacaoAvulsa paraAgregado(AvaliacaoAvulsaJpa jpa) {
		Objects.requireNonNull(jpa);
		return new AvaliacaoAvulsa(
				Optional.of(new AvaliacaoAvulsaIdentificador(Objects.requireNonNull(jpa.getIdentificador()).toString())),
				new SalaIdentificador(Objects.requireNonNull(jpa.getSala().getIdentificador()).toString()),
				new Email(jpa.getAutor()), new Email(jpa.getMonitor()), jpa.getTexto(), jpa.getEnviadaEm(),
				Optional.ofNullable(jpa.getEditadaEm()), Optional.ofNullable(jpa.getExcluidaEm()),
				jpa.isOcultaDoAutor());
	}

	@Override
	protected Long paraIdentificadorJpa(AvaliacaoAvulsaIdentificador identificador) {
		Objects.requireNonNull(identificador);
		return converter(identificador.toString()).orElseThrow(() -> new AgregadoInexistenteExcecao(
				AvaliacaoAvulsaServico.IDENTIFICADOR_INEXISTENTE_MODELO.formatted(identificador)));
	}

	@Override
	public boolean existePorIdentificador(AvaliacaoAvulsaIdentificador identificador) {
		Objects.requireNonNull(identificador);
		return converter(identificador.toString()).map(repositorioJpa::existsById).orElse(false);
	}

	@Override
	public boolean existeDoAutorNaSalaDesde(Email autor, SalaIdentificador sala, LocalDateTime desde) {
		Objects.requireNonNull(autor);
		Objects.requireNonNull(sala);
		Objects.requireNonNull(desde);
		return converter(sala.toString())
				.map(identificador -> repositorioJpa.existeDoAutorNaSalaDesde(autor.toString(), identificador, desde))
				.orElse(false);
	}

	@Override
	public List<AvaliacaoAvulsa> daSala(SalaIdentificador sala) {
		Objects.requireNonNull(sala);
		return converter(sala.toString()).map(repositorioJpa::daSala).orElse(List.of()).stream()
				.map(this::paraAgregado).toList();
	}

	@Override
	public List<SalaIdentificador> salasAvaliadas() {
		return repositorioJpa.salasAvaliadas().stream().map(sala -> new SalaIdentificador(sala.toString())).toList();
	}

	@Override
	public List<AvaliacaoAvulsa> visiveisAoAutor(Email autor) {
		Objects.requireNonNull(autor);
		return repositorioJpa.visiveisAoAutor(autor.toString()).stream().map(this::paraAgregado).toList();
	}
}
