package br.com.ajudanois.ajudanois.infraestrutura.sala.avaliacaopostada;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Optional;

import br.com.ajudanois.ajudanois.dominio.Email;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.SalaIdentificador;
import br.com.ajudanois.ajudanois.dominio.sala.avaliacaopostada.AvaliacaoPostada;
import br.com.ajudanois.ajudanois.dominio.sala.avaliacaopostada.AvaliacaoPostadaIdentificador;
import br.com.ajudanois.ajudanois.dominio.sala.avaliacaopostada.AvaliacaoPostadaServico;
import br.com.ajudanois.ajudanois.dominio.sala.avaliacaopostada.RespostaAvaliacao;
import br.com.ajudanois.ajudanois.dominio.sala.avaliacaopostada.spi.IAvaliacaoPostadaRepositorio;
import br.com.ajudanois.ajudanois.infraestrutura.administrativo.sala.ISalaRepositorioJpa;
import dev.sauloaraujo.d5.framework.dominio.AgregadoInexistenteExcecao;
import dev.sauloaraujo.d5.framework.infraestrutura.AgregadoRepositorioAbstrato;

public class AvaliacaoPostadaRepositorio extends
		AgregadoRepositorioAbstrato<AvaliacaoPostadaIdentificador, AvaliacaoPostada, Long, AvaliacaoPostadaJpa>
		implements IAvaliacaoPostadaRepositorio {
	private final IAvaliacaoPostadaRepositorioJpa repositorioJpa;
	private final ISalaRepositorioJpa salaRepositorioJpa;

	public AvaliacaoPostadaRepositorio(IAvaliacaoPostadaRepositorioJpa repositorioJpa,
			ISalaRepositorioJpa salaRepositorioJpa) {
		super(repositorioJpa, AvaliacaoPostadaServico.IDENTIFICADOR_INEXISTENTE_MODELO);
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

	@Override
	protected AvaliacaoPostadaJpa paraJpa(AvaliacaoPostada agregado) {
		Objects.requireNonNull(agregado);
		var sala = converter(agregado.getSala().toString()).orElseThrow(() -> new AgregadoInexistenteExcecao(
				AvaliacaoPostadaServico.SALA_INEXISTENTE_MODELO.formatted(agregado.getSala())));
		var respostas = agregado.getRespostas().stream()
				.map(resposta -> new RespostaAvaliacaoJpa(resposta.getAutor().toString(),
						resposta.getMonitor().toString(), resposta.getNota(), resposta.getTexto(),
						resposta.getEnviadaEm(), resposta.getEditadaEm().orElse(null),
						resposta.getExcluidaEm().orElse(null), resposta.isOcultaDoAutor()))
				.toList();
		return new AvaliacaoPostadaJpa(agregado.getIdentificador().map(this::paraIdentificadorJpa).orElse(null),
				salaRepositorioJpa.getReferenceById(sala), agregado.getProfessor().toString(), agregado.getTitulo(),
				agregado.getPrazo(), agregado.getInstrucoes().orElse(null), agregado.getPostadaEm(), respostas,
				agregado.getEncerradaEm().orElse(null));
	}

	@Override
	protected AvaliacaoPostada paraAgregado(AvaliacaoPostadaJpa jpa) {
		Objects.requireNonNull(jpa);
		var respostas = jpa.getRespostas().stream()
				.map(resposta -> new RespostaAvaliacao(new Email(resposta.getAutor()), new Email(resposta.getMonitor()),
						resposta.getEstrelas(), resposta.getTexto(), resposta.getEnviadaEm(),
						Optional.ofNullable(resposta.getEditadaEm()), Optional.ofNullable(resposta.getExcluidaEm()),
						resposta.isOcultaDoAutor()))
				.toList();
		return new AvaliacaoPostada(
				Optional.of(new AvaliacaoPostadaIdentificador(Objects.requireNonNull(jpa.getIdentificador()).toString())),
				new SalaIdentificador(Objects.requireNonNull(jpa.getSala().getIdentificador()).toString()),
				new Email(jpa.getProfessor()), jpa.getTitulo(), jpa.getPrazo(), Optional.ofNullable(jpa.getInstrucoes()),
				jpa.getPostadaEm(), respostas, Optional.ofNullable(jpa.getEncerradaEm()));
	}

	@Override
	protected Long paraIdentificadorJpa(AvaliacaoPostadaIdentificador identificador) {
		Objects.requireNonNull(identificador);
		return converter(identificador.toString()).orElseThrow(() -> new AgregadoInexistenteExcecao(
				AvaliacaoPostadaServico.IDENTIFICADOR_INEXISTENTE_MODELO.formatted(identificador)));
	}

	@Override
	public boolean existePorIdentificador(AvaliacaoPostadaIdentificador identificador) {
		Objects.requireNonNull(identificador);
		return converter(identificador.toString()).map(repositorioJpa::existsById).orElse(false);
	}

	@Override
	public boolean existePorSala(SalaIdentificador sala) {
		Objects.requireNonNull(sala);
		return converter(sala.toString()).map(repositorioJpa::existePorSala).orElse(false);
	}

	@Override
	public AvaliacaoPostada buscarPorSala(SalaIdentificador sala) {
		Objects.requireNonNull(sala);
		return converter(sala.toString()).flatMap(repositorioJpa::buscarPorSala).map(this::paraAgregado)
				.orElseThrow(() -> new NoSuchElementException(AvaliacaoPostadaServico.SEM_AVALIACAO_NA_SALA));
	}

	@Override
	public List<SalaIdentificador> salasComAvaliacao() {
		return repositorioJpa.salasComAvaliacao().stream().map(sala -> new SalaIdentificador(sala.toString()))
				.toList();
	}

	@Override
	public List<AvaliacaoPostada> respondidasPor(Email aluno) {
		Objects.requireNonNull(aluno);
		return repositorioJpa.respondidasPor(aluno.toString()).stream().map(this::paraAgregado).toList();
	}
}
