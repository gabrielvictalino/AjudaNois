package br.com.ajudanois.ajudanois.aplicacao.certificacao.certificado;

import java.util.Objects;
import java.util.Optional;

import br.com.ajudanois.ajudanois.dominio.certificacao.certificado.SituacaoCertificado;
import dev.sauloaraujo.d5.framework.aplicacao.impl.Consulta;

/**
 * Pesquisa de certificados pela situação, pelo semestre e por parte do nome ou do e-mail do monitor.
 * O leitor e se ele vê todos são preenchidos pelo serviço de aplicação com quem está logado; o que
 * vier do pedido é ignorado.
 */
public final class CertificadoConsulta extends Consulta<CertificadoOrdenacao> {
	private final Optional<SituacaoCertificado> situacao;
	private final Optional<String> semestre;
	private final Optional<String> monitor;
	private final Optional<String> leitor;
	private final Optional<Boolean> todos;

	public CertificadoConsulta(Optional<CertificadoOrdenacao> ordenacao, Optional<Boolean> descendente,
			Optional<Integer> indicePagina, Optional<Integer> tamanhoPagina, Optional<SituacaoCertificado> situacao,
			Optional<String> semestre, Optional<String> monitor, Optional<String> leitor, Optional<Boolean> todos) {
		super(ordenacao, descendente, indicePagina, tamanhoPagina);
		this.situacao = Objects.requireNonNull(situacao);
		this.semestre = Objects.requireNonNull(semestre).map(String::strip).filter(texto -> !texto.isEmpty());
		this.monitor = Objects.requireNonNull(monitor).map(String::strip).filter(texto -> !texto.isEmpty());
		this.leitor = Objects.requireNonNull(leitor);
		this.todos = Objects.requireNonNull(todos);
	}

	CertificadoConsulta comLeitor(String novoLeitor, boolean novosTodos) {
		return new CertificadoConsulta(getOrdenacao(), Optional.of(isDescendente()), Optional.of(getIndicePagina()),
				Optional.of(getTamanhoPagina()), situacao, semestre, monitor, Optional.of(novoLeitor),
				Optional.of(novosTodos));
	}

	public Optional<SituacaoCertificado> getSituacao() {
		return situacao;
	}

	public Optional<String> getSemestre() {
		return semestre;
	}

	public Optional<String> getMonitor() {
		return monitor;
	}

	public Optional<String> getLeitor() {
		return leitor;
	}

	public Optional<Boolean> getTodos() {
		return todos;
	}
}
