package br.com.ajudanois.ajudanois.ui.backend.comunicacao.mensagem;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Objects;
import java.util.Optional;

import org.jspecify.annotations.Nullable;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.com.ajudanois.ajudanois.aplicacao.comunicacao.mensagem.MensagemAplicacaoServico;
import br.com.ajudanois.ajudanois.aplicacao.comunicacao.mensagem.MensagemConsulta;
import br.com.ajudanois.ajudanois.aplicacao.comunicacao.mensagem.MensagemProjecao;
import br.com.ajudanois.ajudanois.dominio.comunicacao.mensagem.AnexoMensagem;
import br.com.ajudanois.ajudanois.dominio.comunicacao.mensagem.Mensagem;
import br.com.ajudanois.ajudanois.dominio.comunicacao.mensagem.MensagemAutorizacoes;
import br.com.ajudanois.ajudanois.dominio.comunicacao.mensagem.MensagemIdentificador;
import br.com.ajudanois.ajudanois.dominio.comunicacao.mensagem.MensagemServico;
import dev.sauloaraujo.d5.framework.ui.AgregadoControladorAbstrato;
import dev.sauloaraujo.d5.framework.ui.Backend;

/**
 * F07 - Mensagens: editar (RN007), excluir (RN008, pela operação padrão), ocultar (RN011) e baixar
 * o anexo (RN005). Enviar fica na conversa.
 */
@RestController
@RequestMapping(Backend.PREFIXO + "comunicacao/mensagem")
public class MensagemControlador extends AgregadoControladorAbstrato<MensagemIdentificador, Mensagem,
		MensagemAutorizacoes, MensagemProjecao, MensagemConsulta> {
	/** Edição: o texto e, se {@code manterAnexo} for falso, o anexo novo (ou nenhum). */
	public record PedidoEdicao(@Nullable String texto, boolean manterAnexo, @Nullable String anexoNome,
			@Nullable String anexoTipo, @Nullable String anexoConteudo) {
	}

	private final MensagemServico servico;

	public MensagemControlador(MensagemServico servico, MensagemAplicacaoServico servicoAplicacao) {
		super(servico, servicoAplicacao);
		this.servico = Objects.requireNonNull(servico);
	}

	@PostMapping("{identificador}/editar")
	public void editar(@PathVariable MensagemIdentificador identificador, @RequestBody PedidoEdicao pedido) {
		Objects.requireNonNull(identificador);
		Objects.requireNonNull(pedido);
		Optional<AnexoMensagem> anexo;
		if (pedido.manterAnexo()) {
			anexo = servico.buscar(identificador).getAnexo();
		} else if (pedido.anexoNome() != null && pedido.anexoConteudo() != null) {
			anexo = Optional.of(new AnexoMensagem(pedido.anexoNome(),
					pedido.anexoTipo() == null ? "" : pedido.anexoTipo(),
					Base64.getDecoder().decode(pedido.anexoConteudo())));
		} else {
			anexo = Optional.empty();
		}
		servico.editar(identificador, Optional.ofNullable(pedido.texto()), anexo);
	}

	@PostMapping("{identificador}/ocultar")
	public void ocultar(@PathVariable MensagemIdentificador identificador) {
		servico.ocultar(Objects.requireNonNull(identificador));
	}

	/** RN005: quem lê a conversa baixa o anexo; imagens e PDFs abrem no navegador, como prévia. */
	@GetMapping("{identificador}/anexo")
	public ResponseEntity<byte[]> anexo(@PathVariable MensagemIdentificador identificador) {
		var anexo = servico.buscar(Objects.requireNonNull(identificador)).getAnexo().orElseThrow();
		var disposicao = (anexo.isTemPrevia() ? ContentDisposition.inline() : ContentDisposition.attachment())
				.filename(anexo.getNome(), StandardCharsets.UTF_8).build();
		return ResponseEntity.ok().contentType(MediaType.parseMediaType(anexo.getTipoConteudo()))
				.header(HttpHeaders.CONTENT_DISPOSITION, disposicao.toString())
				.header("X-Content-Type-Options", "nosniff").body(anexo.conteudo());
	}
}
