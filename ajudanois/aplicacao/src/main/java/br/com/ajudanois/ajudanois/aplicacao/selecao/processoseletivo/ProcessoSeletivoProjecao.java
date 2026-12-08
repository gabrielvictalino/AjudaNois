package br.com.ajudanois.ajudanois.aplicacao.selecao.processoseletivo;

import java.time.LocalDate;
import java.util.Objects;

import br.com.ajudanois.ajudanois.dominio.selecao.processoseletivo.ProcessoSeletivo;
import br.com.ajudanois.ajudanois.dominio.selecao.processoseletivo.ProcessoSeletivoIdentificador;
import br.com.ajudanois.ajudanois.dominio.selecao.processoseletivo.SituacaoProcesso;
import dev.sauloaraujo.d5.framework.aplicacao.IProjecao;

/** Linha da lista de processos seletivos, com a situação do dia (RN003) e os números de inscritos. */
public final class ProcessoSeletivoProjecao implements IProjecao<ProcessoSeletivo> {
	private final ProcessoSeletivoIdentificador identificador;
	private final String titulo;
	private final String materiaCodigo;
	private final String materiaNome;
	private final String semestre;
	private final int vagas;
	private final LocalDate inicio;
	private final LocalDate fim;
	private final SituacaoProcesso situacao;
	private final long inscritos;
	private final long vagasPreenchidas;

	public ProcessoSeletivoProjecao(Long identificador, String titulo, String materiaCodigo, String materiaNome,
			String semestre, int vagas, LocalDate inicio, LocalDate fim, boolean cancelado, boolean finalizado,
			boolean inscricoesFinalizadas, long inscritos, long vagasPreenchidas) {
		this.identificador = new ProcessoSeletivoIdentificador(Objects.requireNonNull(identificador).toString());
		this.titulo = Objects.requireNonNull(titulo);
		this.materiaCodigo = Objects.requireNonNull(materiaCodigo);
		this.materiaNome = Objects.requireNonNull(materiaNome);
		this.semestre = Objects.requireNonNull(semestre);
		this.vagas = vagas;
		this.inicio = Objects.requireNonNull(inicio);
		this.fim = Objects.requireNonNull(fim);
		this.situacao = situacao(cancelado, finalizado, inscricoesFinalizadas, fim, LocalDate.now());
		this.inscritos = inscritos;
		this.vagasPreenchidas = vagasPreenchidas;
	}

	/** RN003, a mesma regra de {@link ProcessoSeletivo#situacao(LocalDate)}, a partir das colunas. */
	private static SituacaoProcesso situacao(boolean cancelado, boolean finalizado, boolean inscricoesFinalizadas,
			LocalDate fim, LocalDate hoje) {
		if (cancelado) {
			return SituacaoProcesso.CANCELADO;
		}
		if (finalizado) {
			return SituacaoProcesso.FINALIZADO;
		}
		return inscricoesFinalizadas || hoje.isAfter(fim) ? SituacaoProcesso.EM_AVALIACAO
				: SituacaoProcesso.INSCRICOES_ABERTAS;
	}

	public ProcessoSeletivoIdentificador getIdentificador() {
		return identificador;
	}

	public String getTitulo() {
		return titulo;
	}

	public String getMateriaCodigo() {
		return materiaCodigo;
	}

	public String getMateriaNome() {
		return materiaNome;
	}

	public String getSemestre() {
		return semestre;
	}

	public int getVagas() {
		return vagas;
	}

	public LocalDate getInicio() {
		return inicio;
	}

	public LocalDate getFim() {
		return fim;
	}

	public SituacaoProcesso getSituacao() {
		return situacao;
	}

	public long getInscritos() {
		return inscritos;
	}

	public long getVagasPreenchidas() {
		return vagasPreenchidas;
	}
}
