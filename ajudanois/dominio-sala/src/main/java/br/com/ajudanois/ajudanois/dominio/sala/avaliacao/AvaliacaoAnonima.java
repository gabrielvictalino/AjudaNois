package br.com.ajudanois.ajudanois.dominio.sala.avaliacao;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.Optional;

import br.com.ajudanois.ajudanois.dominio.Email;

/**
 * Proxy de proteção das avaliações (F13, RN008 a RN010). Quem lê (o professor da sala e a
 * coordenação) recebe a avaliação por este objeto: ele repassa a sala, o monitor, a data, a
 * situação, o texto e a nota, mas não entrega quem enviou, que aparece como
 * {@value #AUTOR_ANONIMO}. Na avaliação excluída, também não entrega o texto nem a nota.
 */
public final class AvaliacaoAnonima implements IAvaliacao {
	public static final String AUTOR_ANONIMO = "Aluno anônimo";
	public static final String AUTOR_PROTEGIDO = "A avaliação é anônima: o autor não é mostrado a quem lê";

	private final IAvaliacao avaliacao;

	public AvaliacaoAnonima(IAvaliacao avaliacao) {
		this.avaliacao = Objects.requireNonNull(avaliacao);
	}

	private boolean excluida() {
		return avaliacao.getSituacao() == SituacaoAvaliacao.EXCLUIDA;
	}

	@Override
	public Email getMonitor() {
		return avaliacao.getMonitor();
	}

	/** O autor não sai do proxy (RN008). */
	@Override
	public Email getAutor() {
		throw new IllegalStateException(AUTOR_PROTEGIDO);
	}

	@Override
	public String getAutorExibido() {
		return AUTOR_ANONIMO;
	}

	/** Vazio na avaliação excluída (RN010). */
	@Override
	public String getTexto() {
		return excluida() ? "" : avaliacao.getTexto();
	}

	@Override
	public Optional<Integer> getEstrelas() {
		return excluida() ? Optional.empty() : avaliacao.getEstrelas();
	}

	@Override
	public LocalDateTime getEnviadaEm() {
		return avaliacao.getEnviadaEm();
	}

	@Override
	public SituacaoAvaliacao getSituacao() {
		return avaliacao.getSituacao();
	}

	@Override
	public Optional<LocalDateTime> getAlteradaEm() {
		return avaliacao.getAlteradaEm();
	}
}
