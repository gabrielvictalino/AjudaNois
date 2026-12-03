package br.com.ajudanois.ajudanois.dominio.comunicacao.conversa;

import dev.sauloaraujo.d5.framework.dominio.impl.AgregadoAutorizacoes;

/**
 * O que quem está logado pode fazer numa conversa. Ninguém altera nem exclui conversas: elas só
 * nascem (RN002 a RN004) e recebem mensagens.
 */
public final class ConversaAutorizacoes extends AgregadoAutorizacoes<Conversa> {
	private final boolean enviar;
	private final boolean moderar;

	public ConversaAutorizacoes(boolean incluir, boolean buscar, boolean enviar, boolean moderar) {
		super(incluir, buscar, false, false);
		this.enviar = enviar;
		this.moderar = moderar;
	}

	/** Enviar e responder mensagens (RN012: não numa conversa somente para leitura). */
	public boolean getEnviar() {
		return enviar;
	}

	/** Ocultar mensagens dos outros (RN011). */
	public boolean getModerar() {
		return moderar;
	}
}
