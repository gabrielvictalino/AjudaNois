package br.com.ajudanois.ajudanois.ui.backend.comunicacao.conversa;

import java.util.Objects;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import br.com.ajudanois.ajudanois.aplicacao.comunicacao.conversa.ConversaAplicacaoServico;
import br.com.ajudanois.ajudanois.aplicacao.comunicacao.conversa.ConversaDetalhes;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.SalaIdentificador;
import br.com.ajudanois.ajudanois.dominio.comunicacao.conversa.PostagemReferencia;
import dev.sauloaraujo.d5.framework.ui.Backend;

/**
 * RN003: os comentários de uma postagem do mural, exibidos na página da postagem (F06)
 * (`/comunicacao/comentario-postagem/visualizacao?sala=&postagem=`). O envio, a edição e a
 * moderação usam as mesmas operações das outras conversas.
 */
@RestController
@RequestMapping(Backend.PREFIXO + "comunicacao/comentario-postagem")
public class ComentariosPostagemControlador {
	private final ConversaAplicacaoServico servicoAplicacao;

	public ComentariosPostagemControlador(ConversaAplicacaoServico servicoAplicacao) {
		this.servicoAplicacao = Objects.requireNonNull(servicoAplicacao);
	}

	@GetMapping("visualizacao")
	public ConversaDetalhes visualizacao(@RequestParam SalaIdentificador sala, @RequestParam String postagem) {
		return servicoAplicacao.comentariosDaPostagem(Objects.requireNonNull(sala),
				new PostagemReferencia(Objects.requireNonNull(postagem)));
	}
}
