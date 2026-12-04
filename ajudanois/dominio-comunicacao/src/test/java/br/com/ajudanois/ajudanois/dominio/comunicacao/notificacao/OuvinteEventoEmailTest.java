package br.com.ajudanois.ajudanois.dominio.comunicacao.notificacao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import br.com.ajudanois.ajudanois.dominio.Email;
import br.com.ajudanois.ajudanois.dominio.comunicacao.notificacao.spi.INotificadorEmail;
import br.com.ajudanois.ajudanois.dominio.evento.IEventoComEmail;

/** O ouvinte de e-mail monta um e-mail para cada destinatário do evento. */
class OuvinteEventoEmailTest {
	private static final Email ANA = new Email("ana@aluno.edu");
	private static final Email BRUNO = new Email("bruno@aluno.edu");

	private record Evento(List<Email> getDestinatarios) implements IEventoComEmail {
		@Override
		public String getAssunto() {
			return "Certificado de monitoria disponível";
		}

		@Override
		public String getTexto() {
			return "Seu certificado foi aprovado.";
		}

		@Override
		public String getLink() {
			return "/certificacao/certificado/3/visualizacao";
		}
	}

	@Test
	void enviaUmEmailParaCadaDestinatario() {
		var enviados = new ArrayList<Notificacao>();
		new OuvinteEventoEmail(enviados::add).receber(new Evento(List.of(ANA, BRUNO)));

		assertEquals(List.of(ANA, BRUNO), enviados.stream().map(Notificacao::getDestinatario).toList());
		var email = enviados.getFirst();
		assertEquals("Certificado de monitoria disponível", email.getAssunto());
		assertEquals("/certificacao/certificado/3/visualizacao", email.getLink());
	}

	@Test
	void falhaNoEnvioNaoInterrompeOsOutrosDestinatarios() {
		var notificador = mock(INotificadorEmail.class);
		doThrow(new IllegalStateException("fora do ar")).when(notificador).enviar(any());

		new OuvinteEventoEmail(notificador).receber(new Evento(List.of(ANA, BRUNO)));

		verify(notificador, times(2)).enviar(any());
	}
}
