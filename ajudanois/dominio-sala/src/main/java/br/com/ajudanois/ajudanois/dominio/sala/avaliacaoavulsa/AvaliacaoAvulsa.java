package br.com.ajudanois.ajudanois.dominio.sala.avaliacaoavulsa;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.Optional;

import org.apache.commons.lang3.Validate;

import br.com.ajudanois.ajudanois.dominio.Email;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.SalaIdentificador;
import br.com.ajudanois.ajudanois.dominio.sala.avaliacao.IAvaliacao;
import br.com.ajudanois.ajudanois.dominio.sala.avaliacao.SituacaoAvaliacao;
import dev.sauloaraujo.d5.framework.dominio.IAgregado;

/**
 * Avaliação avulsa do monitor (F13, RN002): só texto, enviada pelo aluno na área "Fazer uma
 * avaliação" da sala. O autor é guardado para o limite por mês (RN003) e para o próprio aluno editar,
 * excluir e ocultar (RN010 e RN011), mas quem lê recebe a avaliação pelo proxy
 * {@link br.com.ajudanois.ajudanois.dominio.sala.avaliacao.AvaliacaoAnonima}. A exclusão não apaga: a
 * avaliação fica como "excluída" para quem lê (RN010).
 */
public final class AvaliacaoAvulsa implements IAgregado<AvaliacaoAvulsaIdentificador>, IAvaliacao {
	public static final String JA_EXCLUIDA = "A avaliação já foi excluída";
	public static final String JA_OCULTA = "A avaliação já está oculta";

	private final Optional<AvaliacaoAvulsaIdentificador> identificador;
	private final SalaIdentificador sala;
	private final Email autor;
	private final Email monitor;
	private final String texto;
	private final LocalDateTime enviadaEm;
	private final Optional<LocalDateTime> editadaEm;
	private final Optional<LocalDateTime> excluidaEm;
	private final boolean ocultaDoAutor;

	public AvaliacaoAvulsa(Optional<AvaliacaoAvulsaIdentificador> identificador, SalaIdentificador sala, Email autor,
			Email monitor, String texto, LocalDateTime enviadaEm, Optional<LocalDateTime> editadaEm,
			Optional<LocalDateTime> excluidaEm, boolean ocultaDoAutor) {
		this.identificador = Objects.requireNonNull(identificador);
		this.sala = Objects.requireNonNull(sala);
		this.autor = Objects.requireNonNull(autor);
		this.monitor = Objects.requireNonNull(monitor);
		this.texto = IAvaliacao.validarTexto(texto);
		this.enviadaEm = Objects.requireNonNull(enviadaEm);
		this.editadaEm = Objects.requireNonNull(editadaEm);
		this.excluidaEm = Objects.requireNonNull(excluidaEm);
		this.ocultaDoAutor = ocultaDoAutor;
	}

	/** Avaliação recém-enviada pelo aluno. */
	public static AvaliacaoAvulsa nova(SalaIdentificador sala, Email autor, Email monitor, String texto,
			LocalDateTime agora) {
		return new AvaliacaoAvulsa(Optional.empty(), sala, autor, monitor, texto, agora, Optional.empty(),
				Optional.empty(), false);
	}

	/** RN010: o texto novo, com a data da edição. A avaliação excluída não é mais editada. */
	public AvaliacaoAvulsa editar(String novoTexto, LocalDateTime agora) {
		Objects.requireNonNull(novoTexto);
		Objects.requireNonNull(agora);
		var limpo = IAvaliacao.validarTexto(novoTexto);
		Validate.validState(excluidaEm.isEmpty(), JA_EXCLUIDA);
		return new AvaliacaoAvulsa(identificador, sala, autor, monitor, limpo, enviadaEm, Optional.of(agora),
				excluidaEm, ocultaDoAutor);
	}

	/** RN010: a exclusão não pode ser desfeita e não libera outra avaliação no mês (RN003). */
	public AvaliacaoAvulsa excluir(LocalDateTime agora) {
		Objects.requireNonNull(agora);
		Validate.validState(excluidaEm.isEmpty(), JA_EXCLUIDA);
		return new AvaliacaoAvulsa(identificador, sala, autor, monitor, texto, enviadaEm, editadaEm,
				Optional.of(agora), ocultaDoAutor);
	}

	/** RN011: some só da lista do autor; quem lê continua vendo. Não pode ser desfeito. */
	public AvaliacaoAvulsa ocultar() {
		Validate.validState(!ocultaDoAutor, JA_OCULTA);
		return new AvaliacaoAvulsa(identificador, sala, autor, monitor, texto, enviadaEm, editadaEm, excluidaEm,
				true);
	}

	public boolean enviadaPor(Email pessoa) {
		return autor.equals(Objects.requireNonNull(pessoa));
	}

	@Override
	public Optional<AvaliacaoAvulsaIdentificador> getIdentificador() {
		return identificador;
	}

	public SalaIdentificador getSala() {
		return sala;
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

	@Override
	public String getTexto() {
		return texto;
	}

	@Override
	public Optional<Integer> getEstrelas() {
		return Optional.empty();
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
		if (excluidaEm.isPresent()) {
			return SituacaoAvaliacao.EXCLUIDA;
		}
		return editadaEm.isPresent() ? SituacaoAvaliacao.EDITADA : SituacaoAvaliacao.ENVIADA;
	}

	@Override
	public Optional<LocalDateTime> getAlteradaEm() {
		return excluidaEm.or(() -> editadaEm);
	}
}
