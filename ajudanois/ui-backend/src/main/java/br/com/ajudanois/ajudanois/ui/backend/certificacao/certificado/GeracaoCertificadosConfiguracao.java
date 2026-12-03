package br.com.ajudanois.ajudanois.ui.backend.certificacao.certificado;

import java.time.LocalDate;
import java.util.List;

import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;

import br.com.ajudanois.ajudanois.aplicacao.selecao.processoseletivo.spi.IProcessoSeletivoAplicacaoRepositorio;
import br.com.ajudanois.ajudanois.dominio.Email;
import br.com.ajudanois.ajudanois.dominio.certificacao.certificado.Certificado;
import br.com.ajudanois.ajudanois.dominio.certificacao.certificado.CertificadoServico;
import br.com.ajudanois.ajudanois.dominio.certificacao.certificado.EventoCertificado;
import br.com.ajudanois.ajudanois.dominio.certificacao.certificado.Monitoria;
import br.com.ajudanois.ajudanois.dominio.certificacao.certificado.spi.ICertificadoRepositorio;
import br.com.ajudanois.ajudanois.dominio.certificacao.configuracaohoras.ConfiguracaoHoras;
import br.com.ajudanois.ajudanois.dominio.certificacao.configuracaohoras.spi.IConfiguracaoHorasRepositorio;
import br.com.ajudanois.ajudanois.dominio.selecao.historico.Semestre;

/**
 * F08: a geração automática dos certificados no último dia do semestre (RN006) e os dados iniciais.
 * A configuração de horas nasce com 10 horas e limite 2 (RN003). Provisório: como o semestre de
 * exemplo ainda não terminou, o certificado de Bruno, monitor de Algoritmos · Turma A pela F02, é
 * gerado já na carga, para o aval poder ser testado.
 */
@Configuration
@EnableScheduling
public class GeracaoCertificadosConfiguracao {
	private static final String SALA_EXEMPLO = "Algoritmos · Turma A";
	private static final Email MONITOR_EXEMPLO = new Email("bruno@aluno.edu");

	private final CertificadoServico servico;
	private final ICertificadoRepositorio repositorio;
	private final IConfiguracaoHorasRepositorio configuracaoRepositorio;
	private final IProcessoSeletivoAplicacaoRepositorio processoAplicacaoRepositorio;

	public GeracaoCertificadosConfiguracao(CertificadoServico servico, ICertificadoRepositorio repositorio,
			IConfiguracaoHorasRepositorio configuracaoRepositorio,
			IProcessoSeletivoAplicacaoRepositorio processoAplicacaoRepositorio) {
		this.servico = servico;
		this.repositorio = repositorio;
		this.configuracaoRepositorio = configuracaoRepositorio;
		this.processoAplicacaoRepositorio = processoAplicacaoRepositorio;
	}

	/** RN006: às 23h de 31 de julho e de 31 de dezembro. */
	@Scheduled(cron = "0 0 23 31 7,12 *")
	public void gerarNoFimDoSemestre() {
		servico.gerarAutomaticamente(LocalDate.now());
	}

	@EventListener(ApplicationReadyEvent.class)
	public void carregarDadosIniciais() {
		if (configuracaoRepositorio.atual().isEmpty()) {
			configuracaoRepositorio.incluir(ConfiguracaoHoras.padrao());
		}
		if (repositorio.existePorMonitor(MONITOR_EXEMPLO)) {
			return;
		}
		processoAplicacaoRepositorio.salasAtivas().stream().filter(sala -> sala.getNome().equals(SALA_EXEMPLO))
				.findFirst()
				.ifPresent(sala -> repositorio.incluir(Certificado.gerar(
						new Monitoria(MONITOR_EXEMPLO, sala.getMateria(), Semestre.de(LocalDate.now()),
								List.of(sala.getIdentificador().orElseThrow())),
						LocalDate.now().atTime(8, 0), EventoCertificado.SISTEMA)));
	}
}
