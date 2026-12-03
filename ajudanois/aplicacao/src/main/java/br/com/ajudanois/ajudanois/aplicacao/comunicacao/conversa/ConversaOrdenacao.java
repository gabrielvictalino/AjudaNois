package br.com.ajudanois.ajudanois.aplicacao.comunicacao.conversa;

import dev.sauloaraujo.d5.framework.aplicacao.IOrdenacao;

/** As conversas vêm sempre da mais recente para a mais antiga; a ordenação extra é pelo tipo. */
public enum ConversaOrdenacao implements IOrdenacao<ConversaProjecao> {
	TIPO
}
