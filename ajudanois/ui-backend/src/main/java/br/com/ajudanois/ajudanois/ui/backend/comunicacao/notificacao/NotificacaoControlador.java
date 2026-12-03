package br.com.ajudanois.ajudanois.ui.backend.comunicacao.notificacao;

import java.util.Objects;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.com.ajudanois.ajudanois.aplicacao.comunicacao.notificacao.NotificacaoAplicacaoServico;
import br.com.ajudanois.ajudanois.aplicacao.comunicacao.notificacao.NotificacaoConsulta;
import br.com.ajudanois.ajudanois.aplicacao.comunicacao.notificacao.NotificacaoProjecao;
import br.com.ajudanois.ajudanois.dominio.comunicacao.notificacao.Notificacao;
import br.com.ajudanois.ajudanois.dominio.comunicacao.notificacao.NotificacaoAutorizacoes;
import br.com.ajudanois.ajudanois.dominio.comunicacao.notificacao.NotificacaoIdentificador;
import br.com.ajudanois.ajudanois.dominio.comunicacao.notificacao.NotificacaoServico;
import dev.sauloaraujo.d5.framework.ui.AgregadoControladorAbstrato;
import dev.sauloaraujo.d5.framework.ui.Backend;

/** Caixa de saída simulada do EX01: pesquisa e detalhes para a coordenação. */
@RestController
@RequestMapping(Backend.PREFIXO + "comunicacao/notificacao")
public class NotificacaoControlador extends
		AgregadoControladorAbstrato<NotificacaoIdentificador, Notificacao, NotificacaoAutorizacoes, NotificacaoProjecao, NotificacaoConsulta> {
	private final NotificacaoServico servico;

	public NotificacaoControlador(NotificacaoServico servico, NotificacaoAplicacaoServico servicoAplicacao) {
		super(servico, servicoAplicacao);
		this.servico = Objects.requireNonNull(servico);
	}

	@PostMapping("enviar-teste")
	public void enviarTeste() {
		servico.enviarTeste();
	}
}
