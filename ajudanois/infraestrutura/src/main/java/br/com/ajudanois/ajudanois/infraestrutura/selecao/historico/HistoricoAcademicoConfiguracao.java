package br.com.ajudanois.ajudanois.infraestrutura.selecao.historico;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import br.com.ajudanois.ajudanois.dominio.selecao.historico.spi.ILeitorPdf;

/**
 * Liga a leitura do PDF do histórico (F03) à implementação com o Apache PDFBox. Fica na
 * infraestrutura porque o registro automático do D5 só cobre repositórios e serviços.
 */
@Configuration
public class HistoricoAcademicoConfiguracao {
	@Bean
	ILeitorPdf leitorPdfHistorico() {
		return new LeitorPdfBox();
	}
}
