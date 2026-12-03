package br.com.ajudanois.ajudanois.infraestrutura.comunicacao.notificacao;

import java.util.List;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import br.com.ajudanois.ajudanois.dominio.administrativo.usuario.spi.IUsuarioRepositorio;
import br.com.ajudanois.ajudanois.dominio.comunicacao.notificacao.AceiteNotificacaoServico;
import br.com.ajudanois.ajudanois.dominio.comunicacao.notificacao.NotificadorEmailComNovaTentativa;
import br.com.ajudanois.ajudanois.dominio.comunicacao.notificacao.NotificadorEmailComRegistro;
import br.com.ajudanois.ajudanois.dominio.comunicacao.notificacao.OuvinteEventoEmail;
import br.com.ajudanois.ajudanois.dominio.comunicacao.notificacao.spi.IAceiteNotificacaoRepositorio;
import br.com.ajudanois.ajudanois.dominio.comunicacao.notificacao.spi.INotificacaoRepositorio;
import br.com.ajudanois.ajudanois.dominio.comunicacao.notificacao.spi.INotificadorEmail;
import br.com.ajudanois.ajudanois.dominio.evento.IOuvinteEvento;
import br.com.ajudanois.ajudanois.dominio.evento.IPublicadorEventos;
import br.com.ajudanois.ajudanois.infraestrutura.evento.PublicadorEventos;
import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;

/**
 * Monta as peças do EX01 que o D5 não registra sozinho: o publicador de eventos (Observer), com
 * todos os ouvintes do contexto, e o notificador de e-mail (Decorator), com o registro em log por
 * fora, as novas tentativas no meio e o envio simulado para a caixa de saída por dentro.
 */
@Configuration
public class NotificacaoConfiguracao {
	/** Quantas vezes o envio é tentado antes de desistir. */
	static final int TENTATIVAS_ENVIO = 3;

	@Bean
	IPublicadorEventos publicadorEventos(List<IOuvinteEvento<?>> ouvintes) {
		return new PublicadorEventos(ouvintes);
	}

	@Bean
	INotificadorEmail notificadorEmail(INotificacaoRepositorio caixaSaida) {
		return new NotificadorEmailComRegistro(
				new NotificadorEmailComNovaTentativa(new NotificadorEmailCaixaSaida(caixaSaida), TENTATIVAS_ENVIO));
	}

	@Bean
	OuvinteEventoEmail ouvinteEventoEmail(INotificadorEmail notificador, IAceiteNotificacaoRepositorio aceites,
			IUsuarioRepositorio usuarios) {
		return new OuvinteEventoEmail(notificador, aceites, usuarios);
	}

	@Bean
	IAceiteNotificacaoRepositorio aceiteNotificacaoRepositorio(IAceiteNotificacaoRepositorioJpa repositorioJpa) {
		return new AceiteNotificacaoRepositorio(repositorioJpa);
	}

	@Bean
	AceiteNotificacaoServico aceiteNotificacaoServico(ISegurancaServico segurancaServico,
			IAceiteNotificacaoRepositorio repositorio) {
		return new AceiteNotificacaoServico(segurancaServico, repositorio);
	}
}
