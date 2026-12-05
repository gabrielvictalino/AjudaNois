package br.com.ajudanois.ajudanois.ui.backend.sala.entrega;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.List;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import br.com.ajudanois.ajudanois.aplicacao.sala.entrega.EntregaAplicacaoServico;
import br.com.ajudanois.ajudanois.aplicacao.sala.entrega.EntregaConsulta;
import br.com.ajudanois.ajudanois.aplicacao.sala.entrega.EntregaDetalhes;
import br.com.ajudanois.ajudanois.aplicacao.sala.entrega.EntregaProjecao;
import br.com.ajudanois.ajudanois.dominio.sala.entrega.Entrega;
import br.com.ajudanois.ajudanois.dominio.sala.entrega.EntregaAutorizacoes;
import br.com.ajudanois.ajudanois.dominio.sala.entrega.EntregaIdentificador;
import br.com.ajudanois.ajudanois.dominio.sala.entrega.EntregaServico;
import dev.sauloaraujo.d5.framework.ui.AgregadoControladorAbstrato;
import dev.sauloaraujo.d5.framework.ui.Backend;

/**
 * F05 - Gerenciamento de atividades: a entrega do aluno vista por ele e por quem gerencia, a correção (RN007 e RN008) e
 * o PDF enviado. A entrega nasce pela atividade ({@code sala/atividade/{id}/entregar}).
 */
@RestController
@RequestMapping(Backend.PREFIXO + "sala/entrega")
public class EntregaControlador extends AgregadoControladorAbstrato<EntregaIdentificador, Entrega,
		EntregaAutorizacoes, EntregaProjecao, EntregaConsulta> {
	/** Pontos de uma questão, pela posição começando em 0. */
	public record PontosQuestao(int questao, BigDecimal pontos) {
	}

	public record DadosCorrecao(List<PontosQuestao> pontos, @Nullable String comentario) {
	}

	private final EntregaServico servico;
	private final EntregaAplicacaoServico servicoAplicacao;

	public EntregaControlador(EntregaServico servico, EntregaAplicacaoServico servicoAplicacao) {
		super(servico, servicoAplicacao);
		this.servico = Objects.requireNonNull(servico);
		this.servicoAplicacao = Objects.requireNonNull(servicoAplicacao);
	}

	@GetMapping("{identificador}/visualizacao")
	public EntregaDetalhes visualizacao(@PathVariable EntregaIdentificador identificador) {
		return servicoAplicacao.visualizar(Objects.requireNonNull(identificador));
	}

	@PostMapping("{identificador}/corrigir")
	public void corrigir(@PathVariable EntregaIdentificador identificador, @RequestBody DadosCorrecao dados) {
		Objects.requireNonNull(dados);
		var pontos = new LinkedHashMap<Integer, BigDecimal>();
		dados.pontos().forEach(item -> pontos.put(item.questao(), item.pontos()));
		servico.corrigir(Objects.requireNonNull(identificador), pontos,
				Optional.ofNullable(dados.comentario()).filter(texto -> !texto.isBlank()));
	}

	/** O PDF de uma questão, pelo número começando em 1. */
	@GetMapping("{identificador}/arquivo")
	public ResponseEntity<byte[]> arquivo(@PathVariable EntregaIdentificador identificador,
			@RequestParam int questao) {
		var arquivo = servicoAplicacao.arquivo(Objects.requireNonNull(identificador), questao);
		var disposicao = ContentDisposition.inline().filename(arquivo.nome(), StandardCharsets.UTF_8).build();
		return ResponseEntity.ok().header(HttpHeaders.CONTENT_DISPOSITION, disposicao.toString())
				.contentType(MediaType.APPLICATION_PDF).body(arquivo.conteudo());
	}
}
