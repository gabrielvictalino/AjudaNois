package br.com.ajudanois.ajudanois.ui.backend.comunicacao.notificacao;

import java.time.LocalDateTime;
import java.util.Objects;

import org.jspecify.annotations.Nullable;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.com.ajudanois.ajudanois.dominio.comunicacao.notificacao.AceiteNotificacaoServico;
import dev.sauloaraujo.d5.framework.ui.Backend;

/** Aceite de receber notificações por e-mail de quem está logado (EX01, R001 e R002). */
@RestController
@RequestMapping(Backend.PREFIXO + "comunicacao/preferencia-notificacao")
public class PreferenciaNotificacaoControlador {
	/** Quando a pessoa aceitou, ou {@code null} se ainda não aceitou. */
	public record PreferenciaRecurso(@Nullable LocalDateTime aceiteEm) {
	}

	private final AceiteNotificacaoServico servico;

	public PreferenciaNotificacaoControlador(AceiteNotificacaoServico servico) {
		this.servico = Objects.requireNonNull(servico);
	}

	@GetMapping
	public PreferenciaRecurso consultar() {
		return new PreferenciaRecurso(servico.buscarAceite().orElse(null));
	}

	@PostMapping("aceitar")
	public PreferenciaRecurso aceitar() {
		return new PreferenciaRecurso(servico.aceitar());
	}
}
