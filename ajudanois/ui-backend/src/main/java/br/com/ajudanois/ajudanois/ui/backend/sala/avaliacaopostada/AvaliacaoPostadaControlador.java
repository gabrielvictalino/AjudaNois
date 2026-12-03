package br.com.ajudanois.ajudanois.ui.backend.sala.avaliacaopostada;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import org.apache.commons.lang3.Validate;
import org.jspecify.annotations.Nullable;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.com.ajudanois.ajudanois.aplicacao.sala.avaliacao.AcompanhamentoLido;
import br.com.ajudanois.ajudanois.aplicacao.sala.avaliacao.AvaliacaoAplicacaoServico;
import br.com.ajudanois.ajudanois.aplicacao.sala.avaliacao.PaginaPostar;
import br.com.ajudanois.ajudanois.aplicacao.sala.avaliacao.PaginaResposta;
import br.com.ajudanois.ajudanois.aplicacao.sala.avaliacaopostada.AvaliacaoPostadaAplicacaoServico;
import br.com.ajudanois.ajudanois.aplicacao.sala.avaliacaopostada.AvaliacaoPostadaConsulta;
import br.com.ajudanois.ajudanois.aplicacao.sala.avaliacaopostada.AvaliacaoPostadaProjecao;
import br.com.ajudanois.ajudanois.dominio.Email;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.SalaIdentificador;
import br.com.ajudanois.ajudanois.dominio.sala.avaliacaopostada.AvaliacaoPostada;
import br.com.ajudanois.ajudanois.dominio.sala.avaliacaopostada.AvaliacaoPostadaAutorizacoes;
import br.com.ajudanois.ajudanois.dominio.sala.avaliacaopostada.AvaliacaoPostadaIdentificador;
import br.com.ajudanois.ajudanois.dominio.sala.avaliacaopostada.AvaliacaoPostadaServico;
import br.com.ajudanois.ajudanois.dominio.sala.avaliacaopostada.NotaMonitor;
import dev.sauloaraujo.d5.framework.ui.AgregadoControladorAbstrato;
import dev.sauloaraujo.d5.framework.ui.Backend;
import jakarta.servlet.http.HttpServletRequest;

/**
 * F13 - avaliação postada pelo professor. O professor posta pela inclusão ({@code inclusao?sala=}) e
 * acompanha pela visualização; o aluno responde, edita, exclui e oculta as próprias respostas.
 */
@RestController
@RequestMapping(Backend.PREFIXO + "sala/avaliacao-postada")
public class AvaliacaoPostadaControlador extends
		AgregadoControladorAbstrato<AvaliacaoPostadaIdentificador, AvaliacaoPostada, AvaliacaoPostadaAutorizacoes, AvaliacaoPostadaProjecao, AvaliacaoPostadaConsulta> {
	public static final String SALA_NAO_INFORMADA = "Informe a sala";

	public record PedidoPostagem(String sala, String titulo, LocalDate prazo, @Nullable String instrucoes) {
	}

	public record PedidoNota(String monitor, int estrelas, String texto) {
		NotaMonitor nota() {
			return new NotaMonitor(new Email(monitor), estrelas, texto);
		}
	}

	public record PedidoResposta(List<PedidoNota> notas) {
	}

	public record PedidoMonitor(String monitor) {
	}

	public record Identificador(AvaliacaoPostadaIdentificador identificador) {
	}

	private final AvaliacaoPostadaServico servico;
	private final AvaliacaoAplicacaoServico avaliacaoAplicacao;
	private final HttpServletRequest requisicao;

	public AvaliacaoPostadaControlador(AvaliacaoPostadaServico servico,
			AvaliacaoPostadaAplicacaoServico servicoAplicacao, AvaliacaoAplicacaoServico avaliacaoAplicacao,
			HttpServletRequest requisicao) {
		super(servico, servicoAplicacao);
		this.servico = Objects.requireNonNull(servico);
		this.avaliacaoAplicacao = Objects.requireNonNull(avaliacaoAplicacao);
		this.requisicao = Objects.requireNonNull(requisicao);
	}

	/** Página "Postar avaliação" da sala informada em {@code ?sala=} (RN004). */
	@Override
	@GetMapping("inclusao")
	public PaginaPostar inclusao() {
		var sala = requisicao.getParameter("sala");
		Validate.isTrue(sala != null && !sala.isBlank(), SALA_NAO_INFORMADA);
		return avaliacaoAplicacao.paginaPostar(new SalaIdentificador(Objects.requireNonNull(sala)));
	}

	@PostMapping("postar")
	public Identificador postar(@RequestBody PedidoPostagem pedido) {
		Objects.requireNonNull(pedido);
		var avaliacao = servico.postar(new SalaIdentificador(pedido.sala()), pedido.titulo(), pedido.prazo(),
				Optional.ofNullable(pedido.instrucoes()));
		return new Identificador(avaliacao.getIdentificador().orElseThrow());
	}

	/** RN007: acompanhamento anônimo, para o professor da sala e a coordenação. */
	@GetMapping("{identificador}/visualizacao")
	public AcompanhamentoLido visualizacao(@PathVariable AvaliacaoPostadaIdentificador identificador) {
		return avaliacaoAplicacao.acompanhar(Objects.requireNonNull(identificador));
	}

	/** Página "Avaliar monitor" do aluno (RN006 e RN010). */
	@GetMapping("{identificador}/resposta")
	public PaginaResposta resposta(@PathVariable AvaliacaoPostadaIdentificador identificador) {
		return avaliacaoAplicacao.paginaResposta(Objects.requireNonNull(identificador));
	}

	@PostMapping("{identificador}/responder")
	public void responder(@PathVariable AvaliacaoPostadaIdentificador identificador,
			@RequestBody PedidoResposta pedido) {
		Objects.requireNonNull(pedido);
		servico.responder(Objects.requireNonNull(identificador),
				pedido.notas().stream().map(PedidoNota::nota).toList());
	}

	@PostMapping("{identificador}/editar-resposta")
	public void editarResposta(@PathVariable AvaliacaoPostadaIdentificador identificador,
			@RequestBody PedidoNota pedido) {
		servico.editarResposta(Objects.requireNonNull(identificador), Objects.requireNonNull(pedido).nota());
	}

	@PostMapping("{identificador}/excluir-resposta")
	public void excluirResposta(@PathVariable AvaliacaoPostadaIdentificador identificador,
			@RequestBody PedidoMonitor pedido) {
		servico.excluirResposta(Objects.requireNonNull(identificador),
				new Email(Objects.requireNonNull(pedido).monitor()));
	}

	@PostMapping("{identificador}/ocultar-resposta")
	public void ocultarResposta(@PathVariable AvaliacaoPostadaIdentificador identificador,
			@RequestBody PedidoMonitor pedido) {
		servico.ocultarResposta(Objects.requireNonNull(identificador),
				new Email(Objects.requireNonNull(pedido).monitor()));
	}
}
