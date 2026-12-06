package br.com.ajudanois.ajudanois.dominio.administrativo.materia;

import java.util.HashSet;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

import org.apache.commons.lang3.Validate;

import br.com.ajudanois.ajudanois.dominio.Autorizacao;
import br.com.ajudanois.ajudanois.dominio.Email;
import br.com.ajudanois.ajudanois.dominio.administrativo.materia.spi.IMateriaRepositorio;
import br.com.ajudanois.ajudanois.dominio.evento.IPublicadorEventos;
import dev.sauloaraujo.d5.framework.dominio.impl.AgregadoServicoAbstrato;
import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;

/** Regras da F10 - Gerenciamento de matérias. */
public final class MateriaServico
		extends AgregadoServicoAbstrato<MateriaIdentificador, Materia, MateriaAutorizacoes> {
	public static final String IDENTIFICADOR_INEXISTENTE_MODELO = "Não existe matéria com o identificador %s";
	public static final String IDENTIFICADOR_EXISTENTE_MODELO = "Já existe uma matéria com o identificador %s";
	public static final String CODIGO_EXISTENTE_MODELO = "Já existe uma matéria com o código %s, ativa ou arquivada";
	public static final String PROFESSOR_INEXISTENTE_MODELO = "%s não é um professor ativo";
	public static final String CODIGO_EM_USO = "O código não pode ser alterado porque a matéria já é usada por salas ou processos seletivos";
	public static final String EXCLUSAO_EM_USO = "A matéria já foi usada por salas ou processos seletivos: ela só pode ser arquivada";
	public static final String RETIRADA_PROFESSOR_MODELO = "%s não pode ser retirado da matéria porque participa das salas ativas: %s";
	public static final String PROFESSORES_ARQUIVADA = "Os professores de uma matéria arquivada não podem ser alterados";
	public static final String ARQUIVAMENTO_INDEVIDO = "A matéria só é arquivada ou desarquivada pelas ações próprias";

	private final IMateriaRepositorio repositorio;
	private final IPublicadorEventos publicador;

	public MateriaServico(ISegurancaServico segurancaServico, IMateriaRepositorio repositorio,
			IPublicadorEventos publicador) {
		super(segurancaServico, repositorio, IDENTIFICADOR_EXISTENTE_MODELO, IDENTIFICADOR_INEXISTENTE_MODELO);
		this.repositorio = Objects.requireNonNull(repositorio);
		this.publicador = Objects.requireNonNull(publicador);
	}

	@Override
	public Materia incluir(Materia agregado) {
		var salva = super.incluir(agregado);
		publicador.publicar(
				new ProfessoresMateriaAlterados(salva.getCodigo(), salva.getProfessores(), Set.of(), responsavel()));
		return salva;
	}

	@Override
	public void alterar(Materia agregado) {
		Objects.requireNonNull(agregado);
		var anteriores = agregado.getIdentificador().filter(repositorio::existePorIdentificador)
				.map(identificador -> repositorio.buscarPorIdentificador(identificador).getProfessores())
				.orElse(Set.of());
		super.alterar(agregado);
		var atuais = agregado.getProfessores();
		var adicionados = new HashSet<>(atuais);
		adicionados.removeAll(anteriores);
		var removidos = new HashSet<>(anteriores);
		removidos.removeAll(atuais);
		if (!adicionados.isEmpty() || !removidos.isEmpty()) {
			publicador.publicar(
					new ProfessoresMateriaAlterados(agregado.getCodigo(), adicionados, removidos, responsavel()));
		}
	}

	private String responsavel() {
		var usuario = getSegurancaServico().getUsuario();
		return usuario == null || usuario.isBlank() ? "sistema" : usuario;
	}

	/** RN001: só o coordenador altera matérias; professores e alunos apenas veem. */
	@Override
	public MateriaAutorizacoes criarAutorizacoes(Optional<MateriaIdentificador> identificador) {
		Objects.requireNonNull(identificador);
		var coordenador = getSegurancaServico().possuiAutorizacao(Autorizacao.COORDENADOR.name());
		return new MateriaAutorizacoes(coordenador, true, coordenador, coordenador, coordenador, coordenador);
	}

	@Override
	protected void validarInclusao(Materia agregado) {
		Objects.requireNonNull(agregado);
		Validate.isTrue(!agregado.isArquivada(), ARQUIVAMENTO_INDEVIDO);
	}

	@Override
	protected void validarAlteracao(Materia agregado) {
		Objects.requireNonNull(agregado);
		var identificador = agregado.getIdentificador().orElseThrow();
		var atual = repositorio.buscarPorIdentificador(identificador);

		Validate.isTrue(agregado.isArquivada() == atual.isArquivada(), ARQUIVAMENTO_INDEVIDO);

		// RN008: a matéria arquivada não pode ser atribuída a professores nem retirada deles.
		if (atual.isArquivada()) {
			Validate.validState(agregado.getProfessores().equals(atual.getProfessores()), PROFESSORES_ARQUIVADA);
		}

		// RN004: o código só muda enquanto a matéria não está em uso.
		if (!agregado.getCodigo().equals(atual.getCodigo())) {
			Validate.validState(!repositorio.estaEmUso(identificador), CODIGO_EM_USO);
		}

		// RN012: o professor retirado não pode estar em sala ativa da matéria.
		for (var professor : atual.getProfessores()) {
			if (!agregado.lecionadaPor(professor)) {
				var salas = repositorio.salasAtivasDoProfessor(identificador, professor);
				Validate.validState(salas.isEmpty(), RETIRADA_PROFESSOR_MODELO, professor, String.join(", ", salas));
			}
		}
	}

	@Override
	protected void validarInclusaoAlteracao(Materia agregado) {
		Objects.requireNonNull(agregado);
		validarInexistencia(codigo -> repositorio.existePorCodigo(codigo, agregado.getIdentificador()),
				agregado.getCodigo(), CODIGO_EXISTENTE_MODELO);
		for (var professor : agregado.getProfessores()) {
			validarExistencia(repositorio::existeProfessorAtivo, professor, PROFESSOR_INEXISTENTE_MODELO);
		}
	}

	/** RN009: só a matéria que nunca foi usada pode ser excluída. */
	@Override
	protected void validarExclusao(MateriaIdentificador identificador) {
		Objects.requireNonNull(identificador);
		Validate.validState(!repositorio.estaEmUso(identificador), EXCLUSAO_EM_USO);
	}

	public void arquivar(MateriaIdentificador identificador) {
		Objects.requireNonNull(identificador);
		validarAutorizacao(Optional.of(identificador), MateriaAutorizacoes::getArquivar);
		validarExistencia(identificador);
		repositorio.alterar(repositorio.buscarPorIdentificador(identificador).arquivar());
	}

	public void desarquivar(MateriaIdentificador identificador) {
		Objects.requireNonNull(identificador);
		validarAutorizacao(Optional.of(identificador), MateriaAutorizacoes::getDesarquivar);
		validarExistencia(identificador);
		repositorio.alterar(repositorio.buscarPorIdentificador(identificador).desarquivar());
	}

	/**
	 * Cadastra, ao criar o site, as {@link MateriasIniciais} que ainda não existem, com o professor
	 * inicial lecionando todas (RN011). As que já existem ficam como estão.
	 */
	public void cadastrarMateriasIniciais(Email professor) {
		Objects.requireNonNull(professor);
		for (var inicial : MateriasIniciais.TODAS) {
			var codigo = new MateriaCodigo(inicial.codigo());
			if (!repositorio.existePorCodigo(codigo, Optional.empty())) {
				repositorio.incluir(new Materia(Optional.empty(), codigo, inicial.nome(), Optional.empty(),
						Set.of(professor), Optional.of(false)));
			}
		}
	}
}
