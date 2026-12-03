package br.com.ajudanois.ajudanois.dominio.comunicacao.notificacao;

import java.util.List;
import java.util.Objects;

import br.com.ajudanois.ajudanois.dominio.Email;
import br.com.ajudanois.ajudanois.dominio.evento.IEventoComEmail;

/** Evento de exemplo: a coordenação pediu um e-mail de teste para si mesma. */
public record EmailTesteSolicitado(Email solicitante) implements IEventoComEmail {
	public static final String LINK = "/comunicacao/notificacoes/caixa-de-saida";

	public EmailTesteSolicitado {
		Objects.requireNonNull(solicitante);
	}

	@Override
	public List<Email> getDestinatarios() {
		return List.of(solicitante);
	}

	@Override
	public String getAssunto() {
		return "AjudaNois: e-mail de teste";
	}

	@Override
	public String getTexto() {
		return "Este é um e-mail de teste das notificações do AjudaNois. Se ele está na caixa de saída, o envio está funcionando.";
	}

	@Override
	public String getLink() {
		return LINK;
	}
}
