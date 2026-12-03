package br.com.ajudanois.ajudanois.infraestrutura.comunicacao.mensagem;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import br.com.ajudanois.ajudanois.aplicacao.comunicacao.mensagem.LeituraProjecao;
import br.com.ajudanois.ajudanois.aplicacao.comunicacao.mensagem.MensagemConsulta;
import br.com.ajudanois.ajudanois.aplicacao.comunicacao.mensagem.MensagemOrdenacao;
import br.com.ajudanois.ajudanois.aplicacao.comunicacao.mensagem.MensagemProjecao;
import br.com.ajudanois.ajudanois.aplicacao.comunicacao.mensagem.spi.IMensagemAplicacaoRepositorio;
import br.com.ajudanois.ajudanois.dominio.comunicacao.conversa.ConversaIdentificador;
import dev.sauloaraujo.d5.framework.infraestrutura.AgregadoAplicacaoRepositorioAbstrato;

public class MensagemAplicacaoRepositorio
		extends AgregadoAplicacaoRepositorioAbstrato<MensagemProjecao, MensagemOrdenacao, MensagemConsulta>
		implements IMensagemAplicacaoRepositorio {
	private final IMensagemRepositorioJpa repositorioJpa;

	public MensagemAplicacaoRepositorio(IMensagemRepositorioJpa repositorioJpa) {
		this.repositorioJpa = Objects.requireNonNull(repositorioJpa);
	}

	private static Optional<Long> converter(ConversaIdentificador conversa) {
		try {
			return Optional.of(Long.valueOf(conversa.toString()));
		} catch (NumberFormatException excecao) {
			return Optional.empty();
		}
	}

	@Override
	protected Page<MensagemProjecao> pesquisar(MensagemConsulta consulta, Pageable pageable) {
		Objects.requireNonNull(consulta);
		Objects.requireNonNull(pageable);
		return consulta.getConversa().flatMap(MensagemAplicacaoRepositorio::converter)
				.map(conversa -> repositorioJpa.pesquisar(conversa, pageable)).orElseGet(() -> Page.empty(pageable));
	}

	@Override
	protected String paraPropriedadeOrdenacao(MensagemOrdenacao ordenacao) {
		Objects.requireNonNull(ordenacao);
		return switch (ordenacao) {
		case ENVIO -> "enviadaEm";
		};
	}

	@Override
	public List<MensagemProjecao> daConversa(ConversaIdentificador conversa) {
		Objects.requireNonNull(conversa);
		return converter(conversa).map(repositorioJpa::daConversa).orElse(List.of());
	}

	@Override
	public List<LeituraProjecao> leiturasDaConversa(ConversaIdentificador conversa) {
		Objects.requireNonNull(conversa);
		return converter(conversa).map(repositorioJpa::leiturasDaConversa).orElse(List.of());
	}
}
