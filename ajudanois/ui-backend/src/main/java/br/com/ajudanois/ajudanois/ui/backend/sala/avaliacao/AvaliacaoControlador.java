package br.com.ajudanois.ajudanois.ui.backend.sala.avaliacao;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

import org.jspecify.annotations.Nullable;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import br.com.ajudanois.ajudanois.aplicacao.sala.avaliacao.AvaliacaoAplicacaoServico;
import br.com.ajudanois.ajudanois.aplicacao.sala.avaliacao.AvaliacoesLidas;
import br.com.ajudanois.ajudanois.aplicacao.sala.avaliacao.MinhaAvaliacao;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.SalaIdentificador;
import dev.sauloaraujo.d5.framework.ui.Backend;

/**
 * F13 - páginas que juntam as avaliações avulsas e as postadas: a leitura anônima do professor e da
 * coordenação ({@code pesquisa}) e as avaliações do próprio aluno ({@code minhas}).
 */
@RestController
@RequestMapping(Backend.PREFIXO + "sala/avaliacao")
public class AvaliacaoControlador {
	private final AvaliacaoAplicacaoServico servico;

	public AvaliacaoControlador(AvaliacaoAplicacaoServico servico) {
		this.servico = Objects.requireNonNull(servico);
	}

	@GetMapping("pesquisa")
	public AvaliacoesLidas pesquisa(@RequestParam(required = false) @Nullable String sala) {
		return servico.pesquisar(
				Optional.ofNullable(sala).filter(texto -> !texto.isBlank()).map(SalaIdentificador::new));
	}

	@GetMapping("minhas")
	public List<MinhaAvaliacao> minhas() {
		return servico.minhas();
	}
}
