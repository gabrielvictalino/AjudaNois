package br.com.ajudanois.ajudanois.dominio.administrativo.usuario;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Objects;

import br.com.ajudanois.ajudanois.dominio.Autorizacao;
import br.com.ajudanois.ajudanois.dominio.Email;
import br.com.ajudanois.ajudanois.dominio.evento.IEventoComEmail;

/** RN003: o convite de primeiro acesso vai por e-mail para quem foi autorizado. */
public record ConviteAcessoEnviado(Email email, Autorizacao papel, Convite convite) implements IEventoComEmail {

	public ConviteAcessoEnviado {
		Objects.requireNonNull(email);
		Objects.requireNonNull(papel);
		Objects.requireNonNull(convite);
	}

	@Override
	public List<Email> getDestinatarios() {
		return List.of(email);
	}

	@Override
	public String getAssunto() {
		return "Convite para o AjudaNois";
	}

	@Override
	public String getTexto() {
		return "Você foi convidado para o AjudaNois como " + nomePapel() + ". Para entrar, crie a sua senha pelo link"
				+ " abaixo.";
	}

	@Override
	public String getLink() {
		return "/primeiro-acesso?email=" + URLEncoder.encode(email.toString(), StandardCharsets.UTF_8) + "&codigo="
				+ URLEncoder.encode(convite.codigo(), StandardCharsets.UTF_8);
	}

	private String nomePapel() {
		return switch (papel) {
		case ALUNO -> "aluno";
		case PROFESSOR -> "professor";
		case COORDENADOR -> "coordenador";
		};
	}
}
