package br.com.ajudanois.ajudanois.ui.backend.sala.avaliacao;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import br.com.ajudanois.ajudanois.aplicacao.administrativo.sala.spi.ISalaAplicacaoRepositorio;
import br.com.ajudanois.ajudanois.aplicacao.sala.avaliacao.AvaliacaoAplicacaoServico;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.spi.ISalaRepositorio;
import br.com.ajudanois.ajudanois.dominio.sala.avaliacaoavulsa.AvaliacaoAvulsaServico;
import br.com.ajudanois.ajudanois.dominio.sala.avaliacaopostada.AvaliacaoPostadaServico;
import br.com.ajudanois.ajudanois.dominio.sala.avaliacaopostada.spi.IAvaliacaoPostadaRepositorio;
import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;

/**
 * F13: registra o serviço de aplicação que junta as avaliações avulsas e as postadas (o D5 só
 * registra os serviços de um agregado). O monitor da sala de exemplo vem da F02.
 */
@Configuration
public class AvaliacaoConfiguracao {
	@Bean
	AvaliacaoAplicacaoServico avaliacaoAplicacaoServico(AvaliacaoAvulsaServico avulsaServico,
			AvaliacaoPostadaServico postadaServico, IAvaliacaoPostadaRepositorio postadaRepositorio,
			ISalaRepositorio salaRepositorio, ISalaAplicacaoRepositorio salaAplicacaoRepositorio,
			ISegurancaServico segurancaServico) {
		return new AvaliacaoAplicacaoServico(avulsaServico, postadaServico, postadaRepositorio, salaRepositorio,
				salaAplicacaoRepositorio, segurancaServico);
	}
}
