package br.com.ajudanois.ajudanois.dominio.comunicacao.mensagem.spi;

import java.util.List;

import br.com.ajudanois.ajudanois.dominio.Email;
import br.com.ajudanois.ajudanois.dominio.comunicacao.conversa.ConversaIdentificador;
import br.com.ajudanois.ajudanois.dominio.comunicacao.mensagem.Mensagem;
import br.com.ajudanois.ajudanois.dominio.comunicacao.mensagem.MensagemIdentificador;
import dev.sauloaraujo.d5.framework.dominio.spi.IAgregadoRepositorio;

public interface IMensagemRepositorio extends IAgregadoRepositorio<MensagemIdentificador, Mensagem> {
	/** RN009 e RN010: as mensagens visíveis dos outros que o leitor ainda não leu na conversa. */
	List<MensagemIdentificador> naoLidas(ConversaIdentificador conversa, Email leitor);
}
