package br.com.ajudanois.ajudanois.dominio.evento;

import java.util.List;

import br.com.ajudanois.ajudanois.dominio.Email;

/**
 * Evento que avisa pessoas por e-mail (EX01, R003). Basta a funcionalidade publicar um evento que
 * implemente esta interface: o ouvinte de e-mail do subdomínio comunicação monta e envia uma
 * mensagem para cada destinatário.
 */
public interface IEventoComEmail extends IEventoDominio {
	List<Email> getDestinatarios();

	/** Assunto do e-mail: o que aconteceu, em poucas palavras. */
	String getAssunto();

	/** Corpo do e-mail (R004). */
	String getTexto();

	/** Caminho no site que leva direto ao item, por exemplo "/certificacao/certificado/7/visualizacao" (R004). */
	String getLink();

	/**
	 * Se o e-mail só vai para usuários ativos que aceitaram receber notificações (R002). Convites de
	 * acesso e de sala e a redefinição de senha respondem {@code false}: são enviados antes do
	 * aceite (R005).
	 */
	default boolean isExigeAceite() {
		return true;
	}
}
