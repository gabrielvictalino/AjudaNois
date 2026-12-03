package br.com.ajudanois.ajudanois.dominio.certificacao.assinatura.spi;

import java.util.Optional;

import br.com.ajudanois.ajudanois.dominio.certificacao.assinatura.Assinatura;
import br.com.ajudanois.ajudanois.dominio.certificacao.assinatura.AssinaturaIdentificador;
import dev.sauloaraujo.d5.framework.dominio.spi.IAgregadoRepositorio;

public interface IAssinaturaRepositorio extends IAgregadoRepositorio<AssinaturaIdentificador, Assinatura> {
	/** A assinatura única do sistema (RN001), se já foi cadastrada. */
	Optional<Assinatura> atual();
}
