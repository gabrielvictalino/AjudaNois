package br.com.ajudanois.ajudanois.infraestrutura.comunicacao.notificacao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.lang.reflect.Proxy;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.http.HttpClient;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.sun.net.httpserver.HttpServer;

import br.com.ajudanois.ajudanois.dominio.Email;
import br.com.ajudanois.ajudanois.dominio.comunicacao.notificacao.Notificacao;
import br.com.ajudanois.ajudanois.dominio.comunicacao.notificacao.spi.INotificacaoRepositorio;

/** O envio pelo Brevo manda o JSON certo com a chave e só grava no histórico o que saiu. */
class NotificadorEmailBrevoTest {
	private HttpServer servidor;
	private final List<String> corpos = new ArrayList<>();
	private final List<String> chaves = new ArrayList<>();
	private final AtomicInteger resposta = new AtomicInteger(201);
	private final List<Notificacao> gravadas = new ArrayList<>();

	@BeforeEach
	void subirServidor() throws IOException {
		servidor = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
		servidor.createContext("/v3/smtp/email", troca -> {
			corpos.add(new String(troca.getRequestBody().readAllBytes(), StandardCharsets.UTF_8));
			chaves.add(troca.getRequestHeaders().getFirst("api-key"));
			troca.sendResponseHeaders(resposta.get(), -1);
			troca.close();
		});
		servidor.start();
	}

	@AfterEach
	void pararServidor() {
		servidor.stop(0);
	}

	private NotificadorEmailBrevo notificador() {
		var repositorio = (INotificacaoRepositorio) Proxy.newProxyInstance(getClass().getClassLoader(),
				new Class<?>[] { INotificacaoRepositorio.class }, (proxy, metodo, argumentos) -> {
					if (metodo.getName().equals("incluir")) {
						gravadas.add((Notificacao) argumentos[0]);
						return argumentos[0];
					}
					throw new UnsupportedOperationException(metodo.getName());
				});
		var api = URI.create("http://127.0.0.1:" + servidor.getAddress().getPort() + "/v3/smtp/email");
		return new NotificadorEmailBrevo(new NotificadorEmailHistorico(repositorio), HttpClient.newHttpClient(), api,
				" chave-teste ", "remetente@exemplo.com", "https://ajudanois.onrender.com/");
	}

	private static Notificacao notificacao() {
		return Notificacao.nova(new Email("aluno@email.com"), "Nota \"publicada\"", "Sua nota saiu.\nConfira.",
				"/atividades/1", LocalDateTime.of(2026, 12, 5, 10, 0));
	}

	@Test
	void mandaOJsonComAChaveEGravaNoHistorico() {
		notificador().enviar(notificacao());

		assertEquals(List.of("chave-teste"), chaves);
		assertEquals("{\"sender\":{\"name\":\"AjudaNois\",\"email\":\"remetente@exemplo.com\"},"
				+ "\"to\":[{\"email\":\"aluno@email.com\"}],\"subject\":\"Nota \\\"publicada\\\"\","
				+ "\"textContent\":\"Sua nota saiu.\\nConfira.\\n\\nAcesse: https://ajudanois.onrender.com/atividades/1\"}",
				corpos.get(0));
		assertEquals(1, gravadas.size());
	}

	@Test
	void recusaDoBrevoTentaDeNovoENaoGrava() {
		resposta.set(401);

		var falha = assertThrows(IllegalStateException.class, () -> notificador().enviar(notificacao()));

		assertEquals(NotificadorEmailBrevo.TENTATIVAS, corpos.size());
		assertTrue(falha.getMessage().contains("401"));
		assertTrue(gravadas.isEmpty());
	}
}
