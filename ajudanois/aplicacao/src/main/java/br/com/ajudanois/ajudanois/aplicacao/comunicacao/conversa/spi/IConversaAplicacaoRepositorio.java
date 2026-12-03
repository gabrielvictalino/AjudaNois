package br.com.ajudanois.ajudanois.aplicacao.comunicacao.conversa.spi;

import java.util.Collection;
import java.util.List;
import java.util.Map;

import br.com.ajudanois.ajudanois.aplicacao.comunicacao.conversa.ConversaConsulta;
import br.com.ajudanois.ajudanois.aplicacao.comunicacao.conversa.ConversaProjecao;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.SalaIdentificador;
import dev.sauloaraujo.d5.framework.aplicacao.spi.IAgregadoAplicacaoRepositorio;

public interface IConversaAplicacaoRepositorio
		extends IAgregadoAplicacaoRepositorio<ConversaProjecao, ConversaConsulta> {
	/** Nome de cada usuário (F09) que já tem nome, pelo e-mail. */
	Map<String, String> nomes(Collection<String> emails);

	/** RN001: as salas ativas de que a pessoa participa, pelo nome. */
	List<SalaIdentificador> salasAtivas(String participante);
}
