package br.com.ajudanois.ajudanois.dominio.evento;

/**
 * Publicador do padrão Observer: entrega o evento a todos os {@link IOuvinteEvento} registrados
 * para o tipo dele. Quem publica não conhece os ouvintes. A implementação fica na infraestrutura.
 */
public interface IPublicadorEventos {
	void publicar(IEventoDominio evento);
}
