package br.com.ajudanois.ajudanois.infraestrutura.sala.relatoriomonitoria;

import java.util.List;
import java.util.Objects;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import br.com.ajudanois.ajudanois.aplicacao.sala.relatoriomonitoria.RelatorioMonitoriaConsulta;
import br.com.ajudanois.ajudanois.aplicacao.sala.relatoriomonitoria.RelatorioMonitoriaOrdenacao;
import br.com.ajudanois.ajudanois.aplicacao.sala.relatoriomonitoria.RelatorioMonitoriaProjecao;
import br.com.ajudanois.ajudanois.aplicacao.sala.relatoriomonitoria.SalaDoMonitor;
import br.com.ajudanois.ajudanois.aplicacao.sala.relatoriomonitoria.spi.IRelatorioMonitoriaAplicacaoRepositorio;
import br.com.ajudanois.ajudanois.dominio.sala.relatoriomonitoria.SituacaoRelatorio;
import dev.sauloaraujo.d5.framework.infraestrutura.AgregadoAplicacaoRepositorioAbstrato;

public class RelatorioMonitoriaAplicacaoRepositorio extends
		AgregadoAplicacaoRepositorioAbstrato<RelatorioMonitoriaProjecao, RelatorioMonitoriaOrdenacao, RelatorioMonitoriaConsulta>
		implements IRelatorioMonitoriaAplicacaoRepositorio {
	private final IRelatorioMonitoriaRepositorioJpa repositorioJpa;

	public RelatorioMonitoriaAplicacaoRepositorio(IRelatorioMonitoriaRepositorioJpa repositorioJpa) {
		this.repositorioJpa = Objects.requireNonNull(repositorioJpa);
	}

	/** Sem leitor, ninguém vê nada: o serviço de aplicação sempre o preenche. */
	@Override
	protected Page<RelatorioMonitoriaProjecao> pesquisar(RelatorioMonitoriaConsulta consulta, Pageable pageable) {
		Objects.requireNonNull(consulta);
		Objects.requireNonNull(pageable);
		var leitor = consulta.getLeitor().orElse("");
		return repositorioJpa.pesquisar(consulta.getSala().orElse(null), paraLike(consulta.getMonitor()),
				consulta.getSituacao().orElse(null), leitor, consulta.getTodasAsSalas().orElse(false),
				SituacaoRelatorio.RASCUNHO, pageable);
	}

	@Override
	protected String paraPropriedadeOrdenacao(RelatorioMonitoriaOrdenacao ordenacao) {
		Objects.requireNonNull(ordenacao);
		return switch (ordenacao) {
		case IDENTIFICADOR -> "identificador";
		case FIM_PERIODO -> "fim";
		case ENVIO -> "enviadoEm";
		};
	}

	@Override
	public List<SalaDoMonitor> salasAtivasDoMonitor(String monitor) {
		Objects.requireNonNull(monitor);
		return repositorioJpa.salasAtivasDoMonitor(monitor);
	}

	@Override
	public String nome(String email) {
		Objects.requireNonNull(email);
		return repositorioJpa.nomeDoUsuario(email).orElse(email);
	}
}
