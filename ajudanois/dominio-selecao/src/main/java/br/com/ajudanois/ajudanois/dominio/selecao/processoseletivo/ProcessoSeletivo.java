package br.com.ajudanois.ajudanois.dominio.selecao.processoseletivo;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import org.apache.commons.lang3.Validate;

import br.com.ajudanois.ajudanois.dominio.Email;
import br.com.ajudanois.ajudanois.dominio.administrativo.materia.MateriaIdentificador;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.SalaIdentificador;
import br.com.ajudanois.ajudanois.dominio.selecao.historico.Semestre;
import dev.sauloaraujo.d5.framework.dominio.IAgregado;

/**
 * Processo seletivo de monitores de uma matéria (F02), com as salas em que os aprovados vão atuar e o
 * formulário de inscrição. As inscrições ficam abertas desde a criação até o fim do prazo ou até quem
 * gerencia o processo finalizá-las; depois, o processo fica em avaliação até ser finalizado ou cancelado
 * (RN003).
 */
public final class ProcessoSeletivo implements IAgregado<ProcessoSeletivoIdentificador> {
	public static final int TITULO_TAMANHO = 120;
	public static final int DESCRICAO_TAMANHO = 500;
	public static final BigDecimal NOTA_MAXIMA = BigDecimal.TEN;

	public static final String TITULO_EM_BRANCO = "Informe o título do processo seletivo";
	public static final String TITULO_LONGO = "O título tem no máximo " + TITULO_TAMANHO + " caracteres";
	public static final String DESCRICAO_LONGA = "A descrição tem no máximo " + DESCRICAO_TAMANHO + " caracteres";
	public static final String VAGAS_INVALIDAS = "A quantidade de vagas deve ser um número inteiro maior que zero";
	public static final String SEM_SALAS = "Escolha pelo menos uma sala do Classroom";
	public static final String NOTA_INVALIDA = "A nota mínima deve ficar entre 0 e 10";
	public static final String CANCELADO_E_FINALIZADO = "O processo não pode estar cancelado e finalizado ao mesmo tempo";
	public static final String ENCERRADO = "O processo finalizado ou cancelado não pode mais ser alterado";
	public static final String INSCRICOES_NAO_INICIADAS = "As inscrições só podem ser finalizadas a partir da data de início";
	public static final String JA_FINALIZADO = "O processo finalizado não pode ser cancelado";
	public static final String JA_CANCELADO = "O processo já está cancelado";
	public static final String FORA_DA_AVALIACAO = "O processo precisa estar em avaliação";
	public static final String INSCRICOES_JA_FINALIZADAS = "As inscrições do processo já foram finalizadas";
	public static final String SALA_FORA_DO_PROCESSO_MODELO = "A sala %s não é uma sala deste processo";

	private final Optional<ProcessoSeletivoIdentificador> identificador;
	private final String titulo;
	private final MateriaIdentificador materia;
	private final Semestre semestre;
	private final int vagas;
	private final PeriodoInscricao inscricoes;
	private final List<SalaIdentificador> salas;
	private final Optional<BigDecimal> notaMinima;
	private final Optional<String> descricao;
	private final Formulario formulario;
	private final Email responsavel;
	private final boolean cancelado;
	private final boolean finalizado;
	private final boolean inscricoesFinalizadas;

	public ProcessoSeletivo(Optional<ProcessoSeletivoIdentificador> identificador, String titulo,
			MateriaIdentificador materia, Semestre semestre, int vagas, PeriodoInscricao inscricoes,
			List<SalaIdentificador> salas, Optional<BigDecimal> notaMinima, Optional<String> descricao,
			Formulario formulario, Email responsavel, boolean cancelado, boolean finalizado,
			boolean inscricoesFinalizadas) {
		this.identificador = Objects.requireNonNull(identificador);
		this.titulo = Validate.notBlank(titulo, TITULO_EM_BRANCO).strip();
		Validate.isTrue(this.titulo.length() <= TITULO_TAMANHO, TITULO_LONGO);
		this.materia = Objects.requireNonNull(materia);
		this.semestre = Objects.requireNonNull(semestre);
		// RN002
		Validate.isTrue(vagas > 0, VAGAS_INVALIDAS);
		this.vagas = vagas;
		this.inscricoes = Objects.requireNonNull(inscricoes);
		// RN006: uma ou mais salas, sem repetir.
		Validate.isTrue(!Objects.requireNonNull(salas).isEmpty(), SEM_SALAS);
		this.salas = List.copyOf(new LinkedHashSet<>(salas));
		this.notaMinima = Objects.requireNonNull(notaMinima);
		this.notaMinima.ifPresent(nota -> Validate.isTrue(nota.signum() >= 0 && nota.compareTo(NOTA_MAXIMA) <= 0,
				NOTA_INVALIDA));
		this.descricao = Objects.requireNonNull(descricao).map(String::strip).filter(texto -> !texto.isEmpty());
		this.descricao.ifPresent(texto -> Validate.isTrue(texto.length() <= DESCRICAO_TAMANHO, DESCRICAO_LONGA));
		this.formulario = Objects.requireNonNull(formulario);
		this.responsavel = Objects.requireNonNull(responsavel);
		Validate.isTrue(!(cancelado && finalizado), CANCELADO_E_FINALIZADO);
		this.cancelado = cancelado;
		this.finalizado = finalizado;
		this.inscricoesFinalizadas = inscricoesFinalizadas;
	}

	/** Processo cujas inscrições não foram finalizadas antes do prazo. */
	public ProcessoSeletivo(Optional<ProcessoSeletivoIdentificador> identificador, String titulo,
			MateriaIdentificador materia, Semestre semestre, int vagas, PeriodoInscricao inscricoes,
			List<SalaIdentificador> salas, Optional<BigDecimal> notaMinima, Optional<String> descricao,
			Formulario formulario, Email responsavel, boolean cancelado, boolean finalizado) {
		this(identificador, titulo, materia, semestre, vagas, inscricoes, salas, notaMinima, descricao, formulario,
				responsavel, cancelado, finalizado, false);
	}

	/** Processo novo: quem cria é o responsável, e o formulário ainda não foi montado (RN007). */
	public static ProcessoSeletivo novo(String titulo, MateriaIdentificador materia, Semestre semestre, int vagas,
			PeriodoInscricao inscricoes, List<SalaIdentificador> salas, Optional<BigDecimal> notaMinima,
			Optional<String> descricao, Email responsavel) {
		return new ProcessoSeletivo(Optional.empty(), titulo, materia, semestre, vagas, inscricoes, salas, notaMinima,
				descricao, Formulario.vazio(), responsavel, false, false, false);
	}

	/** RN003 */
	public SituacaoProcesso situacao(LocalDate hoje) {
		Objects.requireNonNull(hoje);
		if (cancelado) {
			return SituacaoProcesso.CANCELADO;
		}
		if (finalizado) {
			return SituacaoProcesso.FINALIZADO;
		}
		// As inscrições ficam abertas desde a criação, mesmo antes da data de início.
		return inscricoesFinalizadas || inscricoes.terminouAntesDe(hoje) ? SituacaoProcesso.EM_AVALIACAO
				: SituacaoProcesso.INSCRICOES_ABERTAS;
	}

	/** RN003: quem gerencia o processo finaliza as inscrições da data de início em diante, e ele passa à avaliação. */
	public ProcessoSeletivo finalizarInscricoes(LocalDate hoje) {
		var situacao = situacao(hoje);
		Validate.validState(!situacao.isEncerrado(), ENCERRADO);
		Validate.validState(situacao == SituacaoProcesso.INSCRICOES_ABERTAS, INSCRICOES_JA_FINALIZADAS);
		Validate.validState(!hoje.isBefore(inscricoes.getInicio()), INSCRICOES_NAO_INICIADAS);
		return new ProcessoSeletivo(identificador, titulo, materia, semestre, vagas, inscricoes, salas, notaMinima,
				descricao, formulario, responsavel, false, false, true);
	}

	/** RN004: os dados do formulário de cadastro; formulário, responsável e situação continuam. */
	public ProcessoSeletivo comDados(String novoTitulo, MateriaIdentificador novaMateria, Semestre novoSemestre,
			int novasVagas, PeriodoInscricao novasInscricoes, List<SalaIdentificador> novasSalas,
			Optional<BigDecimal> novaNotaMinima, Optional<String> novaDescricao) {
		Validate.validState(!cancelado && !finalizado, ENCERRADO);
		return new ProcessoSeletivo(identificador, novoTitulo, novaMateria, novoSemestre, novasVagas, novasInscricoes,
				novasSalas, novaNotaMinima, novaDescricao, formulario, responsavel, false, false, inscricoesFinalizadas);
	}

	/** RN007 e RN009: o formulário salvo ganha nova versão; o bloqueio por inscritos fica no serviço. */
	public ProcessoSeletivo salvarFormulario(List<Pergunta> perguntas) {
		Objects.requireNonNull(perguntas);
		var novo = formulario.salvar(perguntas);
		Validate.validState(!cancelado && !finalizado, ENCERRADO);
		return new ProcessoSeletivo(identificador, titulo, materia, semestre, vagas, inscricoes, salas, notaMinima,
				descricao, novo, responsavel, false, false, inscricoesFinalizadas);
	}

	/** RN005 */
	public ProcessoSeletivo cancelar() {
		Validate.validState(!finalizado, JA_FINALIZADO);
		Validate.validState(!cancelado, JA_CANCELADO);
		return new ProcessoSeletivo(identificador, titulo, materia, semestre, vagas, inscricoes, salas, notaMinima,
				descricao, formulario, responsavel, true, false, inscricoesFinalizadas);
	}

	/** RN015: os candidatos sem avaliação são conferidos pelo serviço. */
	public ProcessoSeletivo finalizar(LocalDate hoje) {
		validarEmAvaliacao(hoje);
		return new ProcessoSeletivo(identificador, titulo, materia, semestre, vagas, inscricoes, salas, notaMinima,
				descricao, formulario, responsavel, false, true, inscricoesFinalizadas);
	}

	/** RN010 */
	public void validarEmAvaliacao(LocalDate hoje) {
		Validate.validState(situacao(hoje) == SituacaoProcesso.EM_AVALIACAO, FORA_DA_AVALIACAO);
	}

	/** RN012: os monitores só são alocados nas salas do processo. */
	public void validarSalasDoProcesso(List<SalaIdentificador> escolhidas) {
		Objects.requireNonNull(escolhidas);
		Validate.isTrue(!escolhidas.isEmpty(), SEM_SALAS);
		for (var sala : escolhidas) {
			Validate.isTrue(salas.contains(sala), SALA_FORA_DO_PROCESSO_MODELO, sala);
		}
	}

	@Override
	public Optional<ProcessoSeletivoIdentificador> getIdentificador() {
		return identificador;
	}

	public String getTitulo() {
		return titulo;
	}

	public MateriaIdentificador getMateria() {
		return materia;
	}

	public Semestre getSemestre() {
		return semestre;
	}

	public int getVagas() {
		return vagas;
	}

	public PeriodoInscricao getInscricoes() {
		return inscricoes;
	}

	public List<SalaIdentificador> getSalas() {
		return salas;
	}

	public Optional<BigDecimal> getNotaMinima() {
		return notaMinima;
	}

	public Optional<String> getDescricao() {
		return descricao;
	}

	public Formulario getFormulario() {
		return formulario;
	}

	public Email getResponsavel() {
		return responsavel;
	}

	/** Se as inscrições foram finalizadas antes do prazo por quem gerencia o processo (RN003). */
	public boolean isInscricoesFinalizadas() {
		return inscricoesFinalizadas;
	}

	public boolean isCancelado() {
		return cancelado;
	}

	public boolean isFinalizado() {
		return finalizado;
	}
}
