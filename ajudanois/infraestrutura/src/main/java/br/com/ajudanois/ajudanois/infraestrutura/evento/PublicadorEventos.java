package br.com.ajudanois.ajudanois.infraestrutura.evento;

import java.util.List;
import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;

import br.com.ajudanois.ajudanois.dominio.evento.IEventoDominio;
import br.com.ajudanois.ajudanois.dominio.evento.IOuvinteEvento;
import br.com.ajudanois.ajudanois.dominio.evento.IPublicadorEventos;

/**
 * Padrão Observer (Subject concreto): permite registrar e remover ouvintes dinamicamente e entrega
 * cada evento publicado aos que observam o tipo dele (ou um supertipo). A entrega é síncrona, na
 * mesma transação de quem publicou.
 */
public class PublicadorEventos implements IPublicadorEventos {
	private final List<IOuvinteEvento<?>> ouvintes = new CopyOnWriteArrayList<>();

	public PublicadorEventos() {
	}

	public PublicadorEventos(List<? extends IOuvinteEvento<?>> ouvintes) {
		Objects.requireNonNull(ouvintes).forEach(this::registrar);
	}

	@Override
	public void registrar(IOuvinteEvento<?> ouvinte) {
		Objects.requireNonNull(ouvinte);
		if (!ouvintes.contains(ouvinte)) {
			ouvintes.add(ouvinte);
		}
	}

	@Override
	public void desregistrar(IOuvinteEvento<?> ouvinte) {
		ouvintes.remove(Objects.requireNonNull(ouvinte));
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
