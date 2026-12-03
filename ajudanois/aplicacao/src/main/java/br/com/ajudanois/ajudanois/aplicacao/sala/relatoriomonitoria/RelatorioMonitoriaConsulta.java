package br.com.ajudanois.ajudanois.aplicacao.sala.relatoriomonitoria;

import java.util.Objects;
import java.util.Optional;

import br.com.ajudanois.ajudanois.dominio.sala.relatoriomonitoria.SituacaoRelatorio;
import dev.sauloaraujo.d5.framework.aplicacao.impl.Consulta;

/**
 * Pesquisa de relatórios pela sala, por parte do nome ou do e-mail do monitor e pela situação
 * (RN002). O leitor e se ele lê todas as salas são preenchidos pelo serviço de aplicação com quem
 * está logado; o que vier do pedido é ignorado.
 */
public final class RelatorioMonitoriaConsulta extends Consulta<RelatorioMonitoriaOrdenacao> {
	private final Optional<Long> sala;
	private final Optional<String> monitor;
	private final Optional<SituacaoRelatorio> situacao;
	private final Optional<String> leitor;
	private final Optional<Boolean> todasAsSalas;

	public RelatorioMonitoriaConsulta(Optional<RelatorioMonitoriaOrdenacao> ordenacao, Optional<Boolean> descendente,
			Optional<Integer> indicePagina, Optional<Integer> tamanhoPagina, Optional<Long> sala,
			Optional<String> monitor, Optional<SituacaoRelatorio> situacao, Optional<String> leitor,
			Optional<Boolean> todasAsSalas) {
		super(ordenacao, descendente, indicePagina, tamanhoPagina);
		this.sala = Objects.requireNonNull(sala);
		this.monitor = Objects.requireNonNull(monitor).map(String::strip).filter(texto -> !texto.isEmpty());
		this.situacao = Objects.requireNonNull(situacao);
		this.leitor = Objects.requireNonNull(leitor);
		this.todasAsSalas = Objects.requireNonNull(todasAsSalas);
	}

	RelatorioMonitoriaConsulta comLeitor(String novoLeitor, boolean novasTodasAsSalas) {
		return new RelatorioMonitoriaConsulta(getOrdenacao(), Optional.of(isDescendente()),
				Optional.of(getIndicePagina()), Optional.of(getTamanhoPagina()), sala, monitor, situacao,
				Optional.of(novoLeitor), Optional.of(novasTodasAsSalas));
	}

	public Optional<Long> getSala() {
		return sala;
	}

	public Optional<String> getMonitor() {
		return monitor;
	}

	public Optional<SituacaoRelatorio> getSituacao() {
		return situacao;
	}

	public Optional<String> getLeitor() {
		return leitor;
	}

	public Optional<Boolean> getTodasAsSalas() {
		return todasAsSalas;
	}
}
