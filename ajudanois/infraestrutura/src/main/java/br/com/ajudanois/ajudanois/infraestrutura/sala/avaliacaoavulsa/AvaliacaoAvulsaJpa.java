package br.com.ajudanois.ajudanois.infraestrutura.sala.avaliacaoavulsa;

import java.time.LocalDateTime;

import org.jspecify.annotations.Nullable;

import br.com.ajudanois.ajudanois.dominio.Email;
import br.com.ajudanois.ajudanois.dominio.sala.avaliacao.IAvaliacao;
import br.com.ajudanois.ajudanois.dominio.sala.avaliacaoavulsa.AvaliacaoAvulsa;
import br.com.ajudanois.ajudanois.infraestrutura.administrativo.sala.SalaJpa;
import dev.sauloaraujo.d5.framework.infraestrutura.IAgregadoJpa;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "AVA_AVALIACAO_AVULSA")
public class AvaliacaoAvulsaJpa implements IAgregadoJpa<AvaliacaoAvulsa> {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "AVA_ID", updatable = false)
	private @Nullable Long identificador;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "SAL_ID", updatable = false)
	@NotNull
	private SalaJpa sala;

	@Column(name = "AVA_AUTOR", updatable = false)
	@NotNull
	@Size(max = Email.TAMANHO)
	private String autor;

	@Column(name = "AVA_MONITOR", updatable = false)
	@NotNull
	@Size(max = Email.TAMANHO)
	private String monitor;

	@Column(name = "AVA_TEXTO")
	@NotNull
	@Size(max = IAvaliacao.TEXTO_TAMANHO)
	private String texto;

	@Column(name = "AVA_ENVIADA_EM", updatable = false)
	@NotNull
	private LocalDateTime enviadaEm;

	@Column(name = "AVA_EDITADA_EM")
	private @Nullable LocalDateTime editadaEm;

	@Column(name = "AVA_EXCLUIDA_EM")
	private @Nullable LocalDateTime excluidaEm;

	@Column(name = "AVA_OCULTA")
	private boolean ocultaDoAutor;

	protected AvaliacaoAvulsaJpa() {
	}

	public AvaliacaoAvulsaJpa(@Nullable Long identificador, SalaJpa sala, String autor, String monitor, String texto,
			LocalDateTime enviadaEm, @Nullable LocalDateTime editadaEm, @Nullable LocalDateTime excluidaEm,
			boolean ocultaDoAutor) {
		this.identificador = identificador;
		this.sala = sala;
		this.autor = autor;
		this.monitor = monitor;
		this.texto = texto;
		this.enviadaEm = enviadaEm;
		this.editadaEm = editadaEm;
		this.excluidaEm = excluidaEm;
		this.ocultaDoAutor = ocultaDoAutor;
	}

	public @Nullable Long getIdentificador() {
		return identificador;
	}

	public SalaJpa getSala() {
		return sala;
	}

	public String getAutor() {
		return autor;
	}

	public String getMonitor() {
		return monitor;
	}

	public String getTexto() {
		return texto;
	}

	public LocalDateTime getEnviadaEm() {
		return enviadaEm;
	}

	public @Nullable LocalDateTime getEditadaEm() {
		return editadaEm;
	}

	public @Nullable LocalDateTime getExcluidaEm() {
		return excluidaEm;
	}

	public boolean isOcultaDoAutor() {
		return ocultaDoAutor;
	}
}
