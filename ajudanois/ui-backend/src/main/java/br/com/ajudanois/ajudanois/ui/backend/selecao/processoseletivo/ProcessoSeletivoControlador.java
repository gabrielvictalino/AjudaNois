package br.com.ajudanois.ajudanois.ui.backend.selecao.processoseletivo;

import java.math.BigDecimal;
import java.time.LocalDate;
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

import br.com.ajudanois.ajudanois.aplicacao.selecao.processoseletivo.CandidatoDetalhes;
import br.com.ajudanois.ajudanois.aplicacao.selecao.processoseletivo.FormularioDetalhes;
import br.com.ajudanois.ajudanois.aplicacao.selecao.processoseletivo.InscricoesDetalhes;
import br.com.ajudanois.ajudanois.aplicacao.selecao.processoseletivo.MateriaComSalas;
import br.com.ajudanois.ajudanois.aplicacao.selecao.processoseletivo.ProcessoSeletivoAplicacaoServico;
import br.com.ajudanois.ajudanois.aplicacao.selecao.processoseletivo.ProcessoSeletivoConsulta;
import br.com.ajudanois.ajudanois.aplicacao.selecao.processoseletivo.ProcessoSeletivoDetalhes;
import br.com.ajudanois.ajudanois.aplicacao.selecao.processoseletivo.ProcessoSeletivoProjecao;
import br.com.ajudanois.ajudanois.dominio.administrativo.materia.MateriaIdentificador;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.SalaIdentificador;
import br.com.ajudanois.ajudanois.dominio.selecao.historico.Semestre;
import br.com.ajudanois.ajudanois.dominio.selecao.inscricao.InscricaoIdentificador;
import br.com.ajudanois.ajudanois.dominio.selecao.processoseletivo.PeriodoInscricao;
import br.com.ajudanois.ajudanois.dominio.selecao.processoseletivo.Pergunta;
import br.com.ajudanois.ajudanois.dominio.selecao.processoseletivo.ProcessoSeletivo;
import br.com.ajudanois.ajudanois.dominio.selecao.processoseletivo.ProcessoSeletivoAutorizacoes;
import br.com.ajudanois.ajudanois.dominio.selecao.processoseletivo.ProcessoSeletivoIdentificador;
import br.com.ajudanois.ajudanois.dominio.selecao.processoseletivo.ProcessoSeletivoServico;
import br.com.ajudanois.ajudanois.dominio.selecao.processoseletivo.TipoPergunta;
import dev.sauloaraujo.d5.framework.ui.AgregadoControladorAbstrato;
import dev.sauloaraujo.d5.framework.ui.Backend;

/**
 * F02 - Gerenciar processo seletivo. O processo é criado e editado pelos dados do formulário de
 * cadastro ({@link DadosProcesso}); formulário de inscrição, avaliação e situação mudam pelas ações
 * próprias.
 */
@RestController
@RequestMapping(Backend.PREFIXO + "selecao/processo-seletivo")
public class ProcessoSeletivoControlador extends
		AgregadoControladorAbstrato<ProcessoSeletivoIdentificador, ProcessoSeletivo, ProcessoSeletivoAutorizacoes, ProcessoSeletivoProjecao, ProcessoSeletivoConsulta> {
	/** Dados do formulário de criação e edição. */
	public record DadosProcesso(String titulo, String materia, String semestre, int vagas, LocalDate inicio,
			LocalDate fim, List<String> salas, @Nullable BigDecimal notaMinima, @Nullable String descricao) {
		List<SalaIdentificador> identificadoresSalas() {
			return salas.stream().filter(texto -> !texto.isBlank()).map(SalaIdentificador::new).toList();
		}
	}

	public record Identificador(ProcessoSeletivoIdentificador identificador) {
	}

	public record DadosPergunta(String enunciado, TipoPergunta tipo, boolean obrigatoria,
			@Nullable List<String> opcoes) {
		Pergunta paraPergunta() {
			return new Pergunta(enunciado, tipo, obrigatoria, opcoes == null ? List.of() : opcoes);
		}
	}

	public record DadosFormulario(List<DadosPergunta> perguntas) {
	}

	public record DadosAprovacao(String inscricao, List<String> salas) {
	}

	public record DadosReprovacao(String inscricao) {
	}

	private final ProcessoSeletivoServico servico;
	private final ProcessoSeletivoAplicacaoServico servicoAplicacao;

	public ProcessoSeletivoControlador(ProcessoSeletivoServico servico,
			ProcessoSeletivoAplicacaoServico servicoAplicacao) {
		super(servico, servicoAplicacao);
		this.servico = Objects.requireNonNull(servico);
		this.servicoAplicacao = Objects.requireNonNull(servicoAplicacao);
	}

	@GetMapping("opcoes")
	public List<MateriaComSalas> opcoes() {
		return servicoAplicacao.opcoes();
	}

	@GetMapping("abertos")
	public List<ProcessoSeletivoProjecao> abertos() {
		return servicoAplicacao.abertos();
	}

	@PostMapping("criar")
	public Identificador criar(@RequestBody DadosProcesso dados) {
		Objects.requireNonNull(dados);
		var processo = servico.criar(dados.titulo(), new MateriaIdentificador(dados.materia()),
				Semestre.ler(dados.semestre()), dados.vagas(), new PeriodoInscricao(dados.inicio(), dados.fim()),
				dados.identificadoresSalas(), Optional.ofNullable(dados.notaMinima()),
				Optional.ofNullable(dados.descricao()));
		return new Identificador(processo.getIdentificador().orElseThrow());
	}

	@PostMapping("{identificador}/editar")
	public void editar(@PathVariable ProcessoSeletivoIdentificador identificador, @RequestBody DadosProcesso dados) {
		Objects.requireNonNull(dados);
		servico.editar(Objects.requireNonNull(identificador), dados.titulo(), new MateriaIdentificador(dados.materia()),
				Semestre.ler(dados.semestre()), dados.vagas(), new PeriodoInscricao(dados.inicio(), dados.fim()),
				dados.identificadoresSalas(), Optional.ofNullable(dados.notaMinima()),
				Optional.ofNullable(dados.descricao()));
	}

	@GetMapping("{identificador}/visualizacao")
	public ProcessoSeletivoDetalhes visualizacao(@PathVariable ProcessoSeletivoIdentificador identificador) {
		return servicoAplicacao.visualizar(Objects.requireNonNull(identificador));
	}

	@PostMapping("{identificador}/cancelar")
	public void cancelar(@PathVariable ProcessoSeletivoIdentificador identificador) {
		servico.cancelar(Objects.requireNonNull(identificador));
	}

	/** RN003: finaliza as inscrições antes do prazo, e o processo passa à avaliação. */
	@PostMapping("{identificador}/finalizar-inscricoes")
	public void finalizarInscricoes(@PathVariable ProcessoSeletivoIdentificador identificador) {
		servico.finalizarInscricoes(Objects.requireNonNull(identificador));
	}

	@PostMapping("{identificador}/finalizar")
	public void finalizar(@PathVariable ProcessoSeletivoIdentificador identificador) {
		servico.finalizar(Objects.requireNonNull(identificador));
	}

	@GetMapping("{identificador}/formulario")
	public FormularioDetalhes formulario(@PathVariable ProcessoSeletivoIdentificador identificador) {
		return servicoAplicacao.formulario(Objects.requireNonNull(identificador));
	}

	@PostMapping("{identificador}/salvar-formulario")
	public void salvarFormulario(@PathVariable ProcessoSeletivoIdentificador identificador,
			@RequestBody DadosFormulario dados) {
		Objects.requireNonNull(dados);
		servico.salvarFormulario(Objects.requireNonNull(identificador),
				dados.perguntas().stream().map(DadosPergunta::paraPergunta).toList());
	}

	@GetMapping("{identificador}/inscricoes")
	public InscricoesDetalhes inscricoes(@PathVariable ProcessoSeletivoIdentificador identificador) {
		return servicoAplicacao.inscricoes(Objects.requireNonNull(identificador));
	}

	@GetMapping("{identificador}/avaliacao")
	public CandidatoDetalhes avaliacao(@PathVariable ProcessoSeletivoIdentificador identificador,
			@RequestParam InscricaoIdentificador inscricao) {
		return servicoAplicacao.avaliacao(Objects.requireNonNull(identificador), Objects.requireNonNull(inscricao));
	}

	@PostMapping("{identificador}/aprovar")
	public void aprovar(@PathVariable ProcessoSeletivoIdentificador identificador, @RequestBody DadosAprovacao dados) {
		Objects.requireNonNull(dados);
		servico.aprovar(Objects.requireNonNull(identificador), new InscricaoIdentificador(dados.inscricao()),
				dados.salas().stream().map(SalaIdentificador::new).toList());
	}

	@PostMapping("{identificador}/reprovar")
	public void reprovar(@PathVariable ProcessoSeletivoIdentificador identificador,
			@RequestBody DadosReprovacao dados) {
		Objects.requireNonNull(dados);
		servico.reprovar(Objects.requireNonNull(identificador), new InscricaoIdentificador(dados.inscricao()));
	}
}
