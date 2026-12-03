package br.com.ajudanois.ajudanois.dominio.comunicacao.notificacao;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.Optional;

import br.com.ajudanois.ajudanois.dominio.Email;
import br.com.ajudanois.ajudanois.dominio.comunicacao.notificacao.spi.IAceiteNotificacaoRepositorio;
import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;

/**
 * Aceite de receber notificações por e-mail (EX01). O aceite é guardado pelo e-mail do usuário,
 * separado do cadastro de usuários, e não pode ser desfeito (R002): aceitar de novo não muda nada.
 */
public final class AceiteNotificacaoServico {
	private final ISegurancaServico segurancaServico;
	private final IAceiteNotificacaoRepositorio repositorio;

	public AceiteNotificacaoServico(ISegurancaServico segurancaServico, IAceiteNotificacaoRepositorio repositorio) {
		this.segurancaServico = Objects.requireNonNull(segurancaServico);
		this.repositorio = Objects.requireNonNull(repositorio);
	}

	/** Quando quem está logado aceitou, ou vazio se ainda não aceitou. */
	public Optional<LocalDateTime> buscarAceite() {
		return repositorio.buscarAceite(usuarioLogado());
	}

	/** Registra o aceite de quem está logado (R001); se já aceitou, mantém a data do primeiro aceite (R002). */
	public LocalDateTime aceitar() {
		return aceitar(usuarioLogado());
	}

	/** Registra o aceite de um usuário, por exemplo ao concluir o primeiro acesso (F09, RN005). */
	public LocalDateTime aceitar(Email email) {
		Objects.requireNonNull(email);
		var existente = repositorio.buscarAceite(email);
		if (existente.isPresent()) {
			return existente.get();
		}
		var agora = LocalDateTime.now();
		repositorio.registrarAceite(email, agora);
		return agora;
	}

	private Email usuarioLogado() {
		return new Email(segurancaServico.getUsuario());
	}
}
