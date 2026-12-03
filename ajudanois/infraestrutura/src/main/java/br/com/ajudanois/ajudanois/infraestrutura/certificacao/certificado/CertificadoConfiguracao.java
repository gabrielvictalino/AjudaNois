package br.com.ajudanois.ajudanois.infraestrutura.certificacao.certificado;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import br.com.ajudanois.ajudanois.dominio.certificacao.certificado.ModeloPdfCertificado;
import br.com.ajudanois.ajudanois.dominio.certificacao.certificado.spi.IMonitorias;

/**
 * Liga as monitorias (F02 e F04) e o PDF do certificado (F08) às implementações. Fica na
 * infraestrutura porque o registro automático do D5 só cobre repositórios e serviços.
 */
@Configuration
public class CertificadoConfiguracao {
	@Bean
	IMonitorias monitorias(ICertificadoRepositorioJpa repositorioJpa) {
		return new Monitorias(repositorioJpa);
	}

	@Bean
	ModeloPdfCertificado<?> modeloPdfCertificado() {
		return new PdfCertificadoPdfBox();
	}
}
