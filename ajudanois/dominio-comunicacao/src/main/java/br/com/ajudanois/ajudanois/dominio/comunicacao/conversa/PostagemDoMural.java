package br.com.ajudanois.ajudanois.dominio.comunicacao.conversa;

import java.util.Objects;

import br.com.ajudanois.ajudanois.dominio.administrativo.sala.SalaIdentificador;

/** O que os comentários (RN003) precisam saber de uma postagem do mural (F06): a sala dela. */
public record PostagemDoMural(SalaIdentificador sala) {
	public PostagemDoMural {
		Objects.requireNonNull(sala);
	}
}
