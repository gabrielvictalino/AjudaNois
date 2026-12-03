package br.com.ajudanois.ajudanois.aplicacao.sala.entrega;

import java.time.LocalDateTime;
import java.util.Objects;

import org.jspecify.annotations.Nullable;

import br.com.ajudanois.ajudanois.dominio.sala.entrega.Entrega;
import br.com.ajudanois.ajudanois.dominio.sala.entrega.EntregaIdentificador;
import dev.sauloaraujo.d5.framework.aplicacao.IProjecao;

/** Linha da pesquisa de entregas de uma atividade, para quem gerencia (RN012). */
public final class EntregaProjecao implements IProjecao<Entrega> {
	private final EntregaIdentificador identificador;
	private final String aluno;
	private final LocalDateTime entregueEm;
	private final boolean corrigida;

	public EntregaProjecao(EntregaIdentificador identificador, String aluno, LocalDateTime entregueEm,
			boolean corrigida) {
		this.identificador = Objects.requireNonNull(identificador);
		this.aluno = Objects.requireNonNull(aluno);
		this.entregueEm = Objects.requireNonNull(entregueEm);
		this.corrigida = corrigida;
	}

	/** Chamado pela consulta JPQL com os tipos das colunas. */
	public EntregaProjecao(Long identificador, String aluno, LocalDateTime entregueEm,
			@Nullable LocalDateTime corrigidaEm) {
		this(new EntregaIdentificador(Objects.requireNonNull(identificador).toString()), aluno, entregueEm,
				corrigidaEm != null);
	}

	public EntregaIdentificador getIdentificador() {
		return identificador;
	}

	public String getAluno() {
		return aluno;
	}

	public LocalDateTime getEntregueEm() {
		return entregueEm;
	}

	public boolean isCorrigida() {
		return corrigida;
	}
}
