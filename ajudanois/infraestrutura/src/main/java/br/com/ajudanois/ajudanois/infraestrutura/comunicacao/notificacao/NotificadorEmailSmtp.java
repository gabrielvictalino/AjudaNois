package br.com.ajudanois.ajudanois.infraestrutura.comunicacao.notificacao;

import java.util.Map;
import java.util.Objects;

import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;

import br.com.ajudanois.ajudanois.dominio.comunicacao.notificacao.Notificacao;
import br.com.ajudanois.ajudanois.dominio.comunicacao.notificacao.spi.INotificadorEmail;

/**
 * Manda o e-mail de verdade pelo servidor SMTP, tentando até {@value #TENTATIVAS} vezes, registra o
 * resultado no log e grava o e-mail no histórico de envios. Só é usado quando o servidor de e-mail
 * está configurado (ver {@link NotificacaoConfiguracao}). Um destinatário pode ter outro endereço de
 * entrega: os e-mails de coord@email.com, que não existe, vão para a caixa real de quem coordena.
 */
public class NotificadorEmailSmtp implements INotificadorEmail {
	/** Quantas vezes o envio é tentado antes de desistir. */
	static final int TENTATIVAS = 3;

	private static final Logger LOG = LoggerFactory.getLogger(NotificadorEmailSmtp.class);

	private final NotificadorEmailHistorico historico;
	private final JavaMailSender servidor;
	private final String remetente;
	private final String enderecoSite;
	private final Map<String, String> entregaEm;

	public NotificadorEmailSmtp(NotificadorEmailHistorico historico, JavaMailSender servidor, String remetente,
			String enderecoSite, Map<String, String> entregaEm) {
		this.historico = Objects.requireNonNull(historico);
		this.servidor = Objects.requireNonNull(servidor);
		this.remetente = Objects.requireNonNull(remetente);
		this.enderecoSite = Objects.requireNonNull(enderecoSite).replaceAll("/+$", "");
		this.entregaEm = Map.copyOf(entregaEm);
	}

	@Override
	public void enviar(Notificacao notificacao) {
		Objects.requireNonNull(notificacao);
		var mensagem = new SimpleMailMessage();
		mensagem.setFrom("AjudaNois <" + remetente + ">");
		var destinatario = notificacao.getDestinatario().toString();
		mensagem.setTo(entregaEm.getOrDefault(destinatario, destinatario));
		mensagem.setSubject(notificacao.getAssunto());
		mensagem.setText(notificacao.getTexto() + "\n\nAcesse: " + enderecoSite + notificacao.getLink());
		@Nullable RuntimeException ultimaFalha = null;
		for (var tentativa = 1; tentativa <= TENTATIVAS; tentativa++) {
			try {
				servidor.send(mensagem);
				LOG.info("E-mail enviado para {}: {}", destinatario, notificacao.getAssunto());
				historico.enviar(notificacao);
				return;
			} catch (RuntimeException falha) {
				ultimaFalha = falha;
			}
		}
		LOG.warn("Falha ao enviar e-mail para {}: {}", destinatario, notificacao.getAssunto(), ultimaFalha);
		throw Objects.requireNonNull(ultimaFalha);
	}
}
