package br.com.ajudanois.ajudanois.dominio.administrativo.sala;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

import org.apache.commons.lang3.Validate;

import br.com.ajudanois.ajudanois.dominio.Email;
import br.com.ajudanois.ajudanois.dominio.administrativo.materia.MateriaIdentificador;
import dev.sauloaraujo.d5.framework.dominio.IAgregado;

/**
 * Sala do Classroom onde a monitoria acontece (F04). Pertence a uma matéria (F10) e reúne
 * professores, monitores (alocados pelo processo seletivo da F02) e alunos, todos pelo e-mail
 * (F09). A sala excluída guarda a data da exclusão e a situação anterior (ativa ou arquivada), para
 * poder ser restaurada em até {@value #DIAS_RESTAURACAO} dias (RN012).
 */
public final class Sala implements IAgregado<SalaIdentificador> {
	public static final int NOME_TAMANHO = 60;
	public static final int DESCRICAO_TAMANHO = 500;
	public static final int DIAS_RESTAURACAO = 30;

	public static final String NOME_EM_BRANCO = "Informe o nome da sala";
	public static final String NOME_LONGO = "O nome da sala tem no máximo " + NOME_TAMANHO + " caracteres";
	public static final String DESCRICAO_LONGA = "A descrição da sala tem no máximo " + DESCRICAO_TAMANHO
			+ " caracteres";
	public static final String SEM_PROFESSOR = "A sala precisa ter pelo menos um professor";
	public static final String MAXIMO_NEGATIVO = "O máximo de monitores é um número igual ou maior que zero";
	public static final String SOMENTE_LEITURA = "A sala está arquivada e é somente para leitura";
	public static final String SALA_EXCLUIDA = "A sala foi excluída";
	public static final String JA_ARQUIVADA = "A sala já está arquivada";
	public static final String NAO_ARQUIVADA = "A sala não está arquivada";
	public static final String NAO_EXCLUIDA = "A sala não está excluída";
	public static final String PRAZO_RESTAURACAO = "O prazo de " + DIAS_RESTAURACAO
			+ " dias para restaurar a sala já terminou";
	public static final String JA_PARTICIPA_MODELO = "Você já participa da sala %s";
	public static final String ALUNO_JA_PARTICIPA_MODELO = "%s já participa da sala";
	public static final String CONVITE_PENDENTE_MODELO = "%s já tem um convite pendente para a sala";
	public static final String NAO_E_ALUNO_MODELO = "%s não é aluno da sala";
	public static final String SEM_CONVITE = "Você não tem convite pendente para esta sala";
	public static final String SEM_VAGA_MONITOR = "A sala já tem o máximo de monitores";
	public static final String JA_MONITOR_MODELO = "%s já é monitor da sala";

	private final Optional<SalaIdentificador> identificador;
	private final String nome;
	private final MateriaIdentificador materia;
	private final Optional<String> descricao;
	private final Set<Email> professores;
	private final Set<Email> monitores;
	private final Set<Email> alunos;
	private final int maximoMonitores;
	private final CodigoConvite codigoConvite;
	private final Set<CodigoConvite> codigosAnteriores;
	private final Email criadaPor;
	private final boolean arquivada;
	private final Optional<LocalDate> excluidaEm;
	private final List<ConviteSala> convites;

	public Sala(Optional<SalaIdentificador> identificador, String nome, MateriaIdentificador materia,
			Optional<String> descricao, Set<Email> professores, Set<Email> monitores, Set<Email> alunos,
			int maximoMonitores, CodigoConvite codigoConvite, Set<CodigoConvite> codigosAnteriores, Email criadaPor,
			boolean arquivada, Optional<LocalDate> excluidaEm, List<ConviteSala> convites) {
		this.identificador = Objects.requireNonNull(identificador);
		// RN002: obrigatório, até 60 caracteres e pode repetir.
		this.nome = Validate.notBlank(nome, NOME_EM_BRANCO).strip();
		Validate.isTrue(this.nome.length() <= NOME_TAMANHO, NOME_LONGO);
		this.materia = Objects.requireNonNull(materia);
		this.descricao = Objects.requireNonNull(descricao).map(String::strip).filter(texto -> !texto.isEmpty());
		this.descricao.ifPresent(texto -> Validate.isTrue(texto.length() <= DESCRICAO_TAMANHO, DESCRICAO_LONGA));
		// RN004: sempre pelo menos um professor.
		Validate.isTrue(!Objects.requireNonNull(professores).isEmpty(), SEM_PROFESSOR);
		this.professores = Set.copyOf(professores);
		this.monitores = Set.copyOf(monitores);
		this.alunos = Set.copyOf(alunos);
		// RN005: inteiro igual ou maior que zero.
		Validate.isTrue(maximoMonitores >= 0, MAXIMO_NEGATIVO);
		this.maximoMonitores = maximoMonitores;
		this.codigoConvite = Objects.requireNonNull(codigoConvite);
		this.codigosAnteriores = Set.copyOf(codigosAnteriores);
		this.criadaPor = Objects.requireNonNull(criadaPor);
		this.arquivada = arquivada;
		this.excluidaEm = Objects.requireNonNull(excluidaEm);
		this.convites = List.copyOf(convites);
	}

	/**
	 * Sala nova (RN004 e RN005): quem cria entra como professor, sem monitores nem alunos, ativa e com
	 * o código de convite gerado pelo sistema (RN006).
	 */
	public static Sala nova(String nome, MateriaIdentificador materia, Optional<String> descricao,
			Set<Email> professores, int maximoMonitores, CodigoConvite codigo, Email criador) {
		var todos = new HashSet<>(professores);
		todos.add(criador);
		return new Sala(Optional.empty(), nome, materia, descricao, todos, Set.of(), Set.of(), maximoMonitores,
				codigo, Set.of(), criador, false, Optional.empty(), List.of());
	}

	private Sala copiar(String novoNome, MateriaIdentificador novaMateria, Optional<String> novaDescricao,
			Set<Email> novosProfessores, Set<Email> novosMonitores, Set<Email> novosAlunos, int novoMaximo,
			CodigoConvite novoCodigo, Set<CodigoConvite> novosAnteriores, boolean novaArquivada,
			Optional<LocalDate> novaExclusao, List<ConviteSala> novosConvites) {
		return new Sala(identificador, novoNome, novaMateria, novaDescricao, novosProfessores, novosMonitores,
				novosAlunos, novoMaximo, novoCodigo, novosAnteriores, criadaPor, novaArquivada, novaExclusao,
				novosConvites);
	}

	private Sala comParticipantes(Set<Email> novosMonitores, Set<Email> novosAlunos, List<ConviteSala> novosConvites) {
		return copiar(nome, materia, descricao, professores, novosMonitores, novosAlunos, maximoMonitores,
				codigoConvite, codigosAnteriores, arquivada, excluidaEm, novosConvites);
	}

	private void validarAtiva() {
		Validate.validState(excluidaEm.isEmpty(), SALA_EXCLUIDA);
		Validate.validState(!arquivada, SOMENTE_LEITURA);
	}

	/** Edição dos dados da sala. A matéria e os professores são conferidos pelo serviço (RN003, RN004). */
	public Sala comDados(String novoNome, MateriaIdentificador novaMateria, Optional<String> novaDescricao,
			Set<Email> novosProfessores, int novoMaximo) {
		validarAtiva();
		return copiar(novoNome, novaMateria, novaDescricao, novosProfessores, monitores, alunos, novoMaximo,
				codigoConvite, codigosAnteriores, arquivada, excluidaEm, convites);
	}

	/** RN006: o código novo invalida o anterior (e o QR Code, que leva ao mesmo código). */
	public Sala comNovoCodigo(CodigoConvite novoCodigo) {
		validarAtiva();
		var anteriores = new HashSet<>(codigosAnteriores);
		anteriores.add(codigoConvite);
		return copiar(nome, materia, descricao, professores, monitores, alunos, maximoMonitores, novoCodigo,
				anteriores, arquivada, excluidaEm, convites);
	}

	/** RN011. */
	public Sala arquivar() {
		Validate.validState(excluidaEm.isEmpty(), SALA_EXCLUIDA);
		Validate.validState(!arquivada, JA_ARQUIVADA);
		return copiar(nome, materia, descricao, professores, monitores, alunos, maximoMonitores, codigoConvite,
				codigosAnteriores, true, excluidaEm, convites);
	}

	/** RN011. */
	public Sala desarquivar() {
		Validate.validState(excluidaEm.isEmpty(), SALA_EXCLUIDA);
		Validate.validState(arquivada, NAO_ARQUIVADA);
		return copiar(nome, materia, descricao, professores, monitores, alunos, maximoMonitores, codigoConvite,
				codigosAnteriores, false, excluidaEm, convites);
	}

	/** RN012: a sala vai para as excluídas recentemente e guarda se estava arquivada. */
	public Sala excluir(LocalDate hoje) {
		Validate.validState(excluidaEm.isEmpty(), SALA_EXCLUIDA);
		return copiar(nome, materia, descricao, professores, monitores, alunos, maximoMonitores, codigoConvite,
				codigosAnteriores, arquivada, Optional.of(hoje), convites);
	}

	/** RN012: dentro do prazo, volta para a situação anterior (ativa ou arquivada). */
	public Sala restaurar(LocalDate hoje) {
		Validate.validState(excluidaEm.isPresent(), NAO_EXCLUIDA);
		Validate.validState(!hoje.isAfter(getPrazoRestauracao().orElseThrow()), PRAZO_RESTAURACAO);
		return copiar(nome, materia, descricao, professores, monitores, alunos, maximoMonitores, codigoConvite,
				codigosAnteriores, arquivada, Optional.empty(), convites);
	}

	/**
	 * RN007, RN008 e RN009: o aluno entra pelo código ou aceitando o convite; o convite pendente dele
	 * fica aceito.
	 */
	public Sala entrar(Email aluno, LocalDate hoje) {
		validarAtiva();
		Validate.validState(!participa(aluno), JA_PARTICIPA_MODELO, nome);
		var novosAlunos = new HashSet<>(alunos);
		novosAlunos.add(aluno);
		var novosConvites = convites.stream()
				.map(convite -> convite.aluno().equals(aluno) && convite.pendente()
						? convite.respondido(SituacaoConvite.ACEITO)
						: convite)
				.toList();
		return comParticipantes(monitores, novosAlunos, novosConvites);
	}

	/** RN010: o aluno sai ou é removido; o histórico dele nas outras funcionalidades fica guardado. */
	public Sala retirarAluno(Email aluno) {
		Validate.validState(excluidaEm.isEmpty(), SALA_EXCLUIDA);
		Validate.validState(alunos.contains(aluno), NAO_E_ALUNO_MODELO, aluno);
		var novosAlunos = new HashSet<>(alunos);
		novosAlunos.remove(aluno);
		return comParticipantes(monitores, novosAlunos, convites);
	}

	/**
	 * F09 (RN006): quando o usuário é removido da plataforma, ele sai de todas as salas em que
	 * participa (como aluno, monitor ou professor co-titular), preservando o histórico.
	 */
	public Sala retirarParticipante(Email pessoa) {
		Objects.requireNonNull(pessoa);
		var novosAlunos = new HashSet<>(alunos);
		var mudouAluno = novosAlunos.remove(pessoa);
		var novosMonitores = new HashSet<>(monitores);
		var mudouMonitor = novosMonitores.remove(pessoa);
		var novosProfessores = new HashSet<>(professores);
		var mudouProfessor = novosProfessores.size() > 1 && novosProfessores.remove(pessoa);
		if (!mudouAluno && !mudouMonitor && !mudouProfessor) {
			return this;
		}
		return copiar(nome, materia, descricao, novosProfessores, novosMonitores, novosAlunos, maximoMonitores,
				codigoConvite, codigosAnteriores, arquivada, excluidaEm, convites);
	}

	/** RN008: não convida quem já participa nem quem já tem convite pendente. */
	public Sala convidar(Email aluno, LocalDate hoje) {
		validarAtiva();
		Validate.validState(!participa(aluno), ALUNO_JA_PARTICIPA_MODELO, aluno);
		Validate.validState(!temConvitePendente(aluno), CONVITE_PENDENTE_MODELO, aluno);
		var novosConvites = new ArrayList<>(convites);
		novosConvites.add(new ConviteSala(aluno, hoje, SituacaoConvite.PENDENTE));
		return comParticipantes(monitores, alunos, novosConvites);
	}

	public Sala aceitarConvite(Email aluno, LocalDate hoje) {
		Validate.validState(temConvitePendente(aluno), SEM_CONVITE);
		return entrar(aluno, hoje);
	}

	public Sala recusarConvite(Email aluno, LocalDate hoje) {
		Validate.validState(temConvitePendente(aluno), SEM_CONVITE);
		var novosConvites = convites.stream()
				.map(convite -> convite.aluno().equals(aluno) && convite.pendente()
						? convite.respondido(SituacaoConvite.RECUSADO)
						: convite)
				.toList();
		return comParticipantes(monitores, alunos, novosConvites);
	}

	/**
	 * Alocação de um monitor pelo processo seletivo (F02, RN005 e RN011): só na sala ativa e enquanto
	 * houver vaga. Se o aluno já estava na sala como aluno, passa a ser monitor.
	 */
	public Sala alocarMonitor(Email monitor) {
		validarAtiva();
		Validate.validState(!monitores.contains(monitor), JA_MONITOR_MODELO, monitor);
		Validate.validState(monitores.size() < maximoMonitores, SEM_VAGA_MONITOR);
		var novosMonitores = new HashSet<>(monitores);
		novosMonitores.add(monitor);
		var novosAlunos = new HashSet<>(alunos);
		novosAlunos.remove(monitor);
		return comParticipantes(novosMonitores, novosAlunos, convites);
	}

	public boolean temConvitePendente(Email aluno) {
		return convites.stream().anyMatch(convite -> convite.aluno().equals(aluno) && convite.pendente());
	}

	public boolean participa(Email pessoa) {
		return professores.contains(pessoa) || monitores.contains(pessoa) || alunos.contains(pessoa);
	}

	public boolean ehProfessor(Email pessoa) {
		return professores.contains(pessoa);
	}

	public boolean ehAluno(Email pessoa) {
		return alunos.contains(pessoa);
	}

	public SituacaoSala getSituacao() {
		if (excluidaEm.isPresent()) {
			return SituacaoSala.EXCLUIDA;
		}
		return arquivada ? SituacaoSala.ARQUIVADA : SituacaoSala.ATIVA;
	}

	public Optional<LocalDate> getPrazoRestauracao() {
		return excluidaEm.map(data -> data.plusDays(DIAS_RESTAURACAO));
	}

	@Override
	public Optional<SalaIdentificador> getIdentificador() {
		return identificador;
	}

	public String getNome() {
		return nome;
	}

	public MateriaIdentificador getMateria() {
		return materia;
	}

	public Optional<String> getDescricao() {
		return descricao;
	}

	public Set<Email> getProfessores() {
		return professores;
	}

	public Set<Email> getMonitores() {
		return monitores;
	}

	public Set<Email> getAlunos() {
		return alunos;
	}

	public int getMaximoMonitores() {
		return maximoMonitores;
	}

	public CodigoConvite getCodigoConvite() {
		return codigoConvite;
	}

	public Set<CodigoConvite> getCodigosAnteriores() {
		return codigosAnteriores;
	}

	public Email getCriadaPor() {
		return criadaPor;
	}

	public boolean isArquivada() {
		return arquivada;
	}

	public Optional<LocalDate> getExcluidaEm() {
		return excluidaEm;
	}

	public List<ConviteSala> getConvites() {
		return convites;
	}
}
