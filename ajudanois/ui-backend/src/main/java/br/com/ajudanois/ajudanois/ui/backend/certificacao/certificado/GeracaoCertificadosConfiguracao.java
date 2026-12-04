package br.com.ajudanois.ajudanois.ui.backend.certificacao.certificado;

import java.time.LocalDate;

import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;

import br.com.ajudanois.ajudanois.dominio.certificacao.certificado.CertificadoServico;
import br.com.ajudanois.ajudanois.dominio.certificacao.configuracaohoras.ConfiguracaoHoras;
import br.com.ajudanois.ajudanois.dominio.certificacao.configuracaohoras.spi.IConfiguracaoHorasRepositorio;

/**
 * F08: a geração automática dos certificados no último dia do semestre (RN006). A configuração de
 * horas nasce com 10 horas e limite 2 (RN003).
 */
@Configuration
@EnableScheduling
public class GeracaoCertificadosConfiguracao {
	private final CertificadoServico servico;
	private final IConfiguracaoHorasRepositorio configuracaoRepositorio;

	public GeracaoCertificadosConfiguracao(CertificadoServico servico,
			IConfiguracaoHorasRepositorio configuracaoRepositorio) {
		this.servico = servico;
		this.configuracaoRepositorio = configuracaoRepositorio;
	}

	/** RN006: às 23h de 31 de julho e de 31 de dezembro. */
	@Scheduled(cron = "0 0 23 31 7,12 *")
	public void gerarNoFimDoSemestre() {
		servico.gerarAutomaticamente(LocalDate.now());
	}

	@EventListener(ApplicationReadyEvent.class)
	public void carregarConfiguracaoPadrao() {
		if (configuracaoRepositorio.atual().isEmpty()) {
			configuracaoRepositorio.incluir(ConfiguracaoHoras.padrao());
		}
	}
}
