package br.com.ajudanois.ajudanois.infraestrutura.evento;

import java.util.List;
import java.util.Objects;

import br.com.ajudanois.ajudanois.dominio.evento.IEventoDominio;
import br.com.ajudanois.ajudanois.dominio.evento.IOuvinteEvento;
import br.com.ajudanois.ajudanois.dominio.evento.IPublicadorEventos;

/**
 * Padrão Observer: guarda os ouvintes registrados e entrega cada evento publicado aos que observam
 * o tipo dele (ou um supertipo). A entrega é síncrona, na mesma transação de quem publicou.
 */
public class PublicadorEventos implements IPublicadorEventos {
	private final List<IOuvinteEvento<?>> ouvintes;

	public PublicadorEventos(List<? extends IOuvinteEvento<?>> ouvintes) {
		this.ouvintes = List.copyOf(Objects.requireNonNull(ouvintes));
	}

	@Override
	public void publicar(IEventoDominio evento) {
		Objects.requireNonNull(evento);
		for (var ouvinte : ouvintes) {
			entregar(ouvinte, evento);
		}
	}

	private static <E extends IEventoDominio> void entregar(IOuvinteEvento<E> ouvinte, IEventoDominio evento) {
		var tipo = ouvinte.getTipoEvento();
		if (tipo.isInstance(evento)) {
			ouvinte.receber(tipo.cast(evento));
		}
	}
}
