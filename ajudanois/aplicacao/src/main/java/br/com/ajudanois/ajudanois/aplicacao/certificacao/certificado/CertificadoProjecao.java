package br.com.ajudanois.ajudanois.aplicacao.certificacao.certificado;

import java.time.LocalDate;
import java.util.Objects;
import java.util.Optional;

import org.jspecify.annotations.Nullable;

import br.com.ajudanois.ajudanois.dominio.Email;
import br.com.ajudanois.ajudanois.dominio.certificacao.certificado.Certificado;
import br.com.ajudanois.ajudanois.dominio.certificacao.certificado.CertificadoIdentificador;
import br.com.ajudanois.ajudanois.dominio.certificacao.certificado.SituacaoCertificado;
import dev.sauloaraujo.d5.framework.aplicacao.IProjecao;

/** Linha da lista de certificados, com os nomes do monitor (F09) e da matéria (F10). */
public final class CertificadoProjecao implements IProjecao<Certificado> {
	private final CertificadoIdentificador identificador;
	private final Optional<String> codigo;
	private final Email monitor;
	private final String monitorNome;
	private final String materia;
	private final String semestre;
	private final SituacaoCertificado situacao;
	private final Optional<Integer> horas;
	private final Optional<LocalDate> emitidoEm;
	private final int versao;

	/** Chamado pela consulta JPQL; sem nome cadastrado, o monitor aparece pelo e-mail. */
	public CertificadoProjecao(Long identificador, @Nullable String codigo, String monitor,
			@Nullable String monitorNome, String materiaCodigo, String materiaNome, String semestre,
			SituacaoCertificado situacao, @Nullable Integer horas, @Nullable LocalDate emitidoEm, int versao) {
		this.identificador = new CertificadoIdentificador(identificador.toString());
		this.codigo = Optional.ofNullable(codigo);
		this.monitor = new Email(monitor);
		this.monitorNome = monitorNome == null ? monitor : monitorNome;
		this.materia = materiaCodigo + " · " + materiaNome;
		this.semestre = Objects.requireNonNull(semestre);
		this.situacao = Objects.requireNonNull(situacao);
		this.horas = Optional.ofNullable(horas);
		this.emitidoEm = Optional.ofNullable(emitidoEm);
		this.versao = versao;
	}

	public CertificadoIdentificador getIdentificador() {
		return identificador;
	}

	public Optional<String> getCodigo() {
		return codigo;
	}

	public Email getMonitor() {
		return monitor;
	}

	public String getMonitorNome() {
		return monitorNome;
	}

	public String getMateria() {
		return materia;
	}

	public String getSemestre() {
		return semestre;
	}

	public SituacaoCertificado getSituacao() {
		return situacao;
	}

	public Optional<Integer> getHoras() {
		return horas;
	}

	public Optional<LocalDate> getEmitidoEm() {
		return emitidoEm;
	}

	public int getVersao() {
		return versao;
	}
}
