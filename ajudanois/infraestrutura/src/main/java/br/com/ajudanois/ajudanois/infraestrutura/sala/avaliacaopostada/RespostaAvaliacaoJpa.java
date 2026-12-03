package br.com.ajudanois.ajudanois.infraestrutura.sala.avaliacaopostada;

import java.time.LocalDateTime;

import org.jspecify.annotations.Nullable;

import br.com.ajudanois.ajudanois.dominio.Email;
import br.com.ajudanois.ajudanois.dominio.sala.avaliacao.IAvaliacao;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Embeddable
public class RespostaAvaliacaoJpa {
	@Column(name = "AVR_AUTOR")
	@NotNull
	@Size(max = Email.TAMANHO)
	private String autor;

	@Column(name = "AVR_MONITOR")
	@NotNull
	@Size(max = Email.TAMANHO)
	private String monitor;

	@Column(name = "AVR_ESTRELAS")
	private int estrelas;

	@Column(name = "AVR_TEXTO")
	@NotNull
	@Size(max = IAvaliacao.TEXTO_TAMANHO)
	private String texto;

	@Column(name = "AVR_ENVIADA_EM")
	@NotNull
	private LocalDateTime enviadaEm;

	@Column(name = "AVR_EDITADA_EM")
	private @Nullable LocalDateTime editadaEm;

	@Column(name = "AVR_EXCLUIDA_EM")
	private @Nullable LocalDateTime excluidaEm;

	@Column(name = "AVR_OCULTA")
	private boolean ocultaDoAutor;

	protected RespostaAvaliacaoJpa() {
	}

	public RespostaAvaliacaoJpa(String autor, String monitor, int estrelas, String texto, LocalDateTime enviadaEm,
			@Nullable LocalDateTime editadaEm, @Nullable LocalDateTime excluidaEm, boolean ocultaDoAutor) {
		this.autor = autor;
		this.monitor = monitor;
		this.estrelas = estrelas;
		this.texto = texto;
		this.enviadaEm = enviadaEm;
		this.editadaEm = editadaEm;
		this.excluidaEm = excluidaEm;
		this.ocultaDoAutor = ocultaDoAutor;
	}

	public String getAutor() {
		return autor;
	}

	public String getMonitor() {
		return monitor;
	}

	public int getEstrelas() {
		return estrelas;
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
