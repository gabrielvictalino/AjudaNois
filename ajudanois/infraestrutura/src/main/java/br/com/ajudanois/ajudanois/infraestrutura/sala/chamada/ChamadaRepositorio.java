package br.com.ajudanois.ajudanois.infraestrutura.sala.chamada;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

import br.com.ajudanois.ajudanois.dominio.Email;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.SalaIdentificador;
import br.com.ajudanois.ajudanois.dominio.sala.chamada.Chamada;
import br.com.ajudanois.ajudanois.dominio.sala.chamada.ChamadaIdentificador;
import br.com.ajudanois.ajudanois.dominio.sala.chamada.ChamadaServico;
import br.com.ajudanois.ajudanois.dominio.sala.chamada.CodigoPresenca;
import br.com.ajudanois.ajudanois.dominio.sala.chamada.Presenca;
import br.com.ajudanois.ajudanois.dominio.sala.chamada.spi.IChamadaRepositorio;
import br.com.ajudanois.ajudanois.dominio.sala.postagem.PostagemIdentificador;
import dev.sauloaraujo.d5.framework.dominio.AgregadoInexistenteExcecao;
import dev.sauloaraujo.d5.framework.infraestrutura.AgregadoRepositorioAbstrato;

public class ChamadaRepositorio extends AgregadoRepositorioAbstrato<ChamadaIdentificador, Chamada, Long, ChamadaJpa>
		implements IChamadaRepositorio {
	private final IChamadaRepositorioJpa repositorioJpa;

	public ChamadaRepositorio(IChamadaRepositorioJpa repositorioJpa) {
		super(repositorioJpa, ChamadaServico.IDENTIFICADOR_INEXISTENTE_MODELO);
		this.repositorioJpa = Objects.requireNonNull(repositorioJpa);
	}

	private static Optional<Long> converter(String identificador) {
		try {
			return Optional.of(Long.valueOf(identificador));
		} catch (NumberFormatException excecao) {
			return Optional.empty();
		}
	}

	private static Long sala(SalaIdentificador sala) {
		return converter(sala.toString()).orElseThrow(
				() -> new AgregadoInexistenteExcecao(ChamadaServico.SALA_INEXISTENTE_MODELO.formatted(sala)));
	}

	@Override
	protected ChamadaJpa paraJpa(Chamada agregado) {
		Objects.requireNonNull(agregado);
		var identificador = agregado.getIdentificador().map(this::paraIdentificadorJpa).orElse(null);
		var presencas = agregado.getPresencas().stream()
				.map(presenca -> new PresencaJpa(presenca.aluno().toString(), presenca.registradaEm(),
						presenca.responsavel().map(Email::toString).orElse(null)))
				.toList();
		return new ChamadaJpa(identificador, sala(agregado.getSala()), agregado.getTitulo(), agregado.getDia(),
				agregado.getForma(), agregado.getLimiteHoras().orElse(null),
				agregado.getCodigo().map(CodigoPresenca::toString).orElse(null), agregado.getAbertaPor().toString(),
				agregado.getAbertaEm(), agregado.getEncerradaEm().orElse(null), agregado.isCancelada(),
				agregado.getAlunos().stream().map(Email::toString).collect(Collectors.toSet()), presencas,
				agregado.getAula().flatMap(aula -> converter(aula.toString())).orElse(null));
	}

	@Override
	protected Chamada paraAgregado(ChamadaJpa jpa) {
		Objects.requireNonNull(jpa);
		var identificador = new ChamadaIdentificador(Objects.requireNonNull(jpa.getIdentificador()).toString());
		var presencas = jpa.getPresencas().stream()
				.map(presenca -> new Presenca(new Email(presenca.getAluno()), presenca.getRegistradaEm(),
						Optional.ofNullable(presenca.getResponsavel()).map(Email::new)))
				.toList();
		return new Chamada(Optional.of(identificador), new SalaIdentificador(jpa.getSala().toString()),
				jpa.getTitulo(), jpa.getDia(), jpa.getForma(), Optional.ofNullable(jpa.getLimiteHoras()),
				Optional.ofNullable(jpa.getCodigo()).map(CodigoPresenca::new), new Email(jpa.getAbertaPor()),
				jpa.getAbertaEm(), Optional.ofNullable(jpa.getEncerradaEm()), jpa.isCancelada(),
				jpa.getAlunos().stream().map(Email::new).collect(Collectors.toSet()), presencas,
				Optional.ofNullable(jpa.getAula()).map(aula -> new PostagemIdentificador(aula.toString())));
	}

	@Override
	protected Long paraIdentificadorJpa(ChamadaIdentificador identificador) {
		Objects.requireNonNull(identificador);
		return converter(identificador.toString()).orElseThrow(() -> new AgregadoInexistenteExcecao(
				ChamadaServico.IDENTIFICADOR_INEXISTENTE_MODELO.formatted(identificador)));
	}

	@Override
	public boolean existePorIdentificador(ChamadaIdentificador identificador) {
		Objects.requireNonNull(identificador);
		return converter(identificador.toString()).map(repositorioJpa::existsById).orElse(false);
	}

	@Override
	public boolean existeNaoCanceladaNoDia(SalaIdentificador sala, LocalDate dia) {
		Objects.requireNonNull(sala);
		Objects.requireNonNull(dia);
		return converter(sala.toString())
				.map(identificador -> repositorioJpa.existsBySalaAndDiaAndCanceladaFalse(identificador, dia))
				.orElse(false);
	}

	@Override
	public boolean existeCodigo(CodigoPresenca codigo) {
		Objects.requireNonNull(codigo);
		return repositorioJpa.existsByCodigo(codigo.toString());
	}

	@Override
	public Optional<Chamada> buscarPorCodigo(CodigoPresenca codigo) {
		Objects.requireNonNull(codigo);
		return repositorioJpa.findByCodigo(codigo.toString()).map(this::paraAgregado);
	}

	@Override
	public List<Chamada> listarPorSala(SalaIdentificador sala) {
		Objects.requireNonNull(sala);
		return converter(sala.toString())
				.map(identificador -> repositorioJpa.findBySalaOrderByAbertaEmDesc(identificador).stream()
						.map(this::paraAgregado).toList())
				.orElse(List.of());
	}

	@Override
	public List<Chamada> listarPorAluno(Email aluno) {
		Objects.requireNonNull(aluno);
		return repositorioJpa.listarPorAluno(aluno.toString()).stream().map(this::paraAgregado).toList();
	}
}
