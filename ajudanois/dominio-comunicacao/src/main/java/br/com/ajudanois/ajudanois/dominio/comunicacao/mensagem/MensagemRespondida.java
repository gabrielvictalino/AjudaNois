package br.com.ajudanois.ajudanois.dominio.comunicacao.mensagem;

import java.util.List;
import java.util.Objects;

import br.com.ajudanois.ajudanois.dominio.Email;
import br.com.ajudanois.ajudanois.dominio.comunicacao.conversa.ConversaIdentificador;
import br.com.ajudanois.ajudanois.dominio.evento.IEventoComEmail;

/** RN014: alguém respondeu uma mensagem da pessoa no chat ou nos comentários; ela recebe um e-mail (EX01). */
public record MensagemRespondida(Email autorDaOriginal, Email quemRespondeu, ConversaIdentificador conversa,
		String trecho) implements IEventoComEmail {
	public MensagemRespondida {
		Objects.requireNonNull(autorDaOriginal);
		Objects.requireNonNull(quemRespondeu);
		Objects.requireNonNull(conversa);
		Objects.requireNonNull(trecho);
	}

	@Override
	public List<Email> getDestinatarios() {
		return List.of(autorDaOriginal);
	}

	@Override
	public String getAssunto() {
		return "AjudaNois: " + quemRespondeu + " respondeu sua mensagem";
	}

	@Override
	public String getTexto() {
		return quemRespondeu + " respondeu sua mensagem: \"" + trecho + "\"";
	}

	@Override
	public String getLink() {
		return MensagemServico.linkConversa(conversa);
	}
}
