package br.com.ajudanois.ajudanois.ui.backend.sala.postagem;

import java.nio.charset.StandardCharsets;
import java.util.Objects;

import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.com.ajudanois.ajudanois.aplicacao.sala.postagem.PostagemAplicacaoServico;
import br.com.ajudanois.ajudanois.aplicacao.sala.postagem.PostagemConsulta;
import br.com.ajudanois.ajudanois.aplicacao.sala.postagem.PostagemProjecao;
import br.com.ajudanois.ajudanois.aplicacao.sala.postagem.PostagemVisualizacao;
import br.com.ajudanois.ajudanois.dominio.sala.postagem.Postagem;
import br.com.ajudanois.ajudanois.dominio.sala.postagem.PostagemAutorizacoes;
import br.com.ajudanois.ajudanois.dominio.sala.postagem.PostagemIdentificador;
import br.com.ajudanois.ajudanois.dominio.sala.postagem.PostagemServico;
import dev.sauloaraujo.d5.framework.ui.AgregadoControladorAbstrato;
import dev.sauloaraujo.d5.framework.ui.Backend;

/** F06 - Publicação de postagens: o mural da sala (pesquisa), a página da postagem e as ações extras. */
@RestController
@RequestMapping(Backend.PREFIXO + "sala/postagem")
public class PostagemControlador extends
		AgregadoControladorAbstrato<PostagemIdentificador, Postagem, PostagemAutorizacoes, PostagemProjecao, PostagemConsulta> {
	private final PostagemServico servico;
	private final PostagemAplicacaoServico servicoAplicacao;

	public PostagemControlador(PostagemServico servico, PostagemAplicacaoServico servicoAplicacao) {
		super(servico, servicoAplicacao);
		this.servico = Objects.requireNonNull(servico);
		this.servicoAplicacao = Objects.requireNonNull(servicoAplicacao);
	}

	@GetMapping("{identificador}/visualizacao")
	public PostagemVisualizacao visualizacao(@PathVariable PostagemIdentificador identificador) {
		Objects.requireNonNull(identificador);
		return servicoAplicacao.visualizar(identificador);
	}

	/** Baixa o arquivo anexado (RN007 e RN008). */
	@GetMapping("{identificador}/anexo")
	public ResponseEntity<byte[]> anexo(@PathVariable PostagemIdentificador identificador) {
		Objects.requireNonNull(identificador);
		var anexo = servicoAplicacao.anexo(identificador);
		var disposicao = ContentDisposition.attachment().filename(anexo.nome(), StandardCharsets.UTF_8).build();
		MediaType tipo;
		try {
			tipo = MediaType.parseMediaType(anexo.tipoConteudo());
		} catch (IllegalArgumentException excecao) {
			tipo = MediaType.APPLICATION_OCTET_STREAM;
		}
		return ResponseEntity.ok().header(HttpHeaders.CONTENT_DISPOSITION, disposicao.toString()).contentType(tipo)
				.body(anexo.conteudo());
	}

	@PostMapping("{identificador}/fixar")
	public void fixar(@PathVariable PostagemIdentificador identificador) {
		Objects.requireNonNull(identificador);
		servico.fixar(identificador);
	}

	@PostMapping("{identificador}/desafixar")
	public void desafixar(@PathVariable PostagemIdentificador identificador) {
		Objects.requireNonNull(identificador);
		servico.desafixar(identificador);
	}

	@PostMapping("{identificador}/marcar-como-lido")
	public void marcarComoLido(@PathVariable PostagemIdentificador identificador) {
		Objects.requireNonNull(identificador);
		servico.marcarComoLido(identificador);
	}
}
