package br.com.ajudanois.ajudanois.aplicacao.selecao.inscricao;

import java.time.LocalDateTime;
import java.util.Objects;

import br.com.ajudanois.ajudanois.dominio.selecao.inscricao.Inscricao;
import br.com.ajudanois.ajudanois.dominio.selecao.inscricao.InscricaoIdentificador;
import br.com.ajudanois.ajudanois.dominio.selecao.inscricao.SituacaoInscricao;
import br.com.ajudanois.ajudanois.dominio.selecao.processoseletivo.ProcessoSeletivoIdentificador;
import dev.sauloaraujo.d5.framework.aplicacao.IProjecao;

/** Linha da lista "Minhas inscrições". */
public final class InscricaoProjecao implements IProjecao<Inscricao> {
	private final InscricaoIdentificador identificador;
	private final ProcessoSeletivoIdentificador processo;
	private final String processoTitulo;
	private final String materiaCodigo;
	private final String materiaNome;
	private final LocalDateTime inscritaEm;
	private final SituacaoInscricao situacao;

	public InscricaoProjecao(InscricaoIdentificador identificador, ProcessoSeletivoIdentificador processo,
			String processoTitulo, String materiaCodigo, String materiaNome, LocalDateTime inscritaEm,
			SituacaoInscricao situacao) {
		this.identificador = Objects.requireNonNull(identificador);
		this.processo = Objects.requireNonNull(processo);
		this.processoTitulo = Objects.requireNonNull(processoTitulo);
		this.materiaCodigo = Objects.requireNonNull(materiaCodigo);
		this.materiaNome = Objects.requireNonNull(materiaNome);
		this.inscritaEm = Objects.requireNonNull(inscritaEm);
		this.situacao = Objects.requireNonNull(situacao);
	}

	/** Construtor chamado pela consulta JPQL, com os tipos das colunas. */
	public InscricaoProjecao(Long identificador, Long processo, String processoTitulo, String materiaCodigo,
			String materiaNome, LocalDateTime inscritaEm, SituacaoInscricao situacao) {
		this(new InscricaoIdentificador(Objects.requireNonNull(identificador).toString()),
				new ProcessoSeletivoIdentificador(Objects.requireNonNull(processo).toString()), processoTitulo,
				materiaCodigo, materiaNome, inscritaEm, situacao);
	}

	public InscricaoIdentificador getIdentificador() {
		return identificador;
	}

	public ProcessoSeletivoIdentificador getProcesso() {
		return processo;
	}

	public String getProcessoTitulo() {
		return processoTitulo;
	}

	public String getMateriaCodigo() {
		return materiaCodigo;
	}

	public String getMateriaNome() {
		return materiaNome;
	}

	public LocalDateTime getInscritaEm() {
		return inscritaEm;
	}

	public SituacaoInscricao getSituacao() {
		return situacao;
	}
}
