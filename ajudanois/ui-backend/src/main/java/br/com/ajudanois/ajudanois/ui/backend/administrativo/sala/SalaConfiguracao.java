package br.com.ajudanois.ajudanois.ui.backend.administrativo.sala;

import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import br.com.ajudanois.ajudanois.dominio.administrativo.sala.SalaServico;

/** Ao iniciar: apaga de vez as salas excluídas há mais de 30 dias (RN012). */
@Configuration
public class SalaConfiguracao {
	@Bean
	ApplicationRunner apagarSalasExcluidasVencidas(SalaServico servico) {
		return argumentos -> servico.apagarExcluidasVencidas();
	}
}
