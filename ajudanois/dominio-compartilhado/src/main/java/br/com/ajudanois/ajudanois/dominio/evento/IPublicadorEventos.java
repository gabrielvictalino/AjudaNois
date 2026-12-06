package br.com.ajudanois.ajudanois.dominio.evento;

/**
 * Publicador do padrão Observer (Subject): mantém os {@link IOuvinteEvento} interessados e
 * entrega cada evento publicado aos observadores do tipo dele. Quem publica não conhece os
 * ouvintes. A implementação fica na infraestrutura.
 */
public interface IPublicadorEventos {
	/** Registra um observador para passar a receber eventos do tipo dele. */
	default void registrar(IOuvinteEvento<?> ouvinte) {
		throw new UnsupportedOperationException("Registro dinâmico de ouvintes não suportado");
	}

	/** Remove um observador previamente registrado. */
	default void desregistrar(IOuvinteEvento<?> ouvinte) {
		throw new UnsupportedOperationException("Remoção dinâmica de ouvintes não suportada");
	}

	void publicar(IEventoDominio evento);
}
