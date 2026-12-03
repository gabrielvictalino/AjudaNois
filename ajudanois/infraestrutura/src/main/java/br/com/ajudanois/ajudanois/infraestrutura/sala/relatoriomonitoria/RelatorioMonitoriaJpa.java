package br.com.ajudanois.ajudanois.infraestrutura.sala.relatoriomonitoria;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.jspecify.annotations.Nullable;

import br.com.ajudanois.ajudanois.dominio.Email;
import br.com.ajudanois.ajudanois.dominio.sala.relatoriomonitoria.RelatorioMonitoria;
import br.com.ajudanois.ajudanois.dominio.sala.relatoriomonitoria.SituacaoRelatorio;
import br.com.ajudanois.ajudanois.infraestrutura.administrativo.sala.SalaJpa;
import dev.sauloaraujo.d5.framework.infraestrutura.IAgregadoJpa;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Relatório de monitoria (F12). O excluído depois do envio continua na tabela (RN008). */
@Entity
@Table(name = "RMO_RELATORIO_MONITORIA")
public class RelatorioMonitoriaJpa implements IAgregadoJpa<RelatorioMonitoria> {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "RMO_ID", updatable = false)
	private @Nullable Long identificador;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "SAL_ID", updatable = false)
	@NotNull
	private SalaJpa sala;

	@Column(name = "USU_EMAIL", updatable = false)
	@NotNull
	@Size(max = Email.TAMANHO)
	private String monitor;

	@Column(name = "RMO_TITULO")
	@NotNull
	@Size(max = RelatorioMonitoria.TITULO_TAMANHO)
	private String titulo;

	@Column(name = "RMO_INICIO")
	@NotNull
	private LocalDate inicio;

	@Column(name = "RMO_FIM")
	@NotNull
	private LocalDate fim;

	@Column(name = "RMO_TEXTO")
	@NotNull
	@Size(max = RelatorioMonitoria.TEXTO_TAMANHO)
	private String texto;

	@Column(name = "RMO_SITUACAO")
	@Enumerated(EnumType.STRING)
	@NotNull
	private SituacaoRelatorio situacao;

	@Column(name = "RMO_ENVIADO_EM")
	private @Nullable LocalDateTime enviadoEm;

	@Column(name = "RMO_EXCLUIDO_EM")
	private @Nullable LocalDateTime excluidoEm;

	@ElementCollection(fetch = FetchType.EAGER)
	@CollectionTable(name = "RMO_ANEXO", joinColumns = @JoinColumn(name = "RMO_ID"))
	@OrderColumn(name = "RMO_ANX_ORDEM")
	private List<AnexoRelatorioJpa> anexos = new ArrayList<>();

	protected RelatorioMonitoriaJpa() {
	}

	public RelatorioMonitoriaJpa(@Nullable Long identificador, SalaJpa sala, String monitor, String titulo,
			LocalDate inicio, LocalDate fim, String texto, SituacaoRelatorio situacao,
			@Nullable LocalDateTime enviadoEm, @Nullable LocalDateTime excluidoEm, List<AnexoRelatorioJpa> anexos) {
		this.identificador = identificador;
		this.sala = sala;
		this.monitor = monitor;
		this.titulo = titulo;
		this.inicio = inicio;
		this.fim = fim;
		this.texto = texto;
		this.situacao = situacao;
		this.enviadoEm = enviadoEm;
		this.excluidoEm = excluidoEm;
		this.anexos = new ArrayList<>(anexos);
	}

	public @Nullable Long getIdentificador() {
		return identificador;
	}

	public SalaJpa getSala() {
		return sala;
	}

	public String getMonitor() {
		return monitor;
	}

	public String getTitulo() {
		return titulo;
	}

	public LocalDate getInicio() {
		return inicio;
	}

	public LocalDate getFim() {
		return fim;
	}

	public String getTexto() {
		return texto;
	}

	public SituacaoRelatorio getSituacao() {
		return situacao;
	}

	public @Nullable LocalDateTime getEnviadoEm() {
		return enviadoEm;
	}

	public @Nullable LocalDateTime getExcluidoEm() {
		return excluidoEm;
	}

	public List<AnexoRelatorioJpa> getAnexos() {
		return anexos;
	}
}
