package br.com.ajudanois.ajudanois.dominio.administrativo.usuario;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.regex.Pattern;

import org.apache.commons.lang3.Validate;

import br.com.ajudanois.ajudanois.dominio.Autorizacao;
import br.com.ajudanois.ajudanois.dominio.Email;
import br.com.ajudanois.ajudanois.dominio.administrativo.usuario.spi.ICodificadorSenha;
import br.com.ajudanois.ajudanois.dominio.administrativo.usuario.spi.IUsuarioRepositorio;

import dev.sauloaraujo.d5.framework.dominio.impl.AgregadoServicoAbstrato;
import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;

/** Regras da F09 - Gerenciamento de usuários. */
public final class UsuarioServico extends AgregadoServicoAbstrato<Email, Usuario, UsuarioAutorizacoes> {
	public static final String IDENTIFICADOR_INEXISTENTE_MODELO = "Não existe usuário com o e-mail %s";
	public static final String IDENTIFICADOR_EXISTENTE_MODELO = "Já existe um usuário com o e-mail %s";
	public static final String SEM_ACESSO = "Seu e-mail não tem acesso. Fale com a coordenação.";
	public static final String NENHUM_EMAIL = "Informe pelo menos um e-mail";
	public static final String EMAIL_INVALIDO = "E-mail inválido";
	public static final String EMAIL_JA_AUTORIZADO = "E-mail já autorizado";
	public static final String EMAIL_REPETIDO = "E-mail repetido na lista";
	public static final String PAPEL_DIFERENTE = "E-mail removido com outro papel; o papel não pode ser alterado";
	public static final String SENHA_CURTA = "A senha tem no mínimo " + UsuarioServico.TAMANHO_MINIMO_SENHA
			+ " caracteres";
	public static final int TAMANHO_MINIMO_SENHA = 8;
	public static final String MATRICULA_EXISTENTE = "Já existe um usuário com essa matrícula";
	public static final String REMOVER_A_SI_MESMO = "Nenhum coordenador remove a si mesmo";
	public static final String ULTIMO_COORDENADOR = "O último coordenador ativo não pode ser removido";
	public static final String UNICO_PROFESSOR_MODELO = "O professor é o único da matéria %s e não pode sair dela até outro professor ser alocado";

	private static final Pattern SEPARADOR_EMAILS = Pattern.compile("[,;\\s]+");

	private final IUsuarioRepositorio repositorio;
	private final ICodificadorSenha codificadorSenha;

	public UsuarioServico(ISegurancaServico segurancaServico, IUsuarioRepositorio repositorio,
			ICodificadorSenha codificadorSenha) {
		super(segurancaServico, repositorio, IDENTIFICADOR_EXISTENTE_MODELO, IDENTIFICADOR_INEXISTENTE_MODELO);

		this.repositorio = Objects.requireNonNull(repositorio);
		this.codificadorSenha = Objects.requireNonNull(codificadorSenha);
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
	 * Autoriza vários e-mails de uma vez, separados por vírgula ou um por linha, todos com o mesmo
	 * papel (RN002). Cada e-mail aceito recebe um convite (RN003); um e-mail removido é autorizado de
	 * novo e recupera o histórico (RN006).
	 */
	public ResultadoAutorizacao autorizar(String emails, Autorizacao papel, List<String> materias) {
		Objects.requireNonNull(emails);
		Objects.requireNonNull(papel);
		Objects.requireNonNull(materias);

		validarAutorizacao(Optional.empty(), UsuarioAutorizacoes::getAutorizar);
		Validate.isTrue(papel == Autorizacao.PROFESSOR || materias.isEmpty(), Usuario.MATERIAS_SO_PROFESSOR);

		var textos = SEPARADOR_EMAILS.splitAsStream(emails.strip()).filter(texto -> !texto.isBlank()).toList();
		Validate.isTrue(!textos.isEmpty(), NENHUM_EMAIL);

		var aceitos = new ArrayList<String>();
		var recusados = new ArrayList<EmailRecusado>();
		var vistos = new HashSet<Email>();
		for (var texto : textos) {
			Email email;
			try {
				email = new Email(texto);
			} catch (IllegalArgumentException excecao) {
				recusados.add(new EmailRecusado(texto, EMAIL_INVALIDO));
				continue;
			}
			if (!vistos.add(email)) {
				recusados.add(new EmailRecusado(email.toString(), EMAIL_REPETIDO));
				continue;
			}
			var motivo = autorizar(email, papel, materias);
			if (motivo.isPresent()) {
				recusados.add(new EmailRecusado(email.toString(), motivo.get()));
			} else {
				aceitos.add(email.toString());
			}
		}
		return new ResultadoAutorizacao(aceitos, recusados);
	}

	private Optional<String> autorizar(Email email, Autorizacao papel, List<String> materias) {
		var alteracao = alteracao("E-mail autorizado como " + papel.name().toLowerCase());
		if (!repositorio.existePorIdentificador(email)) {
			repositorio.incluir(Usuario.autorizar(email, papel, materias, novoConvite(), alteracao));
			return Optional.empty();
		}
		var usuario = repositorio.buscarPorIdentificador(email);
		if (usuario.getSituacao() != SituacaoUsuario.REMOVIDO) {
			return Optional.of(EMAIL_JA_AUTORIZADO);
		}
		if (usuario.getPapel() != papel) {
			return Optional.of(PAPEL_DIFERENTE);
		}
		repositorio.alterar(usuario.reautorizar(papel, materias, novoConvite(),
				alteracao("E-mail autorizado de novo como " + papel.name().toLowerCase())));
		return Optional.empty();
	}

	/** Reenvia o convite pendente, com um novo prazo de 7 dias (RN003). O envio é simulado. */
	public void reenviarConvite(Email email) {
		Objects.requireNonNull(email);

		validarAutorizacao(Optional.of(email), UsuarioAutorizacoes::getGerenciarConvite);
		validarExistencia(email);

		var usuario = repositorio.buscarPorIdentificador(email);
		repositorio.alterar(usuario.reenviarConvite(novoConvite(), alteracao("Convite reenviado")));
	}

	/** Cancela o convite pendente, o que retira o e-mail da lista de autorizados (RN003). */
	public void cancelarConvite(Email email) {
		Objects.requireNonNull(email);

		validarAutorizacao(Optional.of(email), UsuarioAutorizacoes::getGerenciarConvite);
		validarExistencia(email);

		var usuario = repositorio.buscarPorIdentificador(email);
		var cancelado = usuario.cancelarConvite(alteracao("Convite cancelado"));
		if (usuario.getHistorico().size() == 1) {
			// Só tinha a autorização: o e-mail sai da lista sem deixar rastro.
			repositorio.excluir(email);
		} else {
			// Já tinha histórico (foi removido antes): o histórico é mantido (RN006).
			repositorio.alterar(cancelado);
		}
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
		usuario.getMaterias().forEach(materia -> validarOutroProfessor(materia, email));

		repositorio.alterar(usuario.remover(alteracao("Acesso removido")));
	}

	/** Define as matérias que o professor leciona (RN011). */
	public void alterarMaterias(Email email, List<String> materias) {
		Objects.requireNonNull(email);
		Objects.requireNonNull(materias);

		validarAutorizacao(Optional.of(email), UsuarioAutorizacoes::getAlterarMaterias);
		validarExistencia(email);

		var usuario = repositorio.buscarPorIdentificador(email);
		var novas = materias.stream().map(String::strip).filter(materia -> !materia.isEmpty()).distinct().toList();
		usuario.getMaterias().stream().filter(materia -> !novas.contains(materia))
				.forEach(materia -> validarOutroProfessor(materia, email));

		var descricao = novas.isEmpty() ? "Matérias alteradas: nenhuma"
				: "Matérias alteradas: " + String.join(", ", novas);
		repositorio.alterar(usuario.alterarMaterias(novas, alteracao(descricao)));
	}

	/**
	 * Primeiro acesso pelo link do convite (RN004 e RN005): a pessoa informa o nome, a matrícula
	 * (aluno), cria a senha e aceita receber notificações. Não exige login.
	 */
	public void concluirPrimeiroAcesso(Email email, String codigo, String nome, Optional<String> matricula,
			String senha, boolean aceitaNotificacoes) {
		Objects.requireNonNull(email);
		Objects.requireNonNull(codigo);
		Objects.requireNonNull(nome);
		Objects.requireNonNull(matricula);
		Objects.requireNonNull(senha);

		Validate.validState(repositorio.existePorIdentificador(email), SEM_ACESSO);
		var usuario = repositorio.buscarPorIdentificador(email);
		Validate.validState(usuario.getSituacao() != SituacaoUsuario.REMOVIDO, SEM_ACESSO);
		Validate.isTrue(senha.length() >= TAMANHO_MINIMO_SENHA, SENHA_CURTA);

		var ativo = usuario.concluirPrimeiroAcesso(codigo, nome, matricula, aceitaNotificacoes, LocalDate.now(),
				new AlteracaoUsuario(LocalDateTime.now(), "Primeiro acesso", email.toString()));
		ativo.getMatricula().ifPresent(valor -> Validate.validState(!repositorio.existePorMatricula(valor, email),
				MATRICULA_EXISTENTE));

		repositorio.alterar(ativo);
		repositorio.definirSenha(email, codificadorSenha.codificar(senha));
	}

	private void validarOutroProfessor(String materia, Email email) {
		Validate.validState(repositorio.existeOutroProfessor(materia, email), UNICO_PROFESSOR_MODELO, materia);
	}

	private Convite novoConvite() {
		return Convite.novo(UUID.randomUUID().toString(), LocalDate.now());
	}

	private AlteracaoUsuario alteracao(String descricao) {
		return new AlteracaoUsuario(LocalDateTime.now(), descricao, getSegurancaServico().getUsuario());
	}
}
