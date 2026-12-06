package br.com.ajudanois.ajudanois.dominio.administrativo.usuario;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import org.apache.commons.lang3.Validate;

import br.com.ajudanois.ajudanois.dominio.Autorizacao;
import br.com.ajudanois.ajudanois.dominio.Email;

import dev.sauloaraujo.d5.framework.dominio.IAgregado;

/**
 * Usuário da plataforma (F09). É identificado pelo e-mail autorizado pela coordenação; o papel
 * definido na autorização é permanente. Nome e matrícula (aluno) são informados pela coordenação ao
 * adicionar o usuário; a senha, pela própria pessoa no primeiro acesso. A senha não faz parte do agregado: fica só no repositório, já codificada.
 */
public final class Usuario implements IAgregado<Email> {
	public static final String PAPEL_PERMANENTE = "O papel do usuário não pode ser alterado";
	public static final String MATERIAS_SO_PROFESSOR = "Só professor tem matérias que leciona";
	public static final String MATRICULA_INVALIDA = "A matrícula só tem números";
	public static final String MATRICULA_OBRIGATORIA = "Informe a matrícula do aluno";
	public static final String NOME_OBRIGATORIO = "Informe o nome";
	public static final String CONVITE_INVALIDO = "O link de primeiro acesso é inválido";
	public static final String PRIMEIRO_ACESSO = "Primeiro acesso";
	public static final String NAO_PENDENTE_MODELO = "O usuário %s não tem convite pendente";
	public static final String REMOVIDO_MODELO = "O usuário %s foi removido";
	public static final String NAO_REMOVIDO_MODELO = "O e-mail %s já está autorizado";

	private final Email email;
	private final Autorizacao papel;
	private final SituacaoUsuario situacao;
	private final Optional<String> nome;
	private final Optional<String> matricula;
	private final List<String> materias;
	private final Optional<Convite> convite;
	private final List<AlteracaoUsuario> historico;

	public Usuario(Email email, Autorizacao papel, SituacaoUsuario situacao, Optional<String> nome,
			Optional<String> matricula, List<String> materias, Optional<Convite> convite,
			List<AlteracaoUsuario> historico) {
		this.email = Objects.requireNonNull(email);
		this.papel = Objects.requireNonNull(papel);
		this.situacao = Objects.requireNonNull(situacao);
		this.nome = Objects.requireNonNull(nome).map(String::strip).filter(texto -> !texto.isEmpty());
		this.matricula = Objects.requireNonNull(matricula).map(String::strip).filter(texto -> !texto.isEmpty());
		this.materias = Objects.requireNonNull(materias).stream().map(String::strip).filter(texto -> !texto.isEmpty())
				.distinct().toList();
		this.convite = Objects.requireNonNull(convite);
		this.historico = List.copyOf(historico);

		Validate.isTrue(papel == Autorizacao.PROFESSOR || this.materias.isEmpty(), MATERIAS_SO_PROFESSOR);
		this.matricula.ifPresent(valor -> Validate.isTrue(valor.matches("\\d+"), MATRICULA_INVALIDA));
	}

	/**
	 * Usuário novo, adicionado pela coordenação com o nome e, se for aluno, a matrícula (RN002). O
	 * convite fica pendente até o primeiro acesso.
	 */
	public static Usuario autorizar(Email email, Autorizacao papel, String nome, Optional<String> matricula,
			List<String> materias, Convite convite, AlteracaoUsuario alteracao) {
		return new Usuario(email, papel, SituacaoUsuario.CONVITE_PENDENTE, Optional.of(validarNome(nome)),
				validarMatricula(papel, matricula), materias, Optional.of(convite), List.of(alteracao));
	}

	/**
	 * Nova autorização de um e-mail removido (RN006): a pessoa recupera o histórico e recebe um novo
	 * convite de primeiro acesso.
	 */
	public Usuario reautorizar(Autorizacao novoPapel, String novoNome, Optional<String> novaMatricula,
			List<String> novasMaterias, Convite novoConvite, AlteracaoUsuario alteracao) {
		Validate.validState(situacao == SituacaoUsuario.REMOVIDO, NAO_REMOVIDO_MODELO, email);
		Validate.isTrue(novoPapel == papel, PAPEL_PERMANENTE);

		return new Usuario(email, papel, SituacaoUsuario.CONVITE_PENDENTE, Optional.of(validarNome(novoNome)),
				validarMatricula(papel, novaMatricula), novasMaterias, Optional.of(Objects.requireNonNull(novoConvite)),
				comAlteracao(alteracao));
	}

	/** Reenvio do convite (RN003): gera um código novo. */
	public Usuario reenviarConvite(Convite novoConvite, AlteracaoUsuario alteracao) {
		validarPendente();

		return new Usuario(email, papel, situacao, nome, matricula, materias, Optional.of(novoConvite),
				comAlteracao(alteracao));
	}

	/** Cancelamento do convite de quem já tinha histórico: volta a ficar removido (RN003). */
	public Usuario cancelarConvite(AlteracaoUsuario alteracao) {
		validarPendente();

		return new Usuario(email, papel, SituacaoUsuario.REMOVIDO, nome, matricula, List.of(), Optional.empty(),
				comAlteracao(alteracao));
	}

	/** Primeiro acesso pelo link do convite (RN004): a pessoa só cria a senha, guardada pelo serviço. */
	public Usuario concluirPrimeiroAcesso(String codigo, AlteracaoUsuario alteracao) {
		Objects.requireNonNull(codigo);

		validarPendente();
		var conviteAtual = convite.orElseThrow(() -> new IllegalStateException(CONVITE_INVALIDO));
		Validate.isTrue(conviteAtual.codigo().equals(codigo), CONVITE_INVALIDO);

		return new Usuario(email, papel, SituacaoUsuario.ATIVO, nome, matricula, materias, Optional.empty(),
				comAlteracao(alteracao));
	}

	private static String validarNome(String nome) {
		Validate.notBlank(nome, NOME_OBRIGATORIO);
		return nome;
	}

	/** Só aluno tem matrícula, e ela é obrigatória para ele (RN002). */
	private static Optional<String> validarMatricula(Autorizacao papel, Optional<String> matricula) {
		if (papel != Autorizacao.ALUNO) {
			return Optional.empty();
		}
		var valor = matricula.map(String::strip).filter(texto -> !texto.isEmpty());
		Validate.isTrue(valor.isPresent(), MATRICULA_OBRIGATORIA);
		return valor;
	}

	/** Remoção do acesso (RN006): o histórico fica, as matérias que lecionava saem. */
	public Usuario remover(AlteracaoUsuario alteracao) {
		validarNaoRemovido();

		return new Usuario(email, papel, SituacaoUsuario.REMOVIDO, nome, matricula, List.of(), Optional.empty(),
				comAlteracao(alteracao));
	}

	/** Matérias que o professor leciona (RN011). */
	public Usuario alterarMaterias(List<String> novasMaterias, AlteracaoUsuario alteracao) {
		validarNaoRemovido();
		Validate.isTrue(papel == Autorizacao.PROFESSOR, MATERIAS_SO_PROFESSOR);

		return new Usuario(email, papel, situacao, nome, matricula, novasMaterias, convite, comAlteracao(alteracao));
	}

	/** Registra uma entrada no histórico de alterações sem mudar os demais dados (RN010). */
	public Usuario registrarAlteracao(AlteracaoUsuario alteracao) {
		return new Usuario(email, papel, situacao, nome, matricula, materias, convite, comAlteracao(alteracao));
	}

	private void validarPendente() {
		Validate.validState(situacao == SituacaoUsuario.CONVITE_PENDENTE, NAO_PENDENTE_MODELO, email);
	}

	private void validarNaoRemovido() {
		Validate.validState(situacao != SituacaoUsuario.REMOVIDO, REMOVIDO_MODELO, email);
	}

	private List<AlteracaoUsuario> comAlteracao(AlteracaoUsuario alteracao) {
		var novo = new ArrayList<>(historico);
		novo.add(Objects.requireNonNull(alteracao));
		return novo;
	}

	@Override
	public Optional<Email> getIdentificador() {
		return Optional.of(email);
	}

	public Email getEmail() {
		return email;
	}

	public Autorizacao getPapel() {
		return papel;
	}

	public SituacaoUsuario getSituacao() {
		return situacao;
	}

	public Optional<String> getNome() {
		return nome;
	}

	public Optional<String> getMatricula() {
		return matricula;
	}

	public List<String> getMaterias() {
		return materias;
	}

	public Optional<Convite> getConvite() {
		return convite;
	}

	public List<AlteracaoUsuario> getHistorico() {
		return historico;
	}
}
