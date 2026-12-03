package br.com.ajudanois.ajudanois.ui.backend.sala.avaliacao;

import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.event.EventListener;

import br.com.ajudanois.ajudanois.aplicacao.administrativo.sala.spi.ISalaAplicacaoRepositorio;
import br.com.ajudanois.ajudanois.aplicacao.sala.avaliacao.AvaliacaoAplicacaoServico;
import br.com.ajudanois.ajudanois.dominio.Email;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.SalaIdentificador;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.SalaServico;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.SituacaoSala;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.spi.ISalaRepositorio;
import br.com.ajudanois.ajudanois.dominio.sala.avaliacaoavulsa.AvaliacaoAvulsaServico;
import br.com.ajudanois.ajudanois.dominio.sala.avaliacaopostada.AvaliacaoPostadaServico;
import br.com.ajudanois.ajudanois.dominio.sala.avaliacaopostada.spi.IAvaliacaoPostadaRepositorio;
import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;

/**
 * F13: registra o serviço de aplicação que junta as avaliações avulsas e as postadas (o D5 só
 * registra os serviços de um agregado) e, provisoriamente, dá um monitor à sala de exemplo.
 */
@Configuration
public class AvaliacaoConfiguracao {
	private static final SalaIdentificador SALA_EXEMPLO = new SalaIdentificador("1");
	private static final Email MONITOR_EXEMPLO = new Email("bruno@aluno.edu");

	@Bean
	AvaliacaoAplicacaoServico avaliacaoAplicacaoServico(AvaliacaoAvulsaServico avulsaServico,
			AvaliacaoPostadaServico postadaServico, IAvaliacaoPostadaRepositorio postadaRepositorio,
			ISalaRepositorio salaRepositorio, ISalaAplicacaoRepositorio salaAplicacaoRepositorio,
			ISegurancaServico segurancaServico) {
		return new AvaliacaoAplicacaoServico(avulsaServico, postadaServico, postadaRepositorio, salaRepositorio,
				salaAplicacaoRepositorio, segurancaServico);
	}

	/**
	 * Provisório até a F02 alocar monitores: se a sala de exemplo (F04) está ativa e sem monitor, o
	 * aluno bruno@aluno.edu passa a ser monitor dela, para a F13 ter quem avaliar. É a mesma regra da
	 * F12, então as duas convivem.
	 */
	@EventListener(ApplicationReadyEvent.class)
	void alocarMonitorDeExemplo(ApplicationReadyEvent evento) {
		var contexto = evento.getApplicationContext();
		var repositorio = contexto.getBean(ISalaRepositorio.class);
		if (!repositorio.existePorIdentificador(SALA_EXEMPLO)) {
			return;
		}
		var sala = repositorio.buscarPorIdentificador(SALA_EXEMPLO);
		if (sala.getMonitores().isEmpty() && sala.getSituacao() == SituacaoSala.ATIVA
				&& sala.getMaximoMonitores() > 0) {
			contexto.getBean(SalaServico.class).alocarMonitor(SALA_EXEMPLO, MONITOR_EXEMPLO);
		}
	}
}
