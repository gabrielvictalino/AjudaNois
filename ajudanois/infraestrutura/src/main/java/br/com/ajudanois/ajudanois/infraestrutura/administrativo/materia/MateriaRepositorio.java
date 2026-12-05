package br.com.ajudanois.ajudanois.infraestrutura.administrativo.materia;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

import br.com.ajudanois.ajudanois.dominio.Autorizacao;
import br.com.ajudanois.ajudanois.dominio.Email;
import br.com.ajudanois.ajudanois.dominio.administrativo.materia.Materia;
import br.com.ajudanois.ajudanois.dominio.administrativo.materia.MateriaCodigo;
import br.com.ajudanois.ajudanois.dominio.administrativo.materia.MateriaIdentificador;
import br.com.ajudanois.ajudanois.dominio.administrativo.materia.MateriaServico;
import br.com.ajudanois.ajudanois.dominio.administrativo.materia.spi.IMateriaRepositorio;
import br.com.ajudanois.ajudanois.dominio.administrativo.usuario.SituacaoUsuario;
import dev.sauloaraujo.d5.framework.dominio.AgregadoInexistenteExcecao;
import dev.sauloaraujo.d5.framework.infraestrutura.AgregadoRepositorioAbstrato;

public class MateriaRepositorio extends AgregadoRepositorioAbstrato<MateriaIdentificador, Materia, Long, MateriaJpa>
		implements IMateriaRepositorio {
	private final IMateriaRepositorioJpa repositorioJpa;

	public MateriaRepositorio(IMateriaRepositorioJpa repositorioJpa) {
		super(repositorioJpa, MateriaServico.IDENTIFICADOR_INEXISTENTE_MODELO);
		this.repositorioJpa = Objects.requireNonNull(repositorioJpa);
	}

	private static Optional<Long> converter(MateriaIdentificador identificador) {
		try {
			return Optional.of(Long.valueOf(identificador.toString()));
		} catch (NumberFormatException excecao) {
			return Optional.empty();
		}
	}

	@Override
	protected MateriaJpa paraJpa(Materia agregado) {
		Objects.requireNonNull(agregado);
		var identificador = agregado.getIdentificador().map(this::paraIdentificadorJpa).orElse(null);
		var professores = agregado.getProfessores().stream().map(Email::toString).collect(Collectors.toSet());
		return new MateriaJpa(identificador, agregado.getCodigo().toString(), agregado.getNome(),
				agregado.getDescricao().orElse(null), agregado.isArquivada(), professores);
	}

	@Override
	protected Materia paraAgregado(MateriaJpa jpa) {
		Objects.requireNonNull(jpa);
		var identificador = new MateriaIdentificador(Objects.requireNonNull(jpa.getIdentificador()).toString());
		var professores = jpa.getProfessores().stream().map(Email::new).collect(Collectors.toSet());
		return new Materia(Optional.of(identificador), new MateriaCodigo(jpa.getCodigo()), jpa.getNome(),
				Optional.ofNullable(jpa.getDescricao()), professores, Optional.of(jpa.isArquivada()));
	}

	@Override
	protected Long paraIdentificadorJpa(MateriaIdentificador identificador) {
		Objects.requireNonNull(identificador);
		return converter(identificador).orElseThrow(() -> new AgregadoInexistenteExcecao(
				MateriaServico.IDENTIFICADOR_INEXISTENTE_MODELO.formatted(identificador)));
	}

	@Override
	public boolean existePorCodigo(MateriaCodigo codigo, Optional<MateriaIdentificador> ignorado) {
		Objects.requireNonNull(codigo);
		return repositorioJpa.existePorCodigo(codigo.toString(),
				ignorado.flatMap(MateriaRepositorio::converter).orElse(null));
	}

	/** Em uso por alguma sala (F04) ou por algum processo seletivo (F02). */
	@Override
	public boolean estaEmUso(MateriaIdentificador identificador) {
		Objects.requireNonNull(identificador);
		return converter(identificador)
				.map(materia -> repositorioJpa.usadaPorSala(materia) || repositorioJpa.usadaPorProcessoSeletivo(materia))
				.orElse(false);
	}

	@Override
	public boolean existeProfessorAtivo(Email email) {
		Objects.requireNonNull(email);
		return repositorioJpa.existeUsuario(email.toString(), Autorizacao.PROFESSOR, SituacaoUsuario.REMOVIDO);
	}

	/** Salas ativas da matéria (F04) de que o professor participa. */
	@Override
	public List<String> salasAtivasDoProfessor(MateriaIdentificador identificador, Email professor) {
		Objects.requireNonNull(identificador);
		Objects.requireNonNull(professor);
		return converter(identificador)
				.map(materia -> repositorioJpa.salasAtivasDoProfessor(materia, professor.toString()))
				.orElse(List.of());
	}

	@Override
	public Optional<Materia> buscarPorCodigo(MateriaCodigo codigo) {
		Objects.requireNonNull(codigo);
		return repositorioJpa.buscarPorCodigo(codigo.toString()).map(this::paraAgregado);
	}

	@Override
	public List<Materia> lecionadasPor(Email professor) {
		Objects.requireNonNull(professor);
		return repositorioJpa.lecionadasPor(professor.toString()).stream().map(this::paraAgregado).toList();
	}
}
