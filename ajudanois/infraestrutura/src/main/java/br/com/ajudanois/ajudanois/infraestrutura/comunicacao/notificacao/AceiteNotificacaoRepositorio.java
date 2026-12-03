package br.com.ajudanois.ajudanois.infraestrutura.comunicacao.notificacao;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.Optional;

import br.com.ajudanois.ajudanois.dominio.Email;
import br.com.ajudanois.ajudanois.dominio.comunicacao.notificacao.spi.IAceiteNotificacaoRepositorio;

public class AceiteNotificacaoRepositorio implements IAceiteNotificacaoRepositorio {
	private final IAceiteNotificacaoRepositorioJpa repositorioJpa;

	public AceiteNotificacaoRepositorio(IAceiteNotificacaoRepositorioJpa repositorioJpa) {
		this.repositorioJpa = Objects.requireNonNull(repositorioJpa);
	}

	@Override
	public Optional<LocalDateTime> buscarAceite(Email email) {
		Objects.requireNonNull(email);
		return repositorioJpa.findById(email.toString()).map(AceiteNotificacaoJpa::getAceiteEm);
	}

	@Override
	public void registrarAceite(Email email, LocalDateTime momento) {
		Objects.requireNonNull(email);
		Objects.requireNonNull(momento);
		repositorioJpa.save(new AceiteNotificacaoJpa(email.toString(), momento));
	}
}
