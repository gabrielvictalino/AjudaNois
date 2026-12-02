package br.com.ajudanois.ajudanois.dominio.administrativo.usuario;

import java.time.LocalDate;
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
 * definido na autorização é permanente. Nome, matrícula e senha são informados pela própria pessoa
 * no primeiro acesso. A senha não faz parte do agregado: fica só no repositório, já codificada.
 */
public final class Usuario implements IAgregado<Email> {
	public static final String PAPEL_PERMANENTE = "O papel do usuário não pode ser alterado";
	public static final String MATERIAS_SO_PROFESSOR = "Só professor tem matérias que leciona";
	public static final String MATRICULA_INVALIDA = "A matrícula só tem números";
	public static final String MATRICULA_OBRIGATORIA = "O aluno informa a matrícula no primeiro acesso";
	public static final String NOME_OBRIGATORIO = "Informe o nome";
	public static final String ACEITE_OBRIGATORIO = "É preciso aceitar receber notificações por e-mail para criar a conta";
	public static final String CONVITE_INVALIDO = "O link de primeiro acesso é inválido";
	public static final String CONVITE_VENCIDO = "O link de primeiro acesso venceu. Peça à coordenação para reenviar o convite";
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

	/** Autorização de um e-mail novo (RN002): o convite fica pendente até o primeiro acesso. */
	public static Usuario autorizar(Email email, Autorizacao papel, List<String> materias, Convite convite,
			AlteracaoUsuario alteracao) {
		return new Usuario(email, papel, SituacaoUsuario.CONVITE_PENDENTE, Optional.empty(), Optional.empty(),
				materias, Optional.of(convite), List.of(alteracao));
	}

	/**
	 * Nova autorização de um e-mail removido (RN006): a pessoa recupera o histórico. Quem já tinha
	 * entrado volta ativo; quem nunca entrou recebe um convite novo.
	 */
	public Usuario reautorizar(Autorizacao novoPapel, List<String> novasMaterias, Convite novoConvite,
			AlteracaoUsuario alteracao) {
		Validate.validState(situacao == SituacaoUsuario.REMOVIDO, NAO_REMOVIDO_MODELO, email);
		Validate.isTrue(novoPapel == papel, PAPEL_PERMANENTE);

		var jaEntrou = nome.isPresent();
		return new Usuario(email, papel, jaEntrou ? SituacaoUsuario.ATIVO : SituacaoUsuario.CONVITE_PENDENTE, nome,
				matricula, novasMaterias, jaEntrou ? Optional.empty() : Optional.of(novoConvite),
				comAlteracao(alteracao));
	}

	/** Reenvio do convite (RN003): gera um novo prazo de 7 dias. */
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

	/** Primeiro acesso pelo link do convite (RN004 e RN005). A senha é guardada pelo serviço. */
	public Usuario concluirPrimeiroAcesso(String codigo, String novoNome, Optional<String> novaMatricula,
			boolean aceitaNotificacoes, LocalDate hoje, AlteracaoUsuario alteracao) {
		Objects.requireNonNull(codigo);
		Objects.requireNonNull(novoNome);
		Objects.requireNonNull(novaMatricula);
		Objects.requireNonNull(hoje);

		validarPendente();
		var conviteAtual = convite.orElseThrow(() -> new IllegalStateException(CONVITE_INVALIDO));
		Validate.isTrue(conviteAtual.codigo().equals(codigo), CONVITE_INVALIDO);
		Validate.validState(!conviteAtual.vencido(hoje), CONVITE_VENCIDO);
		Validate.notBlank(novoNome, NOME_OBRIGATORIO);
		Validate.isTrue(aceitaNotificacoes, ACEITE_OBRIGATORIO);

		var matriculaFinal = papel == Autorizacao.ALUNO ? novaMatricula : Optional.<String>empty();
		if (papel == Autorizacao.ALUNO) {
			Validate.isTrue(novaMatricula.filter(valor -> !valor.isBlank()).isPresent(), MATRICULA_OBRIGATORIA);
		}

		return new Usuario(email, papel, SituacaoUsuario.ATIVO, Optional.of(novoNome), matriculaFinal, materias,
				Optional.empty(), comAlteracao(alteracao));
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
