package br.com.ajudanois.ajudanois.infraestrutura.evento;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import br.com.ajudanois.ajudanois.dominio.evento.IEventoDominio;
import br.com.ajudanois.ajudanois.dominio.evento.IOuvinteEvento;

/** O publicador entrega cada evento só aos ouvintes do tipo dele (padrão Observer). */
class PublicadorEventosTest {
	private record ComunicadoPublicado(String titulo) implements IEventoDominio {
	}

	private record MensagemRecebida(String texto) implements IEventoDominio {
	}

	private static final class Ouvinte<E extends IEventoDominio> implements IOuvinteEvento<E> {
		private final Class<E> tipo;
		private final List<E> recebidos = new ArrayList<>();

		Ouvinte(Class<E> tipo) {
			this.tipo = tipo;
		}

		@Override
		public Class<E> getTipoEvento() {
			return tipo;
		}

		@Override
		public void receber(E evento) {
			recebidos.add(evento);
		}
	}

	@Test
	void entregaOEventoAosOuvintesDoTipoDele() {
		var deComunicado = new Ouvinte<>(ComunicadoPublicado.class);
		var deMensagem = new Ouvinte<>(MensagemRecebida.class);
		var deTodos = new Ouvinte<>(IEventoDominio.class);
		var publicador = new PublicadorEventos(List.of(deComunicado, deMensagem, deTodos));

		var comunicado = new ComunicadoPublicado("Prova adiada");
		publicador.publicar(comunicado);

		assertEquals(List.of(comunicado), deComunicado.recebidos);
		assertEquals(List.of(), deMensagem.recebidos);
		assertEquals(List.of(comunicado), deTodos.recebidos);
	}

	@Test
	void registraEDesregistraOuvintesEmTempoDeExecucao() {
		var publicador = new PublicadorEventos();
		var ouvinte = new Ouvinte<>(ComunicadoPublicado.class);

		var primeiro = new ComunicadoPublicado("Aviso 1");
		publicador.publicar(primeiro);
		assertEquals(List.of(), ouvinte.recebidos);

		publicador.registrar(ouvinte);
		var segundo = new ComunicadoPublicado("Aviso 2");
		publicador.publicar(segundo);
		assertEquals(List.of(segundo), ouvinte.recebidos);

		publicador.desregistrar(ouvinte);
		publicador.publicar(new ComunicadoPublicado("Aviso 3"));
		assertEquals(List.of(segundo), ouvinte.recebidos);
	}
}
