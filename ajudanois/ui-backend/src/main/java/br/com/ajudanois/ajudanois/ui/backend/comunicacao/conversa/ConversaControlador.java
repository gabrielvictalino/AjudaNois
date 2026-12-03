package br.com.ajudanois.ajudanois.ui.backend.comunicacao.conversa;

import java.util.Base64;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import org.jspecify.annotations.Nullable;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.com.ajudanois.ajudanois.aplicacao.comunicacao.conversa.ConversaAplicacaoServico;
import br.com.ajudanois.ajudanois.aplicacao.comunicacao.conversa.ConversaConsulta;
import br.com.ajudanois.ajudanois.aplicacao.comunicacao.conversa.ConversaDetalhes;
import br.com.ajudanois.ajudanois.aplicacao.comunicacao.conversa.ConversaIniciada;
import br.com.ajudanois.ajudanois.aplicacao.comunicacao.conversa.ConversaProjecao;
import br.com.ajudanois.ajudanois.aplicacao.comunicacao.conversa.SalaParticipantes;
import br.com.ajudanois.ajudanois.dominio.Email;
import br.com.ajudanois.ajudanois.dominio.comunicacao.conversa.Conversa;
import br.com.ajudanois.ajudanois.dominio.comunicacao.conversa.ConversaAutorizacoes;
import br.com.ajudanois.ajudanois.dominio.comunicacao.conversa.ConversaIdentificador;
import br.com.ajudanois.ajudanois.dominio.comunicacao.conversa.ConversaServico;
import br.com.ajudanois.ajudanois.dominio.comunicacao.mensagem.AnexoMensagem;
import br.com.ajudanois.ajudanois.dominio.comunicacao.mensagem.MensagemIdentificador;
import br.com.ajudanois.ajudanois.dominio.comunicacao.mensagem.MensagemServico;
import dev.sauloaraujo.d5.framework.ui.AgregadoControladorAbstrato;
import dev.sauloaraujo.d5.framework.ui.Backend;

/** F07 - Canal de comunicação: a lista de Mensagens, a página "Nova conversa" e cada conversa. */
@RestController
@RequestMapping(Backend.PREFIXO + "comunicacao/conversa")
public class ConversaControlador extends AgregadoControladorAbstrato<ConversaIdentificador, Conversa,
		ConversaAutorizacoes, ConversaProjecao, ConversaConsulta> {
	public record PedidoInicio(String pessoa) {
	}

	/** Anexo enviado pelo site, com o conteúdo em Base64. */
	public record AnexoEnviado(String nome, @Nullable String tipoConteudo, String conteudo) {
		AnexoMensagem paraAnexo() {
			return new AnexoMensagem(nome, tipoConteudo == null ? "" : tipoConteudo,
					Base64.getDecoder().decode(conteudo));
		}
	}

	public record PedidoEnvio(@Nullable String texto, @Nullable AnexoEnviado anexo, @Nullable String respostaA) {
	}

	public record MensagemEnviadaRecurso(MensagemIdentificador identificador) {
	}

	private final ConversaAplicacaoServico servicoAplicacao;
	private final MensagemServico mensagemServico;

	public ConversaControlador(ConversaServico servico, ConversaAplicacaoServico servicoAplicacao,
			MensagemServico mensagemServico) {
		super(servico, servicoAplicacao);
		this.servicoAplicacao = Objects.requireNonNull(servicoAplicacao);
		this.mensagemServico = Objects.requireNonNull(mensagemServico);
	}

	/** RN001: as pessoas de cada sala ativa, para abrir a conversa pelo avatar. */
	@Override
	@GetMapping("inclusao")
	public List<SalaParticipantes> inclusao() {
		return servicoAplicacao.participantes();
	}

	@PostMapping("iniciar")
	public ConversaIniciada iniciar(@RequestBody PedidoInicio pedido) {
		return servicoAplicacao.iniciar(new Email(Objects.requireNonNull(pedido).pessoa()));
	}

	@GetMapping("{identificador}/visualizacao")
	public ConversaDetalhes visualizacao(@PathVariable ConversaIdentificador identificador) {
		return servicoAplicacao.visualizar(Objects.requireNonNull(identificador));
	}

	@PostMapping("{identificador}/enviar")
	public MensagemEnviadaRecurso enviar(@PathVariable ConversaIdentificador identificador,
			@RequestBody PedidoEnvio pedido) {
		Objects.requireNonNull(pedido);
		var mensagem = mensagemServico.enviar(Objects.requireNonNull(identificador), Optional.ofNullable(pedido.texto()),
				Optional.ofNullable(pedido.anexo()).map(AnexoEnviado::paraAnexo),
				Optional.ofNullable(pedido.respostaA()).filter(valor -> !valor.isBlank()).map(MensagemIdentificador::new));
		return new MensagemEnviadaRecurso(mensagem.getIdentificador().orElseThrow());
	}

	@PostMapping("{identificador}/marcar-como-lida")
	public void marcarComoLida(@PathVariable ConversaIdentificador identificador) {
		mensagemServico.marcarConversaComoLida(Objects.requireNonNull(identificador));
	}
}
