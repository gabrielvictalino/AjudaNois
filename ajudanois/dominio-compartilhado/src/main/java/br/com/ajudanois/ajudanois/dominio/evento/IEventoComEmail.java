package br.com.ajudanois.ajudanois.dominio.evento;

import java.util.List;

import br.com.ajudanois.ajudanois.dominio.Email;

/**
 * Evento que avisa pessoas por e-mail: o resultado e o cancelamento do processo seletivo (F02), o
 * certificado (F08) e os convites de acesso (F09) e de sala (F04). Basta a funcionalidade publicar um evento que
 * implemente esta interface: o ouvinte de e-mail do subdomínio comunicação monta e envia uma
 * mensagem para cada destinatário.
 */
public interface IEventoComEmail extends IEventoDominio {
	List<Email> getDestinatarios();

	/** Assunto do e-mail: o que aconteceu, em poucas palavras. */
	String getAssunto();

	/** Corpo do e-mail. */
	String getTexto();

	/** Caminho no site que leva direto ao item, por exemplo "/certificacao/certificado/7/visualizacao". */
	String getLink();
}
