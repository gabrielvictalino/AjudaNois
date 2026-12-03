package br.com.ajudanois.ajudanois.dominio.sala.postagem;

import java.util.List;
import java.util.Objects;

import org.apache.commons.lang3.Validate;

import br.com.ajudanois.ajudanois.dominio.Email;
import br.com.ajudanois.ajudanois.dominio.evento.IEventoComEmail;

/** Um comunicado foi publicado: os destinatários recebem o aviso por e-mail (RN005 e EX01). */
public record ComunicadoPublicado(PostagemIdentificador postagem, String sala, String titulo, String mensagem,
		boolean urgente, List<Email> destinatarios) implements IEventoComEmail {
	public ComunicadoPublicado {
		Objects.requireNonNull(postagem);
		Validate.notBlank(sala);
		Validate.notBlank(titulo);
		Validate.notBlank(mensagem);
		destinatarios = List.copyOf(destinatarios);
		Validate.isTrue(!destinatarios.isEmpty(), "O comunicado precisa de destinatários");
	}

	@Override
	public List<Email> getDestinatarios() {
		return destinatarios;
	}

	@Override
	public String getAssunto() {
		return (urgente ? "[Urgente] " : "") + "Novo comunicado em " + sala + ": " + titulo;
	}

	@Override
	public String getTexto() {
		return "Há um novo comunicado no mural da sala " + sala + ".\n\n" + titulo + "\n\n" + mensagem;
	}

	@Override
	public String getLink() {
		return "/sala/postagem/" + postagem + "/visualizacao";
	}
}
