package br.com.ajudanois.ajudanois.dominio.sala.relatoriomonitoria.spi;

import br.com.ajudanois.ajudanois.dominio.Email;
import br.com.ajudanois.ajudanois.dominio.sala.relatoriomonitoria.RelatorioMonitoria;
import br.com.ajudanois.ajudanois.dominio.sala.relatoriomonitoria.RelatorioMonitoriaIdentificador;
import dev.sauloaraujo.d5.framework.dominio.spi.IAgregadoRepositorio;

public interface IRelatorioMonitoriaRepositorio
		extends IAgregadoRepositorio<RelatorioMonitoriaIdentificador, RelatorioMonitoria> {
	/** RN009: quem já escreveu relatórios continua lendo-os, mesmo sem ser mais monitor. */
	boolean existePorMonitor(Email monitor);

	/** RN001 e RN009: se a pessoa é monitora de alguma sala ativa (F04), e pode escrever relatórios. */
	boolean existeSalaAtivaComMonitor(Email monitor);
}
