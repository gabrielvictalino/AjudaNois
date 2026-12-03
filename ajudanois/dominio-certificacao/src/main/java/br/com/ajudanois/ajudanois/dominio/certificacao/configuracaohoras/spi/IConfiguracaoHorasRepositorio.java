package br.com.ajudanois.ajudanois.dominio.certificacao.configuracaohoras.spi;

import java.util.Optional;

import br.com.ajudanois.ajudanois.dominio.certificacao.configuracaohoras.ConfiguracaoHoras;
import br.com.ajudanois.ajudanois.dominio.certificacao.configuracaohoras.ConfiguracaoHorasIdentificador;
import dev.sauloaraujo.d5.framework.dominio.spi.IAgregadoRepositorio;

public interface IConfiguracaoHorasRepositorio
		extends IAgregadoRepositorio<ConfiguracaoHorasIdentificador, ConfiguracaoHoras> {
	/** A configuração única do sistema (RN003), se já foi criada. */
	Optional<ConfiguracaoHoras> atual();
}
