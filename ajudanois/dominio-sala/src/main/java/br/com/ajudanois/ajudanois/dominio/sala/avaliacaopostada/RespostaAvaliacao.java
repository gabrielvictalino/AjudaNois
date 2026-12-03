package br.com.ajudanois.ajudanois.dominio.sala.avaliacaopostada;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.Optional;

import org.apache.commons.lang3.Validate;
import org.jspecify.annotations.Nullable;

import br.com.ajudanois.ajudanois.dominio.Email;
import br.com.ajudanois.ajudanois.dominio.sala.avaliacao.IAvaliacao;
import br.com.ajudanois.ajudanois.dominio.sala.avaliacao.SituacaoAvaliacao;
import dev.sauloaraujo.d5.framework.dominio.IObjetoValor;

/**
 * Resposta de um aluno sobre um monitor à avaliação postada (RN006). Como a avaliação avulsa, guarda
 * o autor, mas quem lê a recebe pelo proxy anônimo (RN008).
 */
public final class RespostaAvaliacao implements IObjetoValor, IAvaliacao {
	public static final String JA_EXCLUIDA = "A resposta já foi excluída";
	public static final String JA_OCULTA = "A resposta já está oculta";

	private final Email autor;
	private final Email monitor;
	private final int estrelas;
	private final String texto;
	private final LocalDateTime enviadaEm;
	private final Optional<LocalDateTime> editadaEm;
	private final Optional<LocalDateTime> excluidaEm;
	private final boolean ocultaDoAutor;

	public RespostaAvaliacao(Email autor, Email monitor, int estrelas, String texto, LocalDateTime enviadaEm,
			Optional<LocalDateTime> editadaEm, Optional<LocalDateTime> excluidaEm, boolean ocultaDoAutor) {
		this.autor = Objects.requireNonNull(autor);
		var nota = new NotaMonitor(monitor, estrelas, texto);
		this.monitor = nota.monitor();
		this.estrelas = nota.estrelas();
		this.texto = nota.texto();
		this.enviadaEm = Objects.requireNonNull(enviadaEm);
		this.editadaEm = Objects.requireNonNull(editadaEm);
		this.excluidaEm = Objects.requireNonNull(excluidaEm);
		this.ocultaDoAutor = ocultaDoAutor;
	}

	public static RespostaAvaliacao nova(Email autor, NotaMonitor nota, LocalDateTime agora) {
		Objects.requireNonNull(nota);
		return new RespostaAvaliacao(autor, nota.monitor(), nota.estrelas(), nota.texto(), agora, Optional.empty(),
				Optional.empty(), false);
	}

	public boolean de(Email pessoa, Email sobreMonitor) {
		return autor.equals(pessoa) && monitor.equals(sobreMonitor);
	}

	public boolean excluida() {
		return excluidaEm.isPresent();
	}

	RespostaAvaliacao editar(NotaMonitor nota, LocalDateTime agora) {
		Validate.validState(!excluida(), JA_EXCLUIDA);
		return new RespostaAvaliacao(autor, monitor, nota.estrelas(), nota.texto(), enviadaEm, Optional.of(agora),
				excluidaEm, ocultaDoAutor);
	}

	RespostaAvaliacao excluir(LocalDateTime agora) {
		Validate.validState(!excluida(), JA_EXCLUIDA);
		return new RespostaAvaliacao(autor, monitor, estrelas, texto, enviadaEm, editadaEm, Optional.of(agora),
				ocultaDoAutor);
	}

	RespostaAvaliacao ocultar() {
		Validate.validState(!ocultaDoAutor, JA_OCULTA);
		return new RespostaAvaliacao(autor, monitor, estrelas, texto, enviadaEm, editadaEm, excluidaEm, true);
	}

	@Override
	public Email getAutor() {
		return autor;
	}

	@Override
	public String getAutorExibido() {
		return autor.toString();
	}

	@Override
	public Email getMonitor() {
		return monitor;
	}

	/** A nota em estrelas, guardada sempre; {@link #getEstrelas()} é a vista da leitura. */
	public int getNota() {
		return estrelas;
	}

	@Override
	public Optional<Integer> getEstrelas() {
		return Optional.of(estrelas);
	}

	@Override
	public String getTexto() {
		return texto;
	}

	@Override
	public LocalDateTime getEnviadaEm() {
		return enviadaEm;
	}

	public Optional<LocalDateTime> getEditadaEm() {
		return editadaEm;
	}

	public Optional<LocalDateTime> getExcluidaEm() {
		return excluidaEm;
	}

	public boolean isOcultaDoAutor() {
		return ocultaDoAutor;
	}

	@Override
	public SituacaoAvaliacao getSituacao() {
		if (excluida()) {
			return SituacaoAvaliacao.EXCLUIDA;
		}
		return editadaEm.isPresent() ? SituacaoAvaliacao.EDITADA : SituacaoAvaliacao.ENVIADA;
	}

	@Override
	public Optional<LocalDateTime> getAlteradaEm() {
		return excluidaEm.or(() -> editadaEm);
	}

	@Override
	public boolean equals(@Nullable Object objeto) {
		return objeto instanceof RespostaAvaliacao outra && autor.equals(outra.autor) && monitor.equals(outra.monitor)
				&& estrelas == outra.estrelas && texto.equals(outra.texto) && enviadaEm.equals(outra.enviadaEm)
				&& editadaEm.equals(outra.editadaEm) && excluidaEm.equals(outra.excluidaEm)
				&& ocultaDoAutor == outra.ocultaDoAutor;
	}

	@Override
	public int hashCode() {
		return Objects.hash(autor, monitor, estrelas, texto, enviadaEm, editadaEm, excluidaEm, ocultaDoAutor);
	}
}
