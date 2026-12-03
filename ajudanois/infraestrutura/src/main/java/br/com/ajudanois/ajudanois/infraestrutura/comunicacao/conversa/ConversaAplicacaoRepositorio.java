package br.com.ajudanois.ajudanois.infraestrutura.comunicacao.conversa;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import br.com.ajudanois.ajudanois.aplicacao.comunicacao.conversa.ConversaConsulta;
import br.com.ajudanois.ajudanois.aplicacao.comunicacao.conversa.ConversaOrdenacao;
import br.com.ajudanois.ajudanois.aplicacao.comunicacao.conversa.ConversaProjecao;
import br.com.ajudanois.ajudanois.aplicacao.comunicacao.conversa.spi.IConversaAplicacaoRepositorio;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.SalaIdentificador;
import br.com.ajudanois.ajudanois.dominio.comunicacao.conversa.TipoConversa;
import br.com.ajudanois.ajudanois.dominio.comunicacao.mensagem.SituacaoMensagem;
import dev.sauloaraujo.d5.framework.infraestrutura.AgregadoAplicacaoRepositorioAbstrato;

public class ConversaAplicacaoRepositorio
		extends AgregadoAplicacaoRepositorioAbstrato<ConversaProjecao, ConversaOrdenacao, ConversaConsulta>
		implements IConversaAplicacaoRepositorio {
	/** A mais recente primeiro; a conversa ainda sem mensagens vai para o fim. */
	private static final Comparator<ConversaProjecao> RECENTES = Comparator.comparing(
			(ConversaProjecao conversa) -> conversa.getUltimaMensagemEm().orElse(LocalDateTime.MIN)).reversed();

	private final IConversaRepositorioJpa repositorioJpa;

	public ConversaAplicacaoRepositorio(IConversaRepositorioJpa repositorioJpa) {
		this.repositorioJpa = Objects.requireNonNull(repositorioJpa);
	}

	/**
	 * A ordem pela última mensagem e as não lidas vêm de subconsultas, então a lista é ordenada e
	 * paginada aqui: cada pessoa tem poucas conversas.
	 */
	@Override
	protected Page<ConversaProjecao> pesquisar(ConversaConsulta consulta, Pageable pageable) {
		Objects.requireNonNull(consulta);
		Objects.requireNonNull(pageable);
		var participante = consulta.getParticipante().orElseThrow();
		var todas = repositorioJpa.pesquisar(participante, consulta.getTipo().orElse(null), TipoConversa.COMENTARIOS,
				TipoConversa.CHAT_DA_SALA, SituacaoMensagem.VISIVEL).stream()
				.filter(conversa -> !consulta.getNaoLidas().orElse(false) || conversa.getNaoLidas() > 0)
				.sorted(RECENTES).toList();
		var inicio = (int) Math.min(pageable.getOffset(), todas.size());
		var fim = Math.min(inicio + pageable.getPageSize(), todas.size());
		return new PageImpl<>(todas.subList(inicio, fim), pageable, todas.size());
	}

	@Override
	protected String paraPropriedadeOrdenacao(ConversaOrdenacao ordenacao) {
		Objects.requireNonNull(ordenacao);
		return switch (ordenacao) {
		case TIPO -> "tipo";
		};
	}

	@Override
	public Map<String, String> nomes(Collection<String> emails) {
		Objects.requireNonNull(emails);
		var nomes = new HashMap<String, String>();
		if (!emails.isEmpty()) {
			for (var linha : repositorioJpa.nomes(emails)) {
				nomes.put((String) linha[0], (String) linha[1]);
			}
		}
		return nomes;
	}

	@Override
	public List<SalaIdentificador> salasAtivas(String participante) {
		Objects.requireNonNull(participante);
		return repositorioJpa.salasAtivas(participante).stream()
				.map(identificador -> new SalaIdentificador(identificador.toString())).toList();
	}
}
