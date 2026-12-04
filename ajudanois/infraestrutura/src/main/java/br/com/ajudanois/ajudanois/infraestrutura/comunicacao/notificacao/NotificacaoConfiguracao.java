package br.com.ajudanois.ajudanois.infraestrutura.comunicacao.notificacao;

import java.util.List;
import java.util.Map;
import java.util.Properties;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.mail.javamail.JavaMailSenderImpl;

import br.com.ajudanois.ajudanois.dominio.administrativo.usuario.UsuarioServico;
import br.com.ajudanois.ajudanois.dominio.comunicacao.notificacao.NotificadorEmailComNovaTentativa;
import br.com.ajudanois.ajudanois.dominio.comunicacao.notificacao.NotificadorEmailComRegistro;
import br.com.ajudanois.ajudanois.dominio.comunicacao.notificacao.OuvinteEventoEmail;
import br.com.ajudanois.ajudanois.dominio.comunicacao.notificacao.spi.INotificacaoRepositorio;
import br.com.ajudanois.ajudanois.dominio.comunicacao.notificacao.spi.INotificadorEmail;
import br.com.ajudanois.ajudanois.dominio.evento.IOuvinteEvento;
import br.com.ajudanois.ajudanois.dominio.evento.IPublicadorEventos;
import br.com.ajudanois.ajudanois.infraestrutura.evento.PublicadorEventos;

/**
 * Monta as peças dos avisos por e-mail (F02, F08 e F09) que o D5 não registra sozinho: o publicador de eventos (Observer), com
 * todos os ouvintes do contexto, e o notificador de e-mail (Decorator), com o registro em log por
 * fora, as novas tentativas no meio, o envio pelo SMTP (quando configurado) e o histórico de envios por
 * dentro.
 *
 * <p>O envio real fica ligado quando as variáveis de ambiente {@code AJUDANOIS_EMAIL_USUARIO} e
 * {@code AJUDANOIS_EMAIL_SENHA} estão definidas: o usuário é o endereço que envia, e a senha, a
 * senha de app da conta (no Gmail, criada em myaccount.google.com/apppasswords). O servidor padrão
 * é o do Gmail; {@code AJUDANOIS_EMAIL_SERVIDOR} e {@code AJUDANOIS_EMAIL_PORTA} trocam o servidor, e
 * {@code AJUDANOIS_SITE}, o endereço do site usado nos links, e {@code AJUDANOIS_COORDENADOR}, a
 * caixa real que recebe os e-mails do coordenador inicial (coord@email.com). Sem elas, nenhum e-mail sai: o envio fica só no
 * histórico de envios e o log avisa.
 */
@Configuration
public class NotificacaoConfiguracao {
	/** Quantas vezes o envio é tentado antes de desistir. */
	static final int TENTATIVAS_ENVIO = 3;

	private static final Logger LOG = LoggerFactory.getLogger(NotificacaoConfiguracao.class);

	@Bean
	IPublicadorEventos publicadorEventos(List<IOuvinteEvento<?>> ouvintes) {
		return new PublicadorEventos(ouvintes);
	}

	@Bean
	INotificadorEmail notificadorEmail(INotificacaoRepositorio historico,
			@Value("${AJUDANOIS_EMAIL_USUARIO:}") String usuario, @Value("${AJUDANOIS_EMAIL_SENHA:}") String senha,
			@Value("${AJUDANOIS_EMAIL_SERVIDOR:smtp.gmail.com}") String servidor,
			@Value("${AJUDANOIS_EMAIL_PORTA:587}") int porta,
			@Value("${AJUDANOIS_SITE:http://localhost:4200}") String site,
			@Value("${AJUDANOIS_COORDENADOR:}") String coordenador) {
		INotificadorEmail envio = new NotificadorEmailHistorico(historico);
		if (!usuario.isBlank() && !senha.isBlank()) {
			// coord@email.com não existe: os e-mails dele vão para AJUDANOIS_COORDENADOR.
			var entregaEm = coordenador.isBlank() ? Map.<String, String>of()
					: Map.of(UsuarioServico.COORDENADOR_INICIAL.toString(), coordenador.trim());
			envio = new NotificadorEmailSmtp(envio, servidorSmtp(servidor, porta, usuario, senha), usuario, site,
					entregaEm);
		} else {
			LOG.warn("AJUDANOIS_EMAIL_USUARIO e AJUDANOIS_EMAIL_SENHA não foram definidas: nenhum e-mail vai sair.");
		}
		return new NotificadorEmailComRegistro(new NotificadorEmailComNovaTentativa(envio, TENTATIVAS_ENVIO));
	}

	private static JavaMailSenderImpl servidorSmtp(String servidor, int porta, String usuario, String senha) {
		var smtp = new JavaMailSenderImpl();
		smtp.setHost(servidor);
		smtp.setPort(porta);
		smtp.setUsername(usuario);
		smtp.setPassword(senha.replace(" ", ""));
		smtp.setDefaultEncoding("UTF-8");
		var propriedades = new Properties();
		propriedades.put("mail.smtp.auth", "true");
		propriedades.put("mail.smtp.starttls.enable", "true");
		propriedades.put("mail.smtp.connectiontimeout", "10000");
		propriedades.put("mail.smtp.timeout", "10000");
		smtp.setJavaMailProperties(propriedades);
		return smtp;
	}

	@Bean
	OuvinteEventoEmail ouvinteEventoEmail(INotificadorEmail notificador) {
		return new OuvinteEventoEmail(notificador);
	}
}
