package br.com.ajudanois.ajudanois.ui.backend.sala.tipopostagem;

import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;

import br.com.ajudanois.ajudanois.dominio.sala.tipopostagem.TipoPostagemServico;

/** Cadastra os tipos de postagem do sistema que faltarem ao iniciar a aplicação (RN005). */
@Configuration
public class TipoPostagemConfiguracao {
	@Bean
	@Order(0)
	ApplicationRunner criarTiposDePostagemDoSistema(TipoPostagemServico servico) {
		return argumentos -> servico.criarTiposDoSistema();
	}
}
