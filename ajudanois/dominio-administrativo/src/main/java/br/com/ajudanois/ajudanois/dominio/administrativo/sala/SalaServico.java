package br.com.ajudanois.ajudanois.dominio.administrativo.sala;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

import org.apache.commons.lang3.Validate;

import br.com.ajudanois.ajudanois.dominio.Autorizacao;
import br.com.ajudanois.ajudanois.dominio.Email;
import br.com.ajudanois.ajudanois.dominio.administrativo.materia.Materia;
import br.com.ajudanois.ajudanois.dominio.administrativo.materia.MateriaIdentificador;
import br.com.ajudanois.ajudanois.dominio.administrativo.materia.spi.IMateriaRepositorio;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.spi.ISalaRepositorio;
import br.com.ajudanois.ajudanois.dominio.evento.IPublicadorEventos;
import dev.sauloaraujo.d5.framework.dominio.impl.AgregadoServicoAbstrato;
import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;

/**
 * Regras da F04 - Gerenciamento de salas. Aqui "professor" é o professor ou o coordenador, e quem
 * "gerencia" a sala é o coordenador ou um professor da sala (RN001).
 */
public final class SalaServico extends AgregadoServicoAbstrato<SalaIdentificador, Sala, SalaAutorizacoes> {
	public static final String IDENTIFICADOR_INEXISTENTE_MODELO = "Não existe sala com o identificador %s";
	public static final String IDENTIFICADOR_EXISTENTE_MODELO = "Já existe uma sala com o identificador %s";
	public static final String MATERIA_INEXISTENTE_MODELO = "Não existe matéria com o identificador %s";
	public static final String MATERIA_ARQUIVADA = "A matéria está arquivada: escolha uma matéria ativa";
	public static final String MATERIA_NAO_LECIONADA = "Você só cria salas das matérias que leciona";
	public static final String MATERIA_BLOQUEADA = "A matéria não pode mais ser alterada porque a sala já tem monitores ou está vinculada a um processo seletivo";
	public static final String PROFESSOR_NAO_LECIONA_MODELO = "%s não leciona a matéria da sala";
	public static final String CODIGO_EXISTENTE = "O código de convite já foi usado por outra sala";
	public static final String ALTERACAO_INDEVIDA = "Participantes, código, convites e situação da sala mudam só pelas ações próprias";
	public static final String INCLUSAO_INDEVIDA = "A sala nova começa ativa, sem alunos, monitores nem convites, com quem a cria como professor";
	public static final String EM_PROCESSO_SELETIVO = "A sala está vinculada a um processo seletivo com inscrições abertas ou em avaliação";
	public static final String SOMENTE_ALUNOS = "Somente alunos entram nas salas pelo código de convite";
	public static final String CODIGO_INVALIDO = "Código de convite inválido: confira as letras e os números";
	public static final String CODIGO_ANTIGO = "Este código de convite foi substituído por um novo: peça o código atual ao professor";
	public static final String CODIGO_SALA_EXCLUIDA = "A sala deste código foi excluída";
	public static final String CODIGO_SALA_ARQUIVADA_MODELO = "A sala %s está arquivada e não aceita novas entradas";
	public static final String EMAIL_INVALIDO = "E-mail inválido";
	public static final String NAO_E_ALUNO = "não é um aluno cadastrado";
	public static final String JA_PARTICIPA = "já participa da sala";
	public static final String JA_CONVIDADO = "já tem um convite pendente";
	public static final String NENHUM_EMAIL = "Informe pelo menos um e-mail";

	private static final int TENTATIVAS_CODIGO = 20;

	private final ISalaRepositorio repositorio;
	private final IMateriaRepositorio materiaRepositorio;
	private final IPublicadorEventos publicador;

	public SalaServico(ISegurancaServico segurancaServico, ISalaRepositorio repositorio,
			IMateriaRepositorio materiaRepositorio, IPublicadorEventos publicador) {
		super(segurancaServico, repositorio, IDENTIFICADOR_EXISTENTE_MODELO, IDENTIFICADOR_INEXISTENTE_MODELO);
		this.repositorio = Objects.requireNonNull(repositorio);
		this.materiaRepositorio = Objects.requireNonNull(materiaRepositorio);
		this.publicador = Objects.requireNonNull(publicador);
	}

	private boolean possui(Autorizacao autorizacao) {
		return getSegurancaServico().possuiAutorizacao(autorizacao.name());
	}

	private Email usuario() {
		return new Email(getSegurancaServico().getUsuario());
	}

	private static LocalDate hoje() {
		return LocalDate.now();
	}

	/** RN001, RN010, RN011 e RN012. */
	@Override
	public SalaAutorizacoes criarAutorizacoes(Optional<SalaIdentificador> identificador) {
		Objects.requireNonNull(identificador);
		var coordenador = possui(Autorizacao.COORDENADOR);
		var professor = possui(Autorizacao.PROFESSOR);
		var aluno = possui(Autorizacao.ALUNO);
		var cria = coordenador || professor;

		var sala = identificador.filter(repositorio::existePorIdentificador).map(repositorio::buscarPorIdentificador);
		if (sala.isEmpty()) {
			// Sem sala: vale o papel; a existência é conferida depois, com a mensagem própria.
			return new SalaAutorizacoes(cria, true, cria, coordenador, cria, cria, cria, cria, cria, cria, coordenador,
					aluno);
		}

		var atual = sala.get();
		var eu = usuario();
		var situacao = atual.getSituacao();
		var excluida = situacao == SituacaoSala.EXCLUIDA;
		var ativa = situacao == SituacaoSala.ATIVA;
		var gerencia = coordenador || (professor && atual.ehProfessor(eu));
		return new SalaAutorizacoes(cria, coordenador || (!excluida && atual.participa(eu)), gerencia && ativa,
				coordenador && !excluida, gerencia && !excluida, gerencia && ativa,
				gerencia && situacao == SituacaoSala.ARQUIVADA, gerencia && ativa, gerencia && ativa,
				gerencia && !excluida, coordenador && excluida, aluno && !excluida && atual.ehAluno(eu));
	}

	/** RN003: matéria cadastrada e ativa; o professor só usa as matérias que leciona. */
	private Materia validarMateria(MateriaIdentificador identificador) {
		validarExistencia(materiaRepositorio::existePorIdentificador, identificador, MATERIA_INEXISTENTE_MODELO);
		var materia = materiaRepositorio.buscarPorIdentificador(identificador);
		Validate.validState(!materia.isArquivada(), MATERIA_ARQUIVADA);
		if (!possui(Autorizacao.COORDENADOR)) {
			Validate.validState(materia.lecionadaPor(usuario()), MATERIA_NAO_LECIONADA);
		}
		return materia;
	}

	/** RN004: só entram na sala professores que lecionam a matéria; quem criou a sala já está nela. */
	private static void validarProfessores(Sala sala, Materia materia, Set<Email> jaConferidos) {
		for (var professor : sala.getProfessores()) {
			if (!professor.equals(sala.getCriadaPor()) && !jaConferidos.contains(professor)) {
				Validate.validState(materia.lecionadaPor(professor), PROFESSOR_NAO_LECIONA_MODELO, professor);
			}
		}
	}

	@Override
	protected void validarInclusao(Sala agregado) {
		Objects.requireNonNull(agregado);
		var nova = agregado.getSituacao() == SituacaoSala.ATIVA && agregado.getAlunos().isEmpty()
				&& agregado.getMonitores().isEmpty() && agregado.getConvites().isEmpty()
				&& agregado.getCodigosAnteriores().isEmpty() && agregado.getCriadaPor().equals(usuario())
				&& agregado.ehProfessor(agregado.getCriadaPor());
		Validate.isTrue(nova, INCLUSAO_INDEVIDA);
		validarProfessores(agregado, validarMateria(agregado.getMateria()), Set.of());
		Validate.validState(!repositorio.existeCodigo(agregado.getCodigoConvite()), CODIGO_EXISTENTE);
	}

	@Override
	protected void validarAlteracao(Sala agregado) {
		Objects.requireNonNull(agregado);
		var identificador = agregado.getIdentificador().orElseThrow();
		var atual = repositorio.buscarPorIdentificador(identificador);

		var mesmaSituacao = agregado.getAlunos().equals(atual.getAlunos())
				&& agregado.getMonitores().equals(atual.getMonitores())
				&& agregado.getConvites().equals(atual.getConvites())
				&& agregado.getCodigoConvite().equals(atual.getCodigoConvite())
				&& agregado.getCodigosAnteriores().equals(atual.getCodigosAnteriores())
				&& agregado.getCriadaPor().equals(atual.getCriadaPor())
				&& agregado.getSituacao() == atual.getSituacao()
				&& agregado.getExcluidaEm().equals(atual.getExcluidaEm());
		Validate.isTrue(mesmaSituacao, ALTERACAO_INDEVIDA);
		// RN011: arquivada é somente para leitura.
		Validate.validState(atual.getSituacao() == SituacaoSala.ATIVA, Sala.SOMENTE_LEITURA);

		if (agregado.getMateria().equals(atual.getMateria())) {
			// Professores que já estavam na sala continuam, mesmo que a matéria tenha mudado de professores.
			var materia = materiaRepositorio.buscarPorIdentificador(agregado.getMateria());
			validarProfessores(agregado, materia, atual.getProfessores());
		} else {
			// RN003: a matéria só muda antes de monitores e de processo seletivo.
			Validate.validState(atual.getMonitores().isEmpty() && !repositorio.vinculadaAProcessoSeletivo(identificador),
					MATERIA_BLOQUEADA);
			validarProfessores(agregado, validarMateria(agregado.getMateria()), Set.of());
		}
	}

	/** RN013. */
	private void validarForaDeProcessoSeletivo(SalaIdentificador identificador) {
		Validate.validState(!repositorio.vinculadaAProcessoSeletivoEmAndamento(identificador), EM_PROCESSO_SELETIVO);
	}

	/** RN003: se a matéria não pode mais ser alterada (tem monitores alocados ou processo seletivo vinculado). */
	public boolean materiaBloqueada(SalaIdentificador identificador) {
		Objects.requireNonNull(identificador);
		validarExistencia(identificador);
		var sala = repositorio.buscarPorIdentificador(identificador);
		return !sala.getMonitores().isEmpty() || repositorio.vinculadaAProcessoSeletivo(identificador);
	}

	@Override
	protected void validarExclusao(SalaIdentificador identificador) {
		Objects.requireNonNull(identificador);
		validarForaDeProcessoSeletivo(identificador);
	}

	/**
	 * RN012: excluir manda a sala para as excluídas recentemente, de onde o coordenador pode
	 * restaurá-la por {@value Sala#DIAS_RESTAURACAO} dias. A sala só é apagada de vez depois do prazo
	 * ({@link #apagarExcluidasVencidas()}).
	 */
	@Override
	public void excluir(SalaIdentificador identificador) {
		Objects.requireNonNull(identificador);
		validarAutorizacao(Optional.of(identificador), SalaAutorizacoes::getExcluir);
		validarExistencia(identificador);
		validarExclusao(identificador);
		repositorio.alterar(repositorio.buscarPorIdentificador(identificador).excluir(hoje()));
	}

	private CodigoConvite gerarCodigoUnico() {
		for (var tentativa = 0; tentativa < TENTATIVAS_CODIGO; tentativa++) {
			var codigo = CodigoConvite.gerar();
			if (!repositorio.existeCodigo(codigo)) {
				return codigo;
			}
		}
		throw new IllegalStateException("Não foi possível gerar um código de convite novo. Tente novamente.");
	}

	/** Cria a sala com quem está logado como professor e o código gerado pelo sistema (RN004, RN006). */
	public Sala criar(String nome, MateriaIdentificador materia, Optional<String> descricao, Set<Email> professores,
			int maximoMonitores) {
		return incluir(Sala.nova(nome, materia, descricao, professores, maximoMonitores, gerarCodigoUnico(),
				usuario()));
	}

	/** Edita nome, matéria, descrição, professores e máximo de monitores (RN002 a RN005). */
	public void editar(SalaIdentificador identificador, String nome, MateriaIdentificador materia,
			Optional<String> descricao, Set<Email> professores, int maximoMonitores) {
		Objects.requireNonNull(identificador);
		validarAutorizacao(Optional.of(identificador), SalaAutorizacoes::getAlterar);
		validarExistencia(identificador);
		alterar(repositorio.buscarPorIdentificador(identificador).comDados(nome, materia, descricao, professores,
				maximoMonitores));
	}

	/** RN011 e RN013. */
	public void arquivar(SalaIdentificador identificador) {
		Objects.requireNonNull(identificador);
		validarAutorizacao(Optional.of(identificador), SalaAutorizacoes::getArquivar);
		validarExistencia(identificador);
		validarForaDeProcessoSeletivo(identificador);
		repositorio.alterar(repositorio.buscarPorIdentificador(identificador).arquivar());
		publicador.publicar(new SalaArquivada(identificador, LocalDateTime.now()));
	}

	/** RN011. */
	public void desarquivar(SalaIdentificador identificador) {
		Objects.requireNonNull(identificador);
		validarAutorizacao(Optional.of(identificador), SalaAutorizacoes::getDesarquivar);
		validarExistencia(identificador);
		repositorio.alterar(repositorio.buscarPorIdentificador(identificador).desarquivar());
	}

	/** RN012. */
	public void restaurar(SalaIdentificador identificador) {
		Objects.requireNonNull(identificador);
		validarAutorizacao(Optional.of(identificador), SalaAutorizacoes::getRestaurar);
		validarExistencia(identificador);
		repositorio.alterar(repositorio.buscarPorIdentificador(identificador).restaurar(hoje()));
	}

	/** RN012: apaga de vez as salas excluídas há mais de {@value Sala#DIAS_RESTAURACAO} dias. */
	public void apagarExcluidasVencidas() {
		for (var identificador : repositorio.excluidasAntesDe(hoje().minusDays(Sala.DIAS_RESTAURACAO))) {
			repositorio.excluir(identificador);
		}
	}

	/** RN006: gera um código novo e invalida o anterior. */
	public CodigoConvite gerarCodigo(SalaIdentificador identificador) {
		Objects.requireNonNull(identificador);
		validarAutorizacao(Optional.of(identificador), SalaAutorizacoes::getGerarCodigo);
		validarExistencia(identificador);
		var sala = repositorio.buscarPorIdentificador(identificador).comNovoCodigo(gerarCodigoUnico());
		repositorio.alterar(sala);
		return sala.getCodigoConvite();
	}

	/**
	 * RN008: convida vários alunos de uma vez, pelos e-mails separados por vírgula, espaço ou linha.
	 * Quem não pode ser convidado volta com o motivo; os outros são convidados e recebem o convite
	 * por e-mail.
	 */
	public ResultadoConvite convidar(SalaIdentificador identificador, String emails) {
		Objects.requireNonNull(identificador);
		Objects.requireNonNull(emails);
		validarAutorizacao(Optional.of(identificador), SalaAutorizacoes::getConvidar);
		validarExistencia(identificador);

		var textos = new LinkedHashSet<String>();
		for (var texto : emails.split("[,;\\s]+")) {
			if (!texto.isBlank()) {
				textos.add(texto.strip());
			}
		}
		Validate.isTrue(!textos.isEmpty(), NENHUM_EMAIL);

		var hoje = hoje();
		var sala = repositorio.buscarPorIdentificador(identificador);
		var convidados = new ArrayList<Email>();
		var recusados = new ArrayList<ConviteRecusado>();
		for (var texto : textos) {
			Email email;
			try {
				email = new Email(texto);
			} catch (IllegalArgumentException excecao) {
				recusados.add(new ConviteRecusado(texto, EMAIL_INVALIDO));
				continue;
			}
			if (convidados.contains(email)) {
				continue;
			}
			if (!repositorio.existeAlunoAtivo(email)) {
				recusados.add(new ConviteRecusado(email.toString(), NAO_E_ALUNO));
			} else if (sala.participa(email)) {
				recusados.add(new ConviteRecusado(email.toString(), JA_PARTICIPA));
			} else if (sala.temConvitePendente(email)) {
				recusados.add(new ConviteRecusado(email.toString(), JA_CONVIDADO));
			} else {
				sala = sala.convidar(email, hoje);
				convidados.add(email);
			}
		}
		if (!convidados.isEmpty()) {
			repositorio.alterar(sala);
			publicador.publicar(new ConviteSalaEnviado(sala.getNome(), convidados));
		}
		return new ResultadoConvite(convidados, recusados);
	}

	/** RN007 e RN009: o aluno entra pelo código; o código errado é recusado com o motivo. */
	public SalaIdentificador entrar(String codigo) {
		Objects.requireNonNull(codigo);
		Validate.validState(possui(Autorizacao.ALUNO), SOMENTE_ALUNOS);

		CodigoConvite codigoConvite;
		try {
			codigoConvite = new CodigoConvite(codigo);
		} catch (IllegalArgumentException excecao) {
			throw new IllegalArgumentException(CODIGO_INVALIDO, excecao);
		}

		var encontrada = repositorio.buscarPorCodigo(codigoConvite);
		if (encontrada.isEmpty()) {
			Validate.validState(!repositorio.existeCodigoAnterior(codigoConvite), CODIGO_ANTIGO);
			throw new IllegalArgumentException(CODIGO_INVALIDO);
		}
		var sala = encontrada.get();
		Validate.validState(sala.getSituacao() != SituacaoSala.EXCLUIDA, CODIGO_SALA_EXCLUIDA);
		Validate.validState(sala.getSituacao() != SituacaoSala.ARQUIVADA, CODIGO_SALA_ARQUIVADA_MODELO,
				sala.getNome());
		repositorio.alterar(sala.entrar(usuario(), hoje()));
		return sala.getIdentificador().orElseThrow();
	}

	/** RN008: o aluno convidado aceita e entra na sala. */
	public void aceitarConvite(SalaIdentificador identificador) {
		Objects.requireNonNull(identificador);
		validarExistencia(identificador);
		var sala = repositorio.buscarPorIdentificador(identificador);
		Validate.validState(sala.getSituacao() == SituacaoSala.ATIVA, CODIGO_SALA_ARQUIVADA_MODELO, sala.getNome());
		repositorio.alterar(sala.aceitarConvite(usuario(), hoje()));
	}

	/** RN008. */
	public void recusarConvite(SalaIdentificador identificador) {
		Objects.requireNonNull(identificador);
		validarExistencia(identificador);
		repositorio.alterar(repositorio.buscarPorIdentificador(identificador).recusarConvite(usuario(), hoje()));
	}

	/** RN010: o aluno sai da sala. */
	public void sair(SalaIdentificador identificador) {
		Objects.requireNonNull(identificador);
		validarAutorizacao(Optional.of(identificador), SalaAutorizacoes::getSair);
		validarExistencia(identificador);
		repositorio.alterar(repositorio.buscarPorIdentificador(identificador).retirarAluno(usuario()));
	}

	/** RN010: o professor remove o aluno. */
	public void removerAluno(SalaIdentificador identificador, Email aluno) {
		Objects.requireNonNull(identificador);
		Objects.requireNonNull(aluno);
		validarAutorizacao(Optional.of(identificador), SalaAutorizacoes::getRemoverAluno);
		validarExistencia(identificador);
		repositorio.alterar(repositorio.buscarPorIdentificador(identificador).retirarAluno(aluno));
	}

	/**
	 * Alocação de monitor feita pelo processo seletivo (F02, RN012 de lá), que já confere quem pode
	 * alocar. Aqui valem o máximo de monitores (RN005) e a sala ativa (RN011).
	 */
	public void alocarMonitor(SalaIdentificador identificador, Email monitor) {
		Objects.requireNonNull(identificador);
		Objects.requireNonNull(monitor);
		validarExistencia(identificador);
		repositorio.alterar(repositorio.buscarPorIdentificador(identificador).alocarMonitor(monitor));
	}
}
