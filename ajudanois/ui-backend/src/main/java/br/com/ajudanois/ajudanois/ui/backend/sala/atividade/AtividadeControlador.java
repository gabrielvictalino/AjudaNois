package br.com.ajudanois.ajudanois.ui.backend.sala.atividade;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import org.jspecify.annotations.Nullable;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import br.com.ajudanois.ajudanois.aplicacao.sala.atividade.AcompanhamentoAtividade;
import br.com.ajudanois.ajudanois.aplicacao.sala.atividade.AtividadeAplicacaoServico;
import br.com.ajudanois.ajudanois.aplicacao.sala.atividade.AtividadeConsulta;
import br.com.ajudanois.ajudanois.aplicacao.sala.atividade.AtividadeDetalhes;
import br.com.ajudanois.ajudanois.aplicacao.sala.atividade.AtividadeEdicao;
import br.com.ajudanois.ajudanois.aplicacao.sala.atividade.AtividadeProjecao;
import br.com.ajudanois.ajudanois.aplicacao.sala.atividade.AtividadesDaSala;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.SalaIdentificador;
import br.com.ajudanois.ajudanois.dominio.sala.atividade.Atividade;
import br.com.ajudanois.ajudanois.dominio.sala.atividade.AtividadeAutorizacoes;
import br.com.ajudanois.ajudanois.dominio.sala.atividade.AtividadeIdentificador;
import br.com.ajudanois.ajudanois.dominio.sala.atividade.AtividadeServico;
import br.com.ajudanois.ajudanois.dominio.sala.atividade.Questao;
import br.com.ajudanois.ajudanois.dominio.sala.atividade.RegraAtraso;
import br.com.ajudanois.ajudanois.dominio.sala.atividade.TipoPenalidade;
import br.com.ajudanois.ajudanois.dominio.sala.atividade.TipoQuestao;
import br.com.ajudanois.ajudanois.dominio.sala.entrega.ArquivoPdf;
import br.com.ajudanois.ajudanois.dominio.sala.entrega.EntregaIdentificador;
import br.com.ajudanois.ajudanois.dominio.sala.entrega.EntregaServico;
import br.com.ajudanois.ajudanois.dominio.sala.entrega.RespostaQuestao;
import dev.sauloaraujo.d5.framework.ui.AgregadoControladorAbstrato;
import dev.sauloaraujo.d5.framework.dominio.spi.NaoAutorizadoExcecao;
import dev.sauloaraujo.d5.framework.ui.Backend;
import dev.sauloaraujo.d5.framework.ui.IAgregadoRecurso;

/**
 * F05 - Gerenciamento de atividades. A atividade é publicada e editada pelos dados do formulário ({@link DadosAtividade}):
 * o autor, a sala e as datas de publicação e edição são do sistema. A entrega do aluno chega por
 * {@link DadosEntrega}, com o PDF em base64.
 */
@RestController
@RequestMapping(Backend.PREFIXO + "sala/atividade")
public class AtividadeControlador extends AgregadoControladorAbstrato<AtividadeIdentificador, Atividade,
		AtividadeAutorizacoes, AtividadeProjecao, AtividadeConsulta> {
	public record DadosQuestao(String enunciado, TipoQuestao tipo, BigDecimal pontos, @Nullable List<String> opcoes,
			@Nullable List<Integer> gabarito) {
		Questao converter() {
			return new Questao(enunciado, tipo, pontos, opcoes == null ? List.of() : opcoes,
					gabarito == null ? java.util.Set.of() : new LinkedHashSet<>(gabarito));
		}
	}

	public record DadosAtraso(boolean aceita, @Nullable TipoPenalidade penalidade,
			@Nullable Integer percentualPorDia, @Nullable BigDecimal notaMaxima, @Nullable LocalDateTime prazoFinal) {
		RegraAtraso converter() {
			if (!aceita) {
				return RegraAtraso.naoAceita();
			}
			return new RegraAtraso(true, penalidade == null ? TipoPenalidade.NENHUMA : penalidade,
					Optional.ofNullable(percentualPorDia), Optional.ofNullable(notaMaxima),
					Optional.ofNullable(prazoFinal));
		}
	}

	public record DadosAtividade(@Nullable String sala, String titulo, @Nullable String instrucoes,
			LocalDateTime prazo, List<DadosQuestao> questoes, @Nullable DadosAtraso atraso) {
		Optional<String> instrucoesInformadas() {
			return Optional.ofNullable(instrucoes).filter(texto -> !texto.isBlank());
		}

		List<Questao> questoesConvertidas() {
			return questoes.stream().map(DadosQuestao::converter).toList();
		}

		RegraAtraso regra() {
			return atraso == null ? RegraAtraso.naoAceita() : atraso.converter();
		}
	}

	public record DadosArquivo(String nome, @Nullable String tipoConteudo, String conteudo) {
	}

	public record DadosResposta(@Nullable List<Integer> marcadas, @Nullable String texto,
			@Nullable DadosArquivo arquivo) {
		RespostaQuestao converter() {
			if (arquivo != null) {
				return RespostaQuestao.dePdf(new ArquivoPdf(arquivo.nome(), decodificar(arquivo.conteudo())));
			}
			if (marcadas != null && !marcadas.isEmpty()) {
				return RespostaQuestao.deMarcar(new LinkedHashSet<>(marcadas));
			}
			return RespostaQuestao.deTexto(texto == null ? "" : texto);
		}
	}

	public record DadosEntrega(List<DadosResposta> respostas) {
	}

	public record Identificador(AtividadeIdentificador identificador) {
	}

	public record IdentificadorEntrega(EntregaIdentificador identificador) {
	}

	public static final String ARQUIVO_INVALIDO = "O arquivo enviado não pôde ser lido";

	private final AtividadeServico servico;
	private final AtividadeAplicacaoServico servicoAplicacao;
	private final EntregaServico entregaServico;

	public AtividadeControlador(AtividadeServico servico, AtividadeAplicacaoServico servicoAplicacao,
			EntregaServico entregaServico) {
		super(servico, servicoAplicacao);
		this.servico = Objects.requireNonNull(servico);
		this.servicoAplicacao = Objects.requireNonNull(servicoAplicacao);
		this.entregaServico = Objects.requireNonNull(entregaServico);
	}

	private static byte[] decodificar(String conteudo) {
		try {
			var base64 = conteudo.contains(",") ? conteudo.substring(conteudo.indexOf(',') + 1) : conteudo;
			return Base64.getDecoder().decode(base64);
		} catch (IllegalArgumentException excecao) {
			throw new IllegalArgumentException(ARQUIVO_INVALIDO, excecao);
		}
	}

	/**
	 * A atividade inteira, com o gabarito, só para quem gerencia (RN013): o aluno vê a atividade pela
	 * {@link #visualizacao(AtividadeIdentificador)}, sem o gabarito.
	 */
	@Override
	protected IAgregadoRecurso<Atividade, AtividadeAutorizacoes> alteracao(Atividade agregado,
			AtividadeAutorizacoes autorizacoes) {
		if (!Objects.requireNonNull(autorizacoes).getGerenciar()) {
			throw new NaoAutorizadoExcecao(AtividadeAplicacaoServico.NAO_AUTORIZADO);
		}
		return super.alteracao(agregado, autorizacoes);
	}

	@GetMapping("sala")
	public AtividadesDaSala daSala(@RequestParam SalaIdentificador sala) {
		return servicoAplicacao.daSala(Objects.requireNonNull(sala));
	}

	@PostMapping("publicar")
	public Identificador publicar(@RequestBody DadosAtividade dados) {
		Objects.requireNonNull(dados);
		var sala = Optional.ofNullable(dados.sala()).filter(texto -> !texto.isBlank())
				.orElseThrow(() -> new IllegalArgumentException(AtividadeAplicacaoServico.SALA_OBRIGATORIA));
		var atividade = servico.publicar(new SalaIdentificador(sala), dados.titulo(), dados.instrucoesInformadas(),
				dados.prazo(), dados.questoesConvertidas(), dados.regra());
		return new Identificador(atividade.getIdentificador().orElseThrow());
	}

	@GetMapping("{identificador}/visualizacao")
	public AtividadeDetalhes visualizacao(@PathVariable AtividadeIdentificador identificador) {
		return servicoAplicacao.visualizar(Objects.requireNonNull(identificador));
	}

	@GetMapping("{identificador}/edicao")
	public AtividadeEdicao edicao(@PathVariable AtividadeIdentificador identificador) {
		return servicoAplicacao.edicao(Objects.requireNonNull(identificador));
	}

	@PostMapping("{identificador}/editar")
	public void editar(@PathVariable AtividadeIdentificador identificador, @RequestBody DadosAtividade dados) {
		Objects.requireNonNull(dados);
		servico.editar(Objects.requireNonNull(identificador), dados.titulo(), dados.instrucoesInformadas(),
				dados.prazo(), dados.questoesConvertidas(), dados.regra());
	}

	@GetMapping("{identificador}/acompanhamento")
	public AcompanhamentoAtividade acompanhamento(@PathVariable AtividadeIdentificador identificador) {
		return servicoAplicacao.acompanhamento(Objects.requireNonNull(identificador));
	}

	@PostMapping("{identificador}/entregar")
	public IdentificadorEntrega entregar(@PathVariable AtividadeIdentificador identificador,
			@RequestBody DadosEntrega dados) {
		var respostas = Objects.requireNonNull(dados).respostas().stream().map(DadosResposta::converter).toList();
		var entrega = entregaServico.entregar(Objects.requireNonNull(identificador), respostas);
		return new IdentificadorEntrega(entrega.getIdentificador().orElseThrow());
	}
}
