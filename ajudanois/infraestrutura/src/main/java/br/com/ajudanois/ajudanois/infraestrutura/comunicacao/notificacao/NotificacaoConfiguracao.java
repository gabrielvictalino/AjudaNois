package br.com.ajudanois.ajudanois.infraestrutura.comunicacao.notificacao;

import java.net.http.HttpClient;
import java.time.Duration;
import java.util.List;
import java.util.Properties;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.mail.javamail.JavaMailSenderImpl;

import br.com.ajudanois.ajudanois.dominio.comunicacao.notificacao.OuvinteEventoEmail;
import br.com.ajudanois.ajudanois.dominio.comunicacao.notificacao.spi.INotificacaoRepositorio;
import br.com.ajudanois.ajudanois.dominio.comunicacao.notificacao.spi.INotificadorEmail;
import br.com.ajudanois.ajudanois.dominio.evento.IOuvinteEvento;
import br.com.ajudanois.ajudanois.dominio.evento.IPublicadorEventos;
import br.com.ajudanois.ajudanois.infraestrutura.evento.PublicadorEventos;

/**
 * Monta as peças dos avisos por e-mail (F02, F08 e F09) que o D5 não registra sozinho: o publicador de eventos (Observer), com
 * todos os ouvintes do contexto, e o notificador de e-mail, que manda pelo SMTP (quando configurado)
 * e grava o histórico de envios.
 *
 * <p>Com {@code AJUDANOIS_BREVO_CHAVE} definida, o e-mail sai pela API do Brevo, por HTTPS, com
 * {@code AJUDANOIS_EMAIL_USUARIO} como remetente (validado no Brevo). É o caminho para o Render grátis,
 * que bloqueia as portas de SMTP.
 *
 * <p>Sem a chave, o envio real fica ligado quando as variáveis de ambiente {@code AJUDANOIS_EMAIL_USUARIO} e
 * {@code AJUDANOIS_EMAIL_SENHA} estão definidas: o usuário é o endereço que envia, e a senha, a
 * senha de app da conta (no Gmail, criada em myaccount.google.com/apppasswords). O servidor padrão
 * é o do Gmail; {@code AJUDANOIS_EMAIL_SERVIDOR} e {@code AJUDANOIS_EMAIL_PORTA} trocam o servidor, e
 * {@code AJUDANOIS_SITE}, o endereço do site usado nos links. Sem a chave do Brevo e sem usuário e senha, nenhum e-mail sai: o envio fica só no
 * histórico de envios e o log avisa.
 */
@Configuration
public class NotificacaoConfiguracao {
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
			@Value("${AJUDANOIS_BREVO_CHAVE:}") String chaveBrevo) {
		var envio = new NotificadorEmailHistorico(historico);
		if (!chaveBrevo.isBlank()) {
			if (usuario.isBlank()) {
				LOG.warn("AJUDANOIS_BREVO_CHAVE foi definida sem AJUDANOIS_EMAIL_USUARIO: nenhum e-mail vai sair.");
				return envio;
			}
			var cliente = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();
			return new NotificadorEmailBrevo(envio, cliente, NotificadorEmailBrevo.API, chaveBrevo, usuario, site);
		}
		if (!usuario.isBlank() && !senha.isBlank()) {
			return new NotificadorEmailSmtp(envio, servidorSmtp(servidor, porta, usuario, senha), usuario, site);
		}
		LOG.warn("Nem AJUDANOIS_BREVO_CHAVE nem AJUDANOIS_EMAIL_USUARIO e AJUDANOIS_EMAIL_SENHA foram definidas: nenhum e-mail vai sair.");
		return envio;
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
