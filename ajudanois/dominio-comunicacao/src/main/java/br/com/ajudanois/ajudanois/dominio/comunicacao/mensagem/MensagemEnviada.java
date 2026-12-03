package br.com.ajudanois.ajudanois.dominio.comunicacao.mensagem;

import java.util.List;
import java.util.Objects;

import br.com.ajudanois.ajudanois.dominio.Email;
import br.com.ajudanois.ajudanois.dominio.comunicacao.conversa.ConversaIdentificador;
import br.com.ajudanois.ajudanois.dominio.evento.IEventoComEmail;

/** RN014: chegou uma mensagem na conversa individual; a outra pessoa recebe um e-mail (EX01). */
public record MensagemEnviada(Email destinatario, Email remetente, ConversaIdentificador conversa, String trecho)
		implements IEventoComEmail {
	public MensagemEnviada {
		Objects.requireNonNull(destinatario);
		Objects.requireNonNull(remetente);
		Objects.requireNonNull(conversa);
		Objects.requireNonNull(trecho);
	}

	@Override
	public List<Email> getDestinatarios() {
		return List.of(destinatario);
	}

	@Override
	public String getAssunto() {
		return "AjudaNois: nova mensagem de " + remetente;
	}

	@Override
	public String getTexto() {
		return remetente + " enviou uma mensagem para você: \"" + trecho + "\"";
	}

	@Override
	public String getLink() {
		return MensagemServico.linkConversa(conversa);
	}
}
