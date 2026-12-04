package br.com.ajudanois.ajudanois.infraestrutura.comunicacao.notificacao;

import java.util.Map;
import java.util.Objects;

import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;

import br.com.ajudanois.ajudanois.dominio.comunicacao.notificacao.Notificacao;
import br.com.ajudanois.ajudanois.dominio.comunicacao.notificacao.NotificadorEmailDecorador;
import br.com.ajudanois.ajudanois.dominio.comunicacao.notificacao.spi.INotificadorEmail;

/**
 * Decorador (padrão Decorator) que manda o e-mail de verdade pelo servidor SMTP e, depois, repassa
 * a notificação ao notificador decorado, que a grava no histórico de envios. Só entra na pilha quando o
 * servidor de e-mail está configurado (ver {@link NotificacaoConfiguracao}). Um destinatário pode ter
 * outro endereço de entrega: os e-mails de coord@email.com, que não existe, vão para a caixa real
 * de quem coordena.
 */
public class NotificadorEmailSmtp extends NotificadorEmailDecorador {
	private final JavaMailSender servidor;
	private final String remetente;
	private final String enderecoSite;
	private final Map<String, String> entregaEm;

	public NotificadorEmailSmtp(INotificadorEmail decorado, JavaMailSender servidor, String remetente,
			String enderecoSite, Map<String, String> entregaEm) {
		super(decorado);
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
		servidor.send(mensagem);
		super.enviar(notificacao);
	}
}
