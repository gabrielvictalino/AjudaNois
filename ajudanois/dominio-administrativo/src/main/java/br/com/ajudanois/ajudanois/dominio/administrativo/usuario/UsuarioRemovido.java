package br.com.ajudanois.ajudanois.dominio.administrativo.usuario;

import java.util.Objects;

import br.com.ajudanois.ajudanois.dominio.Autorizacao;
import br.com.ajudanois.ajudanois.dominio.Email;
import br.com.ajudanois.ajudanois.dominio.evento.IEventoDominio;

/**
 * RN006: quando um usuário é removido pela coordenação, este evento avisa os demais contextos para
 * retirar sua participação das salas, preservando todo o histórico.
 */
public record UsuarioRemovido(Email email, Autorizacao papel) implements IEventoDominio {
	public UsuarioRemovido {
		Objects.requireNonNull(email);
		Objects.requireNonNull(papel);
	}
}
