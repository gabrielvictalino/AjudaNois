package br.com.ajudanois.ajudanois.dominio.evento;

/**
 * Observador do padrão Observer: recebe os eventos do tipo {@code E} (e dos subtipos dele)
 * publicados pelo {@link IPublicadorEventos}.
 *
 * @param <E> tipo de evento observado
 */
public interface IOuvinteEvento<E extends IEventoDominio> {
	/** Tipo de evento observado, usado pelo publicador para escolher os ouvintes de cada evento. */
	Class<E> getTipoEvento();

	void receber(E evento);
}
