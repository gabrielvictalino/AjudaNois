package br.com.ajudanois.ajudanois.ui.backend.administrativo.sala;

import java.util.Objects;

import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.Scheduled;

import br.com.ajudanois.ajudanois.dominio.administrativo.sala.SalaServico;

/**
 * Ao iniciar e diariamente: apaga de vez as salas excluídas há mais de 30 dias (RN012).
 */
@Configuration
public class SalaConfiguracao {
	private final SalaServico servico;

	public SalaConfiguracao(SalaServico servico) {
		this.servico = Objects.requireNonNull(servico);
	}

	@Bean
	ApplicationRunner apagarSalasExcluidasVencidas() {
		return argumentos -> servico.apagarExcluidasVencidas();
	}

	@Scheduled(cron = "0 0 3 * * *")
	public void apagarExcluidasDiariamente() {
		servico.apagarExcluidasVencidas();
	}
}
