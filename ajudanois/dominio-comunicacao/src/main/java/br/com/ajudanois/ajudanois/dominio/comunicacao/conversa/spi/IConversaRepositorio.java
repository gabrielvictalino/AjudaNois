package br.com.ajudanois.ajudanois.dominio.comunicacao.conversa.spi;

import br.com.ajudanois.ajudanois.dominio.Email;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.SalaIdentificador;
import br.com.ajudanois.ajudanois.dominio.comunicacao.conversa.Conversa;
import br.com.ajudanois.ajudanois.dominio.comunicacao.conversa.ConversaIdentificador;
import br.com.ajudanois.ajudanois.dominio.comunicacao.conversa.PostagemReferencia;
import dev.sauloaraujo.d5.framework.dominio.spi.IAgregadoRepositorio;

public interface IConversaRepositorio extends IAgregadoRepositorio<ConversaIdentificador, Conversa> {
	/** RN002: a conversa individual do par, em qualquer ordem. */
	boolean existeIndividual(Email pessoa, Email outra);

	/** RN002; lança NoSuchElementException se o par ainda não tem conversa. */
	Conversa buscarIndividual(Email pessoa, Email outra);

	/** RN004. */
	boolean existeChatDaSala(SalaIdentificador sala);

	/** RN004; lança NoSuchElementException se a sala ainda não tem chat. */
	Conversa buscarChatDaSala(SalaIdentificador sala);

	/** RN003. */
	boolean existeComentarios(PostagemReferencia postagem);

	/** RN003; lança NoSuchElementException se a postagem ainda não tem comentários. */
	Conversa buscarComentarios(PostagemReferencia postagem);

	/** RN002 e RN012: se as duas pessoas participam de pelo menos uma mesma sala ativa (F04). */
	boolean compartilhamSalaAtiva(Email pessoa, Email outra);
}
