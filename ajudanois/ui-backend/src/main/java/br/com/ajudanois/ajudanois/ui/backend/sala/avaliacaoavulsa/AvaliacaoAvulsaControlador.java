package br.com.ajudanois.ajudanois.ui.backend.sala.avaliacaoavulsa;

import java.util.Objects;

import org.apache.commons.lang3.Validate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.com.ajudanois.ajudanois.aplicacao.sala.avaliacao.AvaliacaoAplicacaoServico;
import br.com.ajudanois.ajudanois.aplicacao.sala.avaliacao.PaginaAvaliar;
import br.com.ajudanois.ajudanois.aplicacao.sala.avaliacaoavulsa.AvaliacaoAvulsaAplicacaoServico;
import br.com.ajudanois.ajudanois.aplicacao.sala.avaliacaoavulsa.AvaliacaoAvulsaConsulta;
import br.com.ajudanois.ajudanois.aplicacao.sala.avaliacaoavulsa.AvaliacaoAvulsaProjecao;
import br.com.ajudanois.ajudanois.dominio.Email;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.SalaIdentificador;
import br.com.ajudanois.ajudanois.dominio.sala.avaliacaoavulsa.AvaliacaoAvulsa;
import br.com.ajudanois.ajudanois.dominio.sala.avaliacaoavulsa.AvaliacaoAvulsaAutorizacoes;
import br.com.ajudanois.ajudanois.dominio.sala.avaliacaoavulsa.AvaliacaoAvulsaIdentificador;
import br.com.ajudanois.ajudanois.dominio.sala.avaliacaoavulsa.AvaliacaoAvulsaServico;
import dev.sauloaraujo.d5.framework.ui.AgregadoControladorAbstrato;
import dev.sauloaraujo.d5.framework.ui.Backend;
import jakarta.servlet.http.HttpServletRequest;

/**
 * F13 - avaliação avulsa do monitor. A inclusão é a aba "Avaliar" da sala ({@code inclusao?sala=}); a
 * alteração e a exclusão (que só marca como excluída) são do próprio aluno.
 */
@RestController
@RequestMapping(Backend.PREFIXO + "sala/avaliacao-avulsa")
public class AvaliacaoAvulsaControlador extends
		AgregadoControladorAbstrato<AvaliacaoAvulsaIdentificador, AvaliacaoAvulsa, AvaliacaoAvulsaAutorizacoes, AvaliacaoAvulsaProjecao, AvaliacaoAvulsaConsulta> {
	public static final String SALA_NAO_INFORMADA = "Informe a sala";

	public record PedidoEnvio(String sala, String monitor, String texto) {
	}

	public record PedidoEdicao(String texto) {
	}

	public record Identificador(AvaliacaoAvulsaIdentificador identificador) {
	}

	private final AvaliacaoAvulsaServico servico;
	private final AvaliacaoAplicacaoServico avaliacaoAplicacao;
	private final HttpServletRequest requisicao;

	public AvaliacaoAvulsaControlador(AvaliacaoAvulsaServico servico, AvaliacaoAvulsaAplicacaoServico servicoAplicacao,
			AvaliacaoAplicacaoServico avaliacaoAplicacao, HttpServletRequest requisicao) {
		super(servico, servicoAplicacao);
		this.servico = Objects.requireNonNull(servico);
		this.avaliacaoAplicacao = Objects.requireNonNull(avaliacaoAplicacao);
		this.requisicao = Objects.requireNonNull(requisicao);
	}

	/** Aba "Avaliar" da sala informada em {@code ?sala=}: monitores, limite do mês e avaliação postada. */
	@Override
	@GetMapping("inclusao")
	public PaginaAvaliar inclusao() {
		var sala = requisicao.getParameter("sala");
		Validate.isTrue(sala != null && !sala.isBlank(), SALA_NAO_INFORMADA);
		return avaliacaoAplicacao.paginaAvaliar(new SalaIdentificador(Objects.requireNonNull(sala)));
	}

	@PostMapping("enviar")
	public Identificador enviar(@RequestBody PedidoEnvio pedido) {
		Objects.requireNonNull(pedido);
		var avaliacao = servico.enviar(new SalaIdentificador(pedido.sala()), new Email(pedido.monitor()),
				pedido.texto());
		return new Identificador(avaliacao.getIdentificador().orElseThrow());
	}

	@PostMapping("{identificador}/editar")
	public void editar(@PathVariable AvaliacaoAvulsaIdentificador identificador, @RequestBody PedidoEdicao pedido) {
		servico.editar(Objects.requireNonNull(identificador), Objects.requireNonNull(pedido).texto());
	}

	@PostMapping("{identificador}/ocultar")
	public void ocultar(@PathVariable AvaliacaoAvulsaIdentificador identificador) {
		servico.ocultar(Objects.requireNonNull(identificador));
	}
}
