package br.com.ajudanois.ajudanois.infraestrutura.comunicacao.notificacao;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Objects;

import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import br.com.ajudanois.ajudanois.dominio.comunicacao.notificacao.Notificacao;
import br.com.ajudanois.ajudanois.dominio.comunicacao.notificacao.spi.INotificadorEmail;

/**
 * Manda o e-mail pela API do Brevo, por HTTPS. Serve onde as portas de SMTP são bloqueadas, como no
 * plano grátis do Render. Tenta até {@value #TENTATIVAS} vezes, registra o resultado no log e grava o
 * e-mail no histórico de envios. O remetente precisa estar validado na conta do Brevo.
 */
public class NotificadorEmailBrevo implements INotificadorEmail {
	/** Quantas vezes o envio é tentado antes de desistir. */
	static final int TENTATIVAS = 3;

	/** Endereço da API de envio do Brevo. */
	public static final URI API = URI.create("https://api.brevo.com/v3/smtp/email");

	private static final Logger LOG = LoggerFactory.getLogger(NotificadorEmailBrevo.class);

	private final NotificadorEmailHistorico historico;
	private final HttpClient cliente;
	private final URI api;
	private final String chave;
	private final String remetente;
	private final String enderecoSite;

	public NotificadorEmailBrevo(NotificadorEmailHistorico historico, HttpClient cliente, URI api, String chave,
			String remetente, String enderecoSite) {
		this.historico = Objects.requireNonNull(historico);
		this.cliente = Objects.requireNonNull(cliente);
		this.api = Objects.requireNonNull(api);
		this.chave = Objects.requireNonNull(chave).strip();
		this.remetente = Objects.requireNonNull(remetente).strip();
		this.enderecoSite = Objects.requireNonNull(enderecoSite).replaceAll("/+$", "");
	}

	/** O texto entre aspas, pronto para entrar no JSON. */
	static String json(String texto) {
		var resultado = new StringBuilder("\"");
		for (var caractere : texto.toCharArray()) {
			switch (caractere) {
			case '"' -> resultado.append("\\\"");
			case '\\' -> resultado.append("\\\\");
			case '\n' -> resultado.append("\\n");
			case '\r' -> resultado.append("\\r");
			case '\t' -> resultado.append("\\t");
			default -> {
				if (caractere < 0x20) {
					resultado.append(String.format("\\%s%04x", "u", (int) caractere));
				} else {
					resultado.append(caractere);
				}
			}
			}
		}
		return resultado.append('"').toString();
	}

	String corpo(Notificacao notificacao) {
		var texto = notificacao.getTexto() + "\n\nAcesse: " + enderecoSite + notificacao.getLink();
		return "{\"sender\":{\"name\":\"AjudaNois\",\"email\":" + json(remetente) + "},\"to\":[{\"email\":"
				+ json(notificacao.getDestinatario().toString()) + "}],\"subject\":" + json(notificacao.getAssunto())
				+ ",\"textContent\":" + json(texto) + "}";
	}

	@Override
	public void enviar(Notificacao notificacao) {
		Objects.requireNonNull(notificacao);
		var destinatario = notificacao.getDestinatario().toString();
		var requisicao = HttpRequest.newBuilder(api).timeout(Duration.ofSeconds(15))
				.header("api-key", chave).header("accept", "application/json")
				.header("content-type", "application/json")
				.POST(HttpRequest.BodyPublishers.ofString(corpo(notificacao))).build();
		@Nullable String ultimaFalha = null;
		for (var tentativa = 1; tentativa <= TENTATIVAS; tentativa++) {
			try {
				var resposta = cliente.send(requisicao, HttpResponse.BodyHandlers.ofString());
				if (resposta.statusCode() / 100 == 2) {
					LOG.info("E-mail enviado para {}: {}", destinatario, notificacao.getAssunto());
					historico.enviar(notificacao);
					return;
				}
				ultimaFalha = "o Brevo respondeu " + resposta.statusCode() + ": " + resposta.body();
			} catch (IOException falha) {
				ultimaFalha = falha.toString();
			} catch (InterruptedException falha) {
				Thread.currentThread().interrupt();
				ultimaFalha = falha.toString();
				break;
			}
		}
		LOG.warn("Falha ao enviar e-mail para {}: {} ({})", destinatario, notificacao.getAssunto(), ultimaFalha);
		throw new IllegalStateException("Não foi possível enviar o e-mail para " + destinatario + ": " + ultimaFalha);
	}
}
