package br.com.ajudanois.ajudanois.aplicacao.sala.avaliacaoavulsa;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.Optional;

import org.jspecify.annotations.Nullable;

import br.com.ajudanois.ajudanois.dominio.Email;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.SalaIdentificador;
import br.com.ajudanois.ajudanois.dominio.sala.avaliacao.SituacaoAvaliacao;
import br.com.ajudanois.ajudanois.dominio.sala.avaliacaoavulsa.AvaliacaoAvulsa;
import br.com.ajudanois.ajudanois.dominio.sala.avaliacaoavulsa.AvaliacaoAvulsaIdentificador;
import dev.sauloaraujo.d5.framework.aplicacao.IProjecao;

/**
 * Linha da pesquisa de avaliações avulsas. Não tem o autor (RN008), e a excluída vem sem texto
 * (RN010).
 */
public final class AvaliacaoAvulsaProjecao implements IProjecao<AvaliacaoAvulsa> {
	private final AvaliacaoAvulsaIdentificador identificador;
	private final SalaIdentificador sala;
	private final Email monitor;
	private final Optional<String> texto;
	private final SituacaoAvaliacao situacao;
	private final LocalDateTime enviadaEm;
	private final Optional<LocalDateTime> alteradaEm;

	public AvaliacaoAvulsaProjecao(AvaliacaoAvulsaIdentificador identificador, SalaIdentificador sala, Email monitor,
			Optional<String> texto, SituacaoAvaliacao situacao, LocalDateTime enviadaEm,
			Optional<LocalDateTime> alteradaEm) {
		this.identificador = Objects.requireNonNull(identificador);
		this.sala = Objects.requireNonNull(sala);
		this.monitor = Objects.requireNonNull(monitor);
		this.texto = Objects.requireNonNull(texto);
		this.situacao = Objects.requireNonNull(situacao);
		this.enviadaEm = Objects.requireNonNull(enviadaEm);
		this.alteradaEm = Objects.requireNonNull(alteradaEm);
	}

	public AvaliacaoAvulsaProjecao(Long identificador, Long sala, String monitor, String texto,
			LocalDateTime enviadaEm, @Nullable LocalDateTime editadaEm, @Nullable LocalDateTime excluidaEm) {
		this(new AvaliacaoAvulsaIdentificador(identificador.toString()), new SalaIdentificador(sala.toString()),
				new Email(monitor), excluidaEm == null ? Optional.of(texto) : Optional.empty(),
				excluidaEm != null ? SituacaoAvaliacao.EXCLUIDA
						: editadaEm != null ? SituacaoAvaliacao.EDITADA : SituacaoAvaliacao.ENVIADA,
				enviadaEm, Optional.ofNullable(excluidaEm != null ? excluidaEm : editadaEm));
	}

	public AvaliacaoAvulsaIdentificador getIdentificador() {
		return identificador;
	}

	public SalaIdentificador getSala() {
		return sala;
	}

	public Email getMonitor() {
		return monitor;
	}

	public Optional<String> getTexto() {
		return texto;
	}

	public SituacaoAvaliacao getSituacao() {
		return situacao;
	}

	public LocalDateTime getEnviadaEm() {
		return enviadaEm;
	}

	public Optional<LocalDateTime> getAlteradaEm() {
		return alteradaEm;
	}
}
