package br.com.ajudanois.ajudanois.ui.backend.sala.relatoriomonitoria;

import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import br.com.ajudanois.ajudanois.dominio.Email;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.SalaIdentificador;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.SalaServico;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.SituacaoSala;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.spi.ISalaRepositorio;

/**
 * Provisório, até a F02 alocar os monitores: depois que a aplicação inicia (e a F04 cria a sala de
 * exemplo), aloca Bruno como monitor da sala 1 "Algoritmos · Turma A", se ela está ativa e ainda
 * não tem monitores. Usa a alocação que a F04 já oferece para a F02.
 */
@Configuration
public class RelatorioMonitoriaConfiguracao {
	private static final SalaIdentificador SALA_EXEMPLO = new SalaIdentificador("1");
	private static final Email MONITOR_EXEMPLO = new Email("bruno@aluno.edu");

	@Bean
	ApplicationListener<ApplicationReadyEvent> alocarMonitorDeExemplo(SalaServico salaServico,
			ISalaRepositorio salaRepositorio) {
		return evento -> {
			if (!salaRepositorio.existePorIdentificador(SALA_EXEMPLO)) {
				return;
			}
			var sala = salaRepositorio.buscarPorIdentificador(SALA_EXEMPLO);
			if (sala.getSituacao() == SituacaoSala.ATIVA && sala.getMonitores().isEmpty()
					&& sala.getMaximoMonitores() > 0) {
				salaServico.alocarMonitor(SALA_EXEMPLO, MONITOR_EXEMPLO);
			}
		};
	}
}
