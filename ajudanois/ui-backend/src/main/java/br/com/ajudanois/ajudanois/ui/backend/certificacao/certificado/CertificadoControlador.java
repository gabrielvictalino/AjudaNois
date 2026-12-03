package br.com.ajudanois.ajudanois.ui.backend.certificacao.certificado;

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

import br.com.ajudanois.ajudanois.aplicacao.certificacao.certificado.CertificadoAplicacaoServico;
import br.com.ajudanois.ajudanois.aplicacao.certificacao.certificado.CertificadoConsulta;
import br.com.ajudanois.ajudanois.aplicacao.certificacao.certificado.CertificadoDetalhes;
import br.com.ajudanois.ajudanois.aplicacao.certificacao.certificado.CertificadoProjecao;
import br.com.ajudanois.ajudanois.aplicacao.certificacao.certificado.VerificacaoCertificado;
import br.com.ajudanois.ajudanois.dominio.certificacao.certificado.Certificado;
import br.com.ajudanois.ajudanois.dominio.certificacao.certificado.CertificadoAutorizacoes;
import br.com.ajudanois.ajudanois.dominio.certificacao.certificado.CertificadoIdentificador;
import br.com.ajudanois.ajudanois.dominio.certificacao.certificado.CertificadoServico;
import br.com.ajudanois.ajudanois.dominio.certificacao.certificado.ResumoHoras;
import br.com.ajudanois.ajudanois.dominio.selecao.historico.Semestre;
import dev.sauloaraujo.d5.framework.ui.AgregadoControladorAbstrato;
import dev.sauloaraujo.d5.framework.ui.Backend;

/**
 * F08 - Certificados de monitoria. Pesquisar vem do D5; incluir, alterar e excluir são sempre
 * recusados, porque o certificado nasce da geração e muda só pelas ações abaixo.
 */
@RestController
@RequestMapping(Backend.PREFIXO + CertificadoControlador.CAMINHO)
public class CertificadoControlador extends
		AgregadoControladorAbstrato<CertificadoIdentificador, Certificado, CertificadoAutorizacoes, CertificadoProjecao, CertificadoConsulta> {
	public static final String CAMINHO = "certificacao/certificado";
	/** RN015: a verificação pública, liberada sem login na configuração de segurança. */
	public static final String VERIFICACAO = "verificacao";

	private final CertificadoServico servico;
	private final CertificadoAplicacaoServico servicoAplicacao;

	public CertificadoControlador(CertificadoServico servico, CertificadoAplicacaoServico servicoAplicacao) {
		super(servico, servicoAplicacao);
		this.servico = Objects.requireNonNull(servico);
		this.servicoAplicacao = Objects.requireNonNull(servicoAplicacao);
	}

	public record Gerados(int gerados) {
	}

	public record Aprovacao(@Nullable String observacao) {
	}

	public record Recusa(@Nullable String justificativa) {
	}

	public record NovaVersao(String identificador) {
	}

	@GetMapping("{identificador}/visualizacao")
	public CertificadoDetalhes visualizacao(@PathVariable CertificadoIdentificador identificador) {
		return servicoAplicacao.visualizar(identificador);
	}

	/** RN013: monitorias com horas já usadas e total de horas de quem está logado. */
	@GetMapping("resumo")
	public ResumoHoras resumo() {
		return servico.resumo();
	}

	@PostMapping("gerar")
	public Gerados gerar(@RequestParam String semestre) {
		return new Gerados(servico.gerarDoSemestre(Semestre.ler(semestre)));
	}

	@PostMapping("{identificador}/aprovar")
	public void aprovar(@PathVariable CertificadoIdentificador identificador, @RequestBody Aprovacao aprovacao) {
		servico.aprovar(identificador, Optional.ofNullable(aprovacao.observacao()));
	}

	@PostMapping("{identificador}/recusar")
	public void recusar(@PathVariable CertificadoIdentificador identificador, @RequestBody Recusa recusa) {
		servico.recusar(identificador, Objects.requireNonNullElse(recusa.justificativa(), ""));
	}

	@PostMapping("{identificador}/reabrir")
	public void reabrir(@PathVariable CertificadoIdentificador identificador) {
		servico.reabrir(identificador);
	}

	@PostMapping("{identificador}/reemitir")
	public NovaVersao reemitir(@PathVariable CertificadoIdentificador identificador) {
		return new NovaVersao(servico.reemitir(identificador).toString());
	}

	@PostMapping("{identificador}/cancelar")
	public void cancelar(@PathVariable CertificadoIdentificador identificador) {
		servico.cancelar(identificador);
	}

	/** RN014: o PDF, aberto no navegador, de onde pode ser baixado. */
	@GetMapping("{identificador}/pdf")
	public ResponseEntity<byte[]> pdf(@PathVariable CertificadoIdentificador identificador) {
		var conteudo = servicoAplicacao.pdf(identificador);
		return ResponseEntity.ok().contentType(MediaType.APPLICATION_PDF)
				.header(HttpHeaders.CONTENT_DISPOSITION,
						ContentDisposition.inline().filename(servicoAplicacao.nomeArquivo(identificador)).build()
								.toString())
				.body(conteudo);
	}

	/** RN015: sem login. */
	@GetMapping(VERIFICACAO)
	public VerificacaoCertificado verificacao(@RequestParam String codigo) {
		return servicoAplicacao.verificar(codigo);
	}
}
