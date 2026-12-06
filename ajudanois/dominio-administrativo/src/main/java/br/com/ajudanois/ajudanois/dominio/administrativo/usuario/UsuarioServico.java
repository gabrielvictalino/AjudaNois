package br.com.ajudanois.ajudanois.dominio.administrativo.usuario;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

import org.apache.commons.lang3.Validate;

import br.com.ajudanois.ajudanois.dominio.Autorizacao;
import br.com.ajudanois.ajudanois.dominio.Email;
import br.com.ajudanois.ajudanois.dominio.administrativo.materia.Materia;
import br.com.ajudanois.ajudanois.dominio.administrativo.materia.MateriaCodigo;
import br.com.ajudanois.ajudanois.dominio.administrativo.materia.MateriaServico;
import br.com.ajudanois.ajudanois.dominio.administrativo.materia.spi.IMateriaRepositorio;
import br.com.ajudanois.ajudanois.dominio.administrativo.usuario.spi.ICodificadorSenha;
import br.com.ajudanois.ajudanois.dominio.administrativo.usuario.spi.IUsuarioRepositorio;
import br.com.ajudanois.ajudanois.dominio.evento.IPublicadorEventos;

import dev.sauloaraujo.d5.framework.dominio.impl.AgregadoServicoAbstrato;
import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;

/** Regras da F09 - Gerenciamento de usuários. */
public final class UsuarioServico extends AgregadoServicoAbstrato<Email, Usuario, UsuarioAutorizacoes> {
	public static final String IDENTIFICADOR_INEXISTENTE_MODELO = "Não existe usuário com o e-mail %s";
	public static final String IDENTIFICADOR_EXISTENTE_MODELO = "Já existe um usuário com o e-mail %s";
	public static final String SEM_ACESSO = "Seu e-mail não tem acesso. Fale com a coordenação.";
	public static final String EMAIL_JA_AUTORIZADO = "E-mail já autorizado";
	public static final String PAPEL_DIFERENTE = "E-mail removido com outro papel; o papel não pode ser alterado";
	public static final String SENHA_CURTA = "A senha tem no mínimo " + UsuarioServico.TAMANHO_MINIMO_SENHA
			+ " caracteres";
	public static final int TAMANHO_MINIMO_SENHA = 8;
	public static final String MATRICULA_EXISTENTE = "Já existe um usuário com essa matrícula";
	public static final String REMOVER_A_SI_MESMO = "Nenhum coordenador remove a si mesmo";
	public static final String ULTIMO_COORDENADOR = "O último coordenador ativo não pode ser removido";
	public static final String UNICO_PROFESSOR_MODELO = "O professor é o único da matéria %s e não pode sair dela até outro professor ser alocado";
	public static final String MATERIA_INDISPONIVEL_MODELO = "A matéria %s não existe ou está arquivada";

	private final IUsuarioRepositorio repositorio;
	/** RN008: o login do coordenador inicial. */
	public static final Email COORDENADOR_INICIAL = new Email("coord@email.com");
	public static final String SENHA_COORDENADOR_INICIAL = "senha";
	/** Professor e aluno iniciais, para testar o site sem depender de convites. */
	public static final Email PROFESSOR_INICIAL = new Email("prof@email.com");
	public static final Email ALUNO_INICIAL = new Email("aluno@email.com");
	public static final String MATRICULA_ALUNO_INICIAL = "2024300050";
	public static final String SENHA_INICIAL = "senha";

	private final IMateriaRepositorio materias;
	private final ICodificadorSenha codificadorSenha;
	private final IPublicadorEventos publicador;

	public UsuarioServico(ISegurancaServico segurancaServico, IUsuarioRepositorio repositorio,
			IMateriaRepositorio materias, ICodificadorSenha codificadorSenha, IPublicadorEventos publicador) {
		super(segurancaServico, repositorio, IDENTIFICADOR_EXISTENTE_MODELO, IDENTIFICADOR_INEXISTENTE_MODELO);

		this.repositorio = Objects.requireNonNull(repositorio);
		this.materias = Objects.requireNonNull(materias);
		this.codificadorSenha = Objects.requireNonNull(codificadorSenha);
		this.publicador = Objects.requireNonNull(publicador);
	}

	@Override
	public UsuarioAutorizacoes criarAutorizacoes(Optional<Email> identificador) {
		Objects.requireNonNull(identificador);

		var coordenador = getSegurancaServico().possuiAutorizacao(Autorizacao.COORDENADOR.name());
		var outro = identificador.map(email -> !email.toString().equals(getSegurancaServico().getUsuario()))
				.orElse(true);
		return new UsuarioAutorizacoes(coordenador, coordenador, coordenador, coordenador && outro, coordenador);
	}

	/**
	 * A coordenação adiciona um usuário com o e-mail, o papel, o nome e, se for aluno, a matrícula
	 * (RN002). Ele recebe o convite por e-mail (RN003); um e-mail removido é autorizado de novo e
	 * recupera o histórico (RN006).
	 */
	public void adicionar(Email email, Autorizacao papel, String nome, Optional<String> matricula,
			List<String> materias) {
		Objects.requireNonNull(email);
		Objects.requireNonNull(papel);
		Objects.requireNonNull(nome);
		Objects.requireNonNull(matricula);
		Objects.requireNonNull(materias);

		validarAutorizacao(Optional.empty(), UsuarioAutorizacoes::getAutorizar);
		Validate.isTrue(papel == Autorizacao.PROFESSOR || materias.isEmpty(), Usuario.MATERIAS_SO_PROFESSOR);

		var convite = novoConvite();
		var existe = repositorio.existePorIdentificador(email);
		List<String> atuais = List.of();
		Usuario novo;
		if (!existe) {
			novo = Usuario.autorizar(email, papel, nome, matricula, materias, convite,
					alteracao("Usuário adicionado como " + papel.name().toLowerCase()));
		} else {
			var usuario = repositorio.buscarPorIdentificador(email);
			Validate.validState(usuario.getSituacao() == SituacaoUsuario.REMOVIDO, EMAIL_JA_AUTORIZADO);
			Validate.validState(usuario.getPapel() == papel, PAPEL_DIFERENTE);
			atuais = usuario.getMaterias();
			novo = usuario.reautorizar(papel, nome, matricula, materias, convite,
					alteracao("Usuário adicionado de novo como " + papel.name().toLowerCase()));
		}
		novo.getMatricula().ifPresent(valor -> Validate.validState(!repositorio.existePorMatricula(valor, email),
				MATRICULA_EXISTENTE));

		var mudancas = mudancasNasMaterias(email, atuais, novo.getMaterias());

		if (existe) {
			repositorio.alterar(novo);
		} else {
			repositorio.incluir(novo);
		}
		mudancas.forEach(this.materias::alterar);
		if (novo.getSituacao() == SituacaoUsuario.CONVITE_PENDENTE) {
			enviarConvite(email, papel, convite);
		}
	}

	/** Reenvia o convite pendente por e-mail, com um código novo (RN003). */
	public void reenviarConvite(Email email) {
		Objects.requireNonNull(email);

		validarAutorizacao(Optional.of(email), UsuarioAutorizacoes::getGerenciarConvite);
		validarExistencia(email);

		var usuario = repositorio.buscarPorIdentificador(email);
		var convite = novoConvite();
		repositorio.alterar(usuario.reenviarConvite(convite, alteracao("Convite reenviado")));
		enviarConvite(email, usuario.getPapel(), convite);
	}

	/** Cancela o convite pendente, o que retira o e-mail da lista de autorizados (RN003). */
	public void cancelarConvite(Email email) {
		Objects.requireNonNull(email);

		validarAutorizacao(Optional.of(email), UsuarioAutorizacoes::getGerenciarConvite);
		validarExistencia(email);

		var usuario = repositorio.buscarPorIdentificador(email);
		var cancelado = usuario.cancelarConvite(alteracao("Convite cancelado"));
		var saidas = saidaDasMaterias(email);
		if (usuario.getHistorico().size() == 1) {
			// Só tinha a autorização: o e-mail sai da lista sem deixar rastro.
			repositorio.excluir(email);
		} else {
			// Já tinha histórico (foi removido antes): o histórico é mantido (RN006).
			repositorio.alterar(cancelado);
		}
		saidas.forEach(materias::alterar);
	}

	/** Remove o acesso do usuário, mantendo o histórico (RN006 e RN007). */
	public void remover(Email email) {
		Objects.requireNonNull(email);

		Validate.validState(!email.toString().equals(getSegurancaServico().getUsuario()), REMOVER_A_SI_MESMO);
		validarAutorizacao(Optional.of(email), UsuarioAutorizacoes::getRemover);
		validarExistencia(email);

		var usuario = repositorio.buscarPorIdentificador(email);
		if (usuario.getPapel() == Autorizacao.COORDENADOR && usuario.getSituacao() == SituacaoUsuario.ATIVO) {
			Validate.validState(repositorio.contarCoordenadoresAtivos() > 1, ULTIMO_COORDENADOR);
		}
		var saidas = saidaDasMaterias(email);

		repositorio.alterar(usuario.remover(alteracao("Acesso removido")));
		saidas.forEach(materias::alterar);
		publicador.publicar(new UsuarioRemovido(email, usuario.getPapel()));
	}

	/** Define as matérias que o professor leciona (RN011). */
	public void alterarMaterias(Email email, List<String> materias) {
		Objects.requireNonNull(email);
		Objects.requireNonNull(materias);

		validarAutorizacao(Optional.of(email), UsuarioAutorizacoes::getAlterarMaterias);
		validarExistencia(email);

		var usuario = repositorio.buscarPorIdentificador(email);
		var novas = materias.stream().map(String::strip).filter(materia -> !materia.isEmpty()).distinct().toList();
		var descricao = novas.isEmpty() ? "Matérias alteradas: nenhuma"
				: "Matérias alteradas: " + String.join(", ", novas);
		var alterado = usuario.alterarMaterias(novas, alteracao(descricao));
		var mudancas = mudancasNasMaterias(email, usuario.getMaterias(), novas);

		repositorio.alterar(alterado);
		mudancas.forEach(this.materias::alterar);
	}

	/** Primeiro acesso pelo link do convite (RN004): a pessoa cria a senha. Não exige login. */
	public void concluirPrimeiroAcesso(Email email, String codigo, String senha) {
		Objects.requireNonNull(email);
		Objects.requireNonNull(codigo);
		Objects.requireNonNull(senha);

		Validate.validState(repositorio.existePorIdentificador(email), SEM_ACESSO);
		var usuario = repositorio.buscarPorIdentificador(email);
		Validate.validState(usuario.getSituacao() != SituacaoUsuario.REMOVIDO, SEM_ACESSO);
		Validate.isTrue(senha.length() >= TAMANHO_MINIMO_SENHA, SENHA_CURTA);

		repositorio.alterar(usuario.concluirPrimeiroAcesso(codigo,
				new AlteracaoUsuario(LocalDateTime.now(), Usuario.PRIMEIRO_ACESSO, email.toString())));
		repositorio.definirSenha(email, codificadorSenha.codificar(senha));
	}

	/**
	 * RN011 e F10 (RN011): as matérias do professor são guardadas nos professores de cada matéria, então o
	 * que muda aqui muda na matéria. Só entram matérias ativas; a matéria retirada continua com outro
	 * professor (F10, RN011), e o professor não pode estar em sala ativa dela (F10, RN012). As matérias
	 * arquivadas não aparecem entre as atuais e não mudam (F10, RN008).
	 */
	private List<Materia> mudancasNasMaterias(Email email, List<String> atuais, List<String> novas) {
		var mudancas = new ArrayList<Materia>();
		for (var codigo : novas) {
			if (!atuais.contains(codigo)) {
				mudancas.add(materiaAtiva(codigo).comProfessor(email));
			}
		}
		for (var codigo : atuais) {
			if (!novas.contains(codigo)) {
				var materia = materiaAtiva(codigo);
				validarOutroProfessor(materia, email);
				var salas = materias.salasAtivasDoProfessor(materia.getIdentificador().orElseThrow(), email);
				Validate.validState(salas.isEmpty(), MateriaServico.RETIRADA_PROFESSOR_MODELO, email,
						String.join(", ", salas));
				mudancas.add(materia.semProfessor(email));
			}
		}
		return mudancas;
	}

	/**
	 * RN006: quem sai da plataforma sai de todas as matérias, desde que nenhuma fique sem professor e
	 * o professor não participe de nenhuma sala ativa da matéria (F10, RN011 e RN012).
	 */
	private List<Materia> saidaDasMaterias(Email email) {
		var lecionadas = materias.lecionadasPor(email);
		for (var materia : lecionadas) {
			validarOutroProfessor(materia, email);
			var salas = materias.salasAtivasDoProfessor(materia.getIdentificador().orElseThrow(), email);
			Validate.validState(salas.isEmpty(), MateriaServico.RETIRADA_PROFESSOR_MODELO, email,
					String.join(", ", salas));
		}
		return lecionadas.stream().map(materia -> materia.semProfessor(email)).toList();
	}

	private Materia materiaAtiva(String codigo) {
		var materia = materias.buscarPorCodigo(new MateriaCodigo(codigo)).filter(achada -> !achada.isArquivada());
		Validate.validState(materia.isPresent(), MATERIA_INDISPONIVEL_MODELO, codigo);
		return materia.get();
	}

	private static void validarOutroProfessor(Materia materia, Email email) {
		Validate.validState(materia.getProfessores().stream().anyMatch(professor -> !professor.equals(email)),
				UNICO_PROFESSOR_MODELO, materia.getCodigo());
	}

	/**
	 * RN008: o coordenador inicial é cadastrado ao criar o site, já ativo, com o e-mail
	 * {@link #COORDENADOR_INICIAL} e a senha {@value #SENHA_COORDENADOR_INICIAL}. Se ele já existe, nada muda.
	 */
	public void cadastrarCoordenadorInicial() {
		cadastrarInicial(COORDENADOR_INICIAL, Autorizacao.COORDENADOR, "Coordenação", Optional.empty(), List.of(),
				SENHA_COORDENADOR_INICIAL, "Coordenador inicial cadastrado ao criar o site");
	}

	/**
	 * O professor inicial ({@link #PROFESSOR_INICIAL}) é cadastrado ao criar o site, já ativo, lecionando
	 * as matérias informadas. Se ele já existe, nada muda.
	 */
	public void cadastrarProfessorInicial(List<String> materias) {
		cadastrarInicial(PROFESSOR_INICIAL, Autorizacao.PROFESSOR, "Professor", Optional.empty(), materias,
				SENHA_INICIAL, "Professor inicial cadastrado ao criar o site");
	}

	/**
	 * O aluno inicial ({@link #ALUNO_INICIAL}) é cadastrado ao criar o site, já ativo, com a matrícula
	 * {@value #MATRICULA_ALUNO_INICIAL}. Se ele já existe, nada muda.
	 */
	public void cadastrarAlunoInicial() {
		cadastrarInicial(ALUNO_INICIAL, Autorizacao.ALUNO, "Aluno", Optional.of(MATRICULA_ALUNO_INICIAL), List.of(),
				SENHA_INICIAL, "Aluno inicial cadastrado ao criar o site");
	}

	/**
	 * Usuário dos dados de teste, já ativo e com a senha {@value #SENHA_INICIAL}. Se ele já existe,
	 * nada muda.
	 */
	public void cadastrarUsuarioTeste(Email email, Autorizacao papel, String nome, Optional<String> matricula) {
		cadastrarInicial(email, papel, nome, matricula, List.of(), SENHA_INICIAL,
				"Usuário de teste cadastrado ao criar o site");
	}

	private void cadastrarInicial(Email email, Autorizacao papel, String nome, Optional<String> matricula,
			List<String> materias, String senha, String descricao) {
		if (repositorio.existePorIdentificador(email)) {
			return;
		}
		repositorio.incluir(new Usuario(email, papel, SituacaoUsuario.ATIVO, Optional.of(nome), matricula,
				List.copyOf(materias), Optional.empty(),
				List.of(new AlteracaoUsuario(LocalDateTime.now(), descricao, "sistema"))));
		repositorio.definirSenha(email, codificadorSenha.codificar(senha));
	}

	private void enviarConvite(Email email, Autorizacao papel, Convite convite) {
		publicador.publicar(new ConviteAcessoEnviado(email, papel, convite));
	}

	private Convite novoConvite() {
		return new Convite(UUID.randomUUID().toString());
	}

	private AlteracaoUsuario alteracao(String descricao) {
		return new AlteracaoUsuario(LocalDateTime.now(), descricao, getSegurancaServico().getUsuario());
	}
}
