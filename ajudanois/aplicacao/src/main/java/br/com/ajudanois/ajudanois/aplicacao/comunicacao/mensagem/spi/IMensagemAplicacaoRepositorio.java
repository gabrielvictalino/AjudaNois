package br.com.ajudanois.ajudanois.aplicacao.comunicacao.mensagem.spi;

import java.util.List;

import br.com.ajudanois.ajudanois.aplicacao.comunicacao.mensagem.LeituraProjecao;
import br.com.ajudanois.ajudanois.aplicacao.comunicacao.mensagem.MensagemConsulta;
import br.com.ajudanois.ajudanois.aplicacao.comunicacao.mensagem.MensagemProjecao;
import br.com.ajudanois.ajudanois.dominio.comunicacao.conversa.ConversaIdentificador;
import dev.sauloaraujo.d5.framework.aplicacao.spi.IAgregadoAplicacaoRepositorio;

public interface IMensagemAplicacaoRepositorio
		extends IAgregadoAplicacaoRepositorio<MensagemProjecao, MensagemConsulta> {
	/** RN015: todas as mensagens da conversa, da mais antiga para a mais nova. */
	List<MensagemProjecao> daConversa(ConversaIdentificador conversa);

	/** RN009: as leituras das mensagens da conversa. */
	List<LeituraProjecao> leiturasDaConversa(ConversaIdentificador conversa);
}
