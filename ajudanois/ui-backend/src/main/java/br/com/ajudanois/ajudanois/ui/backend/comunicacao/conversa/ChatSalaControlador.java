package br.com.ajudanois.ajudanois.ui.backend.comunicacao.conversa;

import java.util.Objects;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import br.com.ajudanois.ajudanois.aplicacao.comunicacao.conversa.ConversaAplicacaoServico;
import br.com.ajudanois.ajudanois.aplicacao.comunicacao.conversa.ConversaDetalhes;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.SalaIdentificador;
import dev.sauloaraujo.d5.framework.ui.Backend;

/** RN004: a aba "Chat da sala" (`/comunicacao/chat-sala/visualizacao?sala=`). */
@RestController
@RequestMapping(Backend.PREFIXO + "comunicacao/chat-sala")
public class ChatSalaControlador {
	private final ConversaAplicacaoServico servicoAplicacao;

	public ChatSalaControlador(ConversaAplicacaoServico servicoAplicacao) {
		this.servicoAplicacao = Objects.requireNonNull(servicoAplicacao);
	}

	@GetMapping("visualizacao")
	public ConversaDetalhes visualizacao(@RequestParam SalaIdentificador sala) {
		return servicoAplicacao.chatDaSala(Objects.requireNonNull(sala));
	}
}
