package br.com.ajudanois.ajudanois.dominio.sala.postagem;

import java.util.Objects;

import br.com.ajudanois.ajudanois.dominio.administrativo.sala.SalaIdentificador;
import br.com.ajudanois.ajudanois.dominio.evento.IEventoDominio;

/** Uma postagem foi publicada no mural; a F07 pode criar a conversa de comentários dela. */
public record PostagemPublicada(PostagemIdentificador postagem, SalaIdentificador sala) implements IEventoDominio {
	public PostagemPublicada {
		Objects.requireNonNull(postagem);
		Objects.requireNonNull(sala);
	}
}
