package br.com.ajudanois.ajudanois.infraestrutura.comunicacao.notificacao;

import java.util.Objects;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import br.com.ajudanois.ajudanois.aplicacao.comunicacao.notificacao.NotificacaoConsulta;
import br.com.ajudanois.ajudanois.aplicacao.comunicacao.notificacao.NotificacaoOrdenacao;
import br.com.ajudanois.ajudanois.aplicacao.comunicacao.notificacao.NotificacaoProjecao;
import br.com.ajudanois.ajudanois.aplicacao.comunicacao.notificacao.spi.INotificacaoAplicacaoRepositorio;
import dev.sauloaraujo.d5.framework.infraestrutura.AgregadoAplicacaoRepositorioAbstrato;

public class NotificacaoAplicacaoRepositorio
		extends AgregadoAplicacaoRepositorioAbstrato<NotificacaoProjecao, NotificacaoOrdenacao, NotificacaoConsulta>
		implements INotificacaoAplicacaoRepositorio {
	private final INotificacaoRepositorioJpa repositorioJpa;

	public NotificacaoAplicacaoRepositorio(INotificacaoRepositorioJpa repositorioJpa) {
		this.repositorioJpa = Objects.requireNonNull(repositorioJpa);
	}

	@Override
	protected Page<NotificacaoProjecao> pesquisar(NotificacaoConsulta consulta, Pageable pageable) {
		Objects.requireNonNull(consulta);
		Objects.requireNonNull(pageable);
		return repositorioJpa.pesquisar(paraLike(consulta.getTermo()), pageable);
	}

	@Override
	protected String paraPropriedadeOrdenacao(NotificacaoOrdenacao ordenacao) {
		Objects.requireNonNull(ordenacao);
		return switch (ordenacao) {
		case ENVIADA_EM -> "enviadaEm";
		case DESTINATARIO -> "destinatario";
		};
	}
}
