package br.com.ajudanois.ajudanois.dominio.administrativo.materia;

import java.util.HashSet;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

import org.apache.commons.lang3.Validate;

import br.com.ajudanois.ajudanois.dominio.Email;
import dev.sauloaraujo.d5.framework.dominio.IAgregado;

/**
 * Matéria usada nas salas (F04), nos processos seletivos (F02), no histórico acadêmico (F03) e nas
 * matérias que cada professor leciona (F09).
 */
public final class Materia implements IAgregado<MateriaIdentificador> {
	public static final int NOME_TAMANHO = 120;
	public static final int DESCRICAO_TAMANHO = 500;
	public static final String NOME_EM_BRANCO = "Informe o nome da matéria";
	public static final String NOME_LONGO = "O nome da matéria tem no máximo " + NOME_TAMANHO + " caracteres";
	public static final String DESCRICAO_LONGA = "A descrição da matéria tem no máximo " + DESCRICAO_TAMANHO
			+ " caracteres";
	public static final String SEM_PROFESSOR = "A matéria precisa ter pelo menos um professor";
	public static final String JA_ARQUIVADA = "A matéria já está arquivada";
	public static final String NAO_ARQUIVADA = "A matéria não está arquivada";

	private final Optional<MateriaIdentificador> identificador;
	private final MateriaCodigo codigo;
	private final String nome;
	private final Optional<String> descricao;
	private final Set<Email> professores;
	private final boolean arquivada;

	public Materia(Optional<MateriaIdentificador> identificador, MateriaCodigo codigo, String nome,
			Optional<String> descricao, Set<Email> professores, Optional<Boolean> arquivada) {
		this.identificador = Objects.requireNonNull(identificador);
		this.codigo = Objects.requireNonNull(codigo);
		this.nome = Validate.notBlank(nome, NOME_EM_BRANCO).strip();
		Validate.isTrue(this.nome.length() <= NOME_TAMANHO, NOME_LONGO);
		this.descricao = Objects.requireNonNull(descricao).map(String::strip).filter(texto -> !texto.isEmpty());
		this.descricao.ifPresent(texto -> Validate.isTrue(texto.length() <= DESCRICAO_TAMANHO, DESCRICAO_LONGA));
		// RN011: toda matéria tem pelo menos um professor.
		Validate.isTrue(!Objects.requireNonNull(professores).isEmpty(), SEM_PROFESSOR);
		this.professores = Set.copyOf(professores);
		this.arquivada = Objects.requireNonNull(arquivada).orElse(false);
	}

	/** RN005: a matéria arquivada não pode ser usada em novas salas nem em novos processos seletivos. */
	public Materia arquivar() {
		Validate.validState(!arquivada, JA_ARQUIVADA);
		return new Materia(identificador, codigo, nome, descricao, professores, Optional.of(true));
	}

	/** RN007: a matéria volta a poder ser usada. */
	public Materia desarquivar() {
		Validate.validState(arquivada, NAO_ARQUIVADA);
		return new Materia(identificador, codigo, nome, descricao, professores, Optional.of(false));
	}

	/** F09 (RN011): o professor passa a lecionar a matéria. */
	public Materia comProfessor(Email professor) {
		var novos = new HashSet<>(professores);
		novos.add(Objects.requireNonNull(professor));
		return new Materia(identificador, codigo, nome, descricao, novos, Optional.of(arquivada));
	}

	/** F09 (RN006 e RN011): o professor deixa de lecionar a matéria. */
	public Materia semProfessor(Email professor) {
		var novos = new HashSet<>(professores);
		novos.remove(Objects.requireNonNull(professor));
		return new Materia(identificador, codigo, nome, descricao, novos, Optional.of(arquivada));
	}

	public boolean lecionadaPor(Email professor) {
		return professores.contains(Objects.requireNonNull(professor));
	}

	@Override
	public Optional<MateriaIdentificador> getIdentificador() {
		return identificador;
	}

	public MateriaCodigo getCodigo() {
		return codigo;
	}

	public String getNome() {
		return nome;
	}

	public Optional<String> getDescricao() {
		return descricao;
	}

	public Set<Email> getProfessores() {
		return professores;
	}

	public boolean isArquivada() {
		return arquivada;
	}
}
