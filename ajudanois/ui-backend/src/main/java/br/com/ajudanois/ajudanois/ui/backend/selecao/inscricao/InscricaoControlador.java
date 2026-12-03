package br.com.ajudanois.ajudanois.ui.backend.selecao.inscricao;

import java.nio.charset.StandardCharsets;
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

import br.com.ajudanois.ajudanois.aplicacao.selecao.inscricao.FormularioInscricao;
import br.com.ajudanois.ajudanois.aplicacao.selecao.inscricao.InscricaoAplicacaoServico;
import br.com.ajudanois.ajudanois.aplicacao.selecao.inscricao.InscricaoConsulta;
import br.com.ajudanois.ajudanois.aplicacao.selecao.inscricao.InscricaoDetalhes;
import br.com.ajudanois.ajudanois.aplicacao.selecao.inscricao.InscricaoProjecao;
import br.com.ajudanois.ajudanois.aplicacao.selecao.inscricao.ProcessoDoAluno;
import br.com.ajudanois.ajudanois.dominio.selecao.inscricao.ArquivoResposta;
import br.com.ajudanois.ajudanois.dominio.selecao.inscricao.Inscricao;
import br.com.ajudanois.ajudanois.dominio.selecao.inscricao.InscricaoAutorizacoes;
import br.com.ajudanois.ajudanois.dominio.selecao.inscricao.InscricaoIdentificador;
import br.com.ajudanois.ajudanois.dominio.selecao.inscricao.InscricaoServico;
import br.com.ajudanois.ajudanois.dominio.selecao.inscricao.RespostaFormulario;
import br.com.ajudanois.ajudanois.dominio.selecao.processoseletivo.ProcessoSeletivoIdentificador;
import dev.sauloaraujo.d5.framework.ui.AgregadoControladorAbstrato;
import dev.sauloaraujo.d5.framework.ui.Backend;

/**
 * F03 - inscrição do aluno: processos abertos, formulário, inscrição, minha inscrição, cancelamento e
 * os PDFs enviados. Inclusão, alteração e exclusão genéricas ficam negadas pelas autorizações.
 */
@RestController
@RequestMapping(Backend.PREFIXO + "selecao/inscricao")
public class InscricaoControlador extends
		AgregadoControladorAbstrato<InscricaoIdentificador, Inscricao, InscricaoAutorizacoes, InscricaoProjecao, InscricaoConsulta> {
	public record DadosResposta(int pergunta, @Nullable List<String> valores) {
		RespostaFormulario paraResposta() {
			return new RespostaFormulario(pergunta, valores == null ? List.of() : valores);
		}
	}

	/** O PDF escolhido pelo aluno; o conteúdo chega em Base64 no JSON, como no envio do histórico. */
	public record DadosArquivo(int pergunta, String nome, byte[] conteudo) {
		ArquivoResposta paraArquivo() {
			return new ArquivoResposta(pergunta, nome, conteudo);
		}
	}

	public record DadosInscricao(ProcessoSeletivoIdentificador processo, int versaoFormulario,
			@Nullable List<DadosResposta> respostas, @Nullable List<DadosArquivo> arquivos) {
	}

	public record Identificador(InscricaoIdentificador identificador) {
	}

	private final InscricaoServico servico;
	private final InscricaoAplicacaoServico servicoAplicacao;

	public InscricaoControlador(InscricaoServico servico, InscricaoAplicacaoServico servicoAplicacao) {
		super(servico, servicoAplicacao);
		this.servico = Objects.requireNonNull(servico);
		this.servicoAplicacao = Objects.requireNonNull(servicoAplicacao);
	}

	@GetMapping("processos")
	public List<ProcessoDoAluno> processos(@RequestParam Optional<String> termo) {
		return servicoAplicacao.processos(Objects.requireNonNull(termo));
	}

	@GetMapping("formulario")
	public FormularioInscricao formulario(@RequestParam ProcessoSeletivoIdentificador processo) {
		return servicoAplicacao.formulario(Objects.requireNonNull(processo));
	}

	@PostMapping("inscrever")
	public Identificador inscrever(@RequestBody DadosInscricao dados) {
		Objects.requireNonNull(dados);
		var respostas = dados.respostas() == null ? List.<RespostaFormulario>of()
				: dados.respostas().stream().map(DadosResposta::paraResposta).toList();
		var arquivos = dados.arquivos() == null ? List.<ArquivoResposta>of()
				: dados.arquivos().stream().map(DadosArquivo::paraArquivo).toList();
		var inscricao = servico.inscrever(Objects.requireNonNull(dados.processo()), dados.versaoFormulario(), respostas,
				arquivos);
		return new Identificador(inscricao.getIdentificador().orElseThrow());
	}

	@GetMapping("{identificador}/visualizacao")
	public InscricaoDetalhes visualizacao(@PathVariable InscricaoIdentificador identificador) {
		return servicoAplicacao.visualizar(Objects.requireNonNull(identificador));
	}

	@PostMapping("{identificador}/cancelar")
	public void cancelar(@PathVariable InscricaoIdentificador identificador) {
		servico.cancelar(Objects.requireNonNull(identificador));
	}

	/** RN011: o PDF da resposta, aberto no navegador, para o aluno dono e para quem gerencia o processo. */
	@GetMapping("{identificador}/arquivo")
	public ResponseEntity<byte[]> arquivo(@PathVariable InscricaoIdentificador identificador,
			@RequestParam int pergunta) {
		var arquivo = servico.arquivo(Objects.requireNonNull(identificador), pergunta);
		var disposicao = ContentDisposition.inline().filename(arquivo.getNome(), StandardCharsets.UTF_8).build();
		return ResponseEntity.ok().contentType(MediaType.APPLICATION_PDF)
				.header(HttpHeaders.CONTENT_DISPOSITION, disposicao.toString()).body(arquivo.getConteudo());
	}
}
