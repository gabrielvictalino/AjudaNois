package br.com.ajudanois.ajudanois.dominio.comunicacao.notificacao.spi;

import java.time.LocalDateTime;
import java.util.Optional;

import br.com.ajudanois.ajudanois.dominio.Email;

/** Aceite de receber notificações por e-mail (EX01, R001 e R002), guardado pelo e-mail do usuário. */
public interface IAceiteNotificacaoRepositorio {
	/** Quando o usuário aceitou, ou vazio se ainda não aceitou. */
	Optional<LocalDateTime> buscarAceite(Email email);

	void registrarAceite(Email email, LocalDateTime momento);
}
