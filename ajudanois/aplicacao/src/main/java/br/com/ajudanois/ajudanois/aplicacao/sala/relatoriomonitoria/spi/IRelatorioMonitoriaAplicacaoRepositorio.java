package br.com.ajudanois.ajudanois.aplicacao.sala.relatoriomonitoria.spi;

import java.util.List;

import br.com.ajudanois.ajudanois.aplicacao.sala.relatoriomonitoria.RelatorioMonitoriaConsulta;
import br.com.ajudanois.ajudanois.aplicacao.sala.relatoriomonitoria.RelatorioMonitoriaProjecao;
import br.com.ajudanois.ajudanois.aplicacao.sala.relatoriomonitoria.SalaDoMonitor;
import dev.sauloaraujo.d5.framework.aplicacao.spi.IAgregadoAplicacaoRepositorio;

public interface IRelatorioMonitoriaAplicacaoRepositorio
		extends IAgregadoAplicacaoRepositorio<RelatorioMonitoriaProjecao, RelatorioMonitoriaConsulta> {
	/** Salas ativas em que a pessoa é monitora, em ordem de nome (RN001 e RN009). */
	List<SalaDoMonitor> salasAtivasDoMonitor(String monitor);

	/** Nome cadastrado do usuário (F09) ou, sem nome, o próprio e-mail. */
	String nome(String email);
}
