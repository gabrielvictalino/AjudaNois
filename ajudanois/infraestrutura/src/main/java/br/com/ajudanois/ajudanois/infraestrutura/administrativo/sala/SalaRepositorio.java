package br.com.ajudanois.ajudanois.infraestrutura.administrativo.sala;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

import br.com.ajudanois.ajudanois.dominio.Autorizacao;
import br.com.ajudanois.ajudanois.dominio.Email;
import br.com.ajudanois.ajudanois.dominio.administrativo.materia.MateriaIdentificador;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.CodigoConvite;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.ConviteSala;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.Sala;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.SalaIdentificador;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.SalaServico;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.spi.ISalaRepositorio;
import br.com.ajudanois.ajudanois.dominio.administrativo.usuario.SituacaoUsuario;
import dev.sauloaraujo.d5.framework.dominio.AgregadoInexistenteExcecao;
import dev.sauloaraujo.d5.framework.infraestrutura.AgregadoRepositorioAbstrato;

public class SalaRepositorio extends AgregadoRepositorioAbstrato<SalaIdentificador, Sala, Long, SalaJpa>
		implements ISalaRepositorio {
	private final ISalaRepositorioJpa repositorioJpa;

	public SalaRepositorio(ISalaRepositorioJpa repositorioJpa) {
		super(repositorioJpa, SalaServico.IDENTIFICADOR_INEXISTENTE_MODELO);
		this.repositorioJpa = Objects.requireNonNull(repositorioJpa);
	}

	private static Optional<Long> converter(String identificador) {
		try {
			return Optional.of(Long.valueOf(identificador));
		} catch (NumberFormatException excecao) {
			return Optional.empty();
		}
	}

	@Override
	protected SalaJpa paraJpa(Sala agregado) {
		Objects.requireNonNull(agregado);
		var identificador = agregado.getIdentificador().map(this::paraIdentificadorJpa).orElse(null);
		var materia = converter(agregado.getMateria().toString()).orElseThrow(() -> new AgregadoInexistenteExcecao(
				SalaServico.MATERIA_INEXISTENTE_MODELO.formatted(agregado.getMateria())));
		var convites = agregado.getConvites().stream()
				.map(convite -> new ConviteSalaJpa(convite.aluno().toString(), convite.enviadoEm(), convite.situacao()))
				.toList();
		return new SalaJpa(identificador, agregado.getNome(), materia, agregado.getDescricao().orElse(null),
				agregado.getMaximoMonitores(), agregado.getCodigoConvite().toString(),
				agregado.getCriadaPor().toString(), agregado.isArquivada(), agregado.getExcluidaEm().orElse(null),
				textos(agregado.getProfessores()), textos(agregado.getMonitores()), textos(agregado.getAlunos()),
				agregado.getCodigosAnteriores().stream().map(CodigoConvite::toString).collect(Collectors.toSet()),
				convites);
	}

	private static java.util.Set<String> textos(java.util.Set<Email> emails) {
		return emails.stream().map(Email::toString).collect(Collectors.toSet());
	}

	private static java.util.Set<Email> emails(java.util.Set<String> textos) {
		return textos.stream().map(Email::new).collect(Collectors.toSet());
	}

	@Override
	protected Sala paraAgregado(SalaJpa jpa) {
		Objects.requireNonNull(jpa);
		var identificador = new SalaIdentificador(Objects.requireNonNull(jpa.getIdentificador()).toString());
		var convites = jpa.getConvites().stream()
				.map(convite -> new ConviteSala(new Email(convite.getAluno()), convite.getEnviadoEm(),
						convite.getSituacao()))
				.toList();
		return new Sala(Optional.of(identificador), jpa.getNome(), new MateriaIdentificador(jpa.getMateria().toString()),
				Optional.ofNullable(jpa.getDescricao()), emails(jpa.getProfessores()), emails(jpa.getMonitores()),
				emails(jpa.getAlunos()), jpa.getMaximoMonitores(), new CodigoConvite(jpa.getCodigoConvite()),
				jpa.getCodigosAnteriores().stream().map(CodigoConvite::new).collect(Collectors.toSet()),
				new Email(jpa.getCriadaPor()), jpa.isArquivada(), Optional.ofNullable(jpa.getExcluidaEm()), convites);
	}

	@Override
	protected Long paraIdentificadorJpa(SalaIdentificador identificador) {
		Objects.requireNonNull(identificador);
		return converter(identificador.toString()).orElseThrow(() -> new AgregadoInexistenteExcecao(
				SalaServico.IDENTIFICADOR_INEXISTENTE_MODELO.formatted(identificador)));
	}

	@Override
	public boolean existeCodigo(CodigoConvite codigo) {
		Objects.requireNonNull(codigo);
		return repositorioJpa.existsByCodigoConvite(codigo.toString())
				|| repositorioJpa.existeCodigoAnterior(codigo.toString());
	}

	@Override
	public Optional<Sala> buscarPorCodigo(CodigoConvite codigo) {
		Objects.requireNonNull(codigo);
		return repositorioJpa.findByCodigoConvite(codigo.toString()).map(this::paraAgregado);
	}

	@Override
	public boolean existeCodigoAnterior(CodigoConvite codigo) {
		Objects.requireNonNull(codigo);
		return repositorioJpa.existeCodigoAnterior(codigo.toString());
	}

	@Override
	public boolean existeAlunoAtivo(Email email) {
		Objects.requireNonNull(email);
		return repositorioJpa.existeUsuario(email.toString(), Autorizacao.ALUNO, SituacaoUsuario.ATIVO);
	}

	/** Alguma sala escolhida por um processo seletivo (F02, RN006). */
	@Override
	public boolean vinculadaAProcessoSeletivo(SalaIdentificador identificador) {
		Objects.requireNonNull(identificador);
		return converter(identificador.toString()).map(repositorioJpa::vinculadaAProcessoSeletivo).orElse(false);
	}

	/** Processo seletivo (F02) com inscrições abertas ou em avaliação. */
	@Override
	public boolean vinculadaAProcessoSeletivoEmAndamento(SalaIdentificador identificador) {
		Objects.requireNonNull(identificador);
		return converter(identificador.toString()).map(repositorioJpa::vinculadaAProcessoSeletivoEmAndamento)
				.orElse(false);
	}

	@Override
	public long contar() {
		return repositorioJpa.count();
	}

	@Override
	public List<SalaIdentificador> excluidasAntesDe(LocalDate data) {
		Objects.requireNonNull(data);
		return repositorioJpa.excluidasAntesDe(data).stream()
				.map(identificador -> new SalaIdentificador(identificador.toString())).toList();
	}

	@Override
	public List<Sala> participadasPor(Email pessoa) {
		Objects.requireNonNull(pessoa);
		return repositorioJpa.participadasPor(pessoa.toString()).stream().map(this::paraAgregado).toList();
	}
}
