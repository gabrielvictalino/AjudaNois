package br.com.ajudanois.ajudanois.ui.backend.selecao.historico;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

import org.jspecify.annotations.Nullable;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.com.ajudanois.ajudanois.aplicacao.selecao.historico.HistoricoAcademicoAplicacaoServico;
import br.com.ajudanois.ajudanois.aplicacao.selecao.historico.HistoricoAcademicoConsulta;
import br.com.ajudanois.ajudanois.aplicacao.selecao.historico.HistoricoAcademicoProjecao;
import br.com.ajudanois.ajudanois.dominio.Email;
import br.com.ajudanois.ajudanois.dominio.selecao.historico.EnvioHistorico;
import br.com.ajudanois.ajudanois.dominio.selecao.historico.HistoricoAcademico;
import br.com.ajudanois.ajudanois.dominio.selecao.historico.HistoricoAcademicoAutorizacoes;
import br.com.ajudanois.ajudanois.dominio.selecao.historico.HistoricoAcademicoServico;
import br.com.ajudanois.ajudanois.dominio.selecao.historico.Semestre;
import dev.sauloaraujo.d5.framework.ui.AgregadoControladorAbstrato;
import dev.sauloaraujo.d5.framework.ui.Backend;

/**
 * Histórico acadêmico do aluno (F03): visualização, envio do PDF e conferência das disciplinas
 * extraídas. Inclusão, alteração, exclusão e pesquisa genéricas ficam negadas pelas autorizações.
 */
@RestController
@RequestMapping(Backend.PREFIXO + "selecao/historico-academico")
public class HistoricoAcademicoControlador extends
		AgregadoControladorAbstrato<Email, HistoricoAcademico, HistoricoAcademicoAutorizacoes, HistoricoAcademicoProjecao, HistoricoAcademicoConsulta> {
	/** O PDF escolhido pelo aluno; o conteúdo chega em Base64 no JSON. */
	public record PedidoEnvio(@Nullable String nomeArquivo, byte[] conteudo) {
	}

	public record DisciplinaRecurso(String codigo, String nome, BigDecimal media) {
	}

	public record EnvioRecurso(String semestre, LocalDateTime enviadoEm, String formato,
			List<DisciplinaRecurso> disciplinas) {
		static EnvioRecurso de(EnvioHistorico envio) {
			var disciplinas = envio.getDisciplinas().stream().map(disciplina -> new DisciplinaRecurso(
					disciplina.getCodigo().toString(), disciplina.getNome(), disciplina.getMedia())).toList();
			return new EnvioRecurso(envio.getSemestre().toString(), envio.getEnviadoEm(), envio.getFormato(),
					disciplinas);
		}
	}

	/**
	 * O que a página do histórico mostra: o semestre atual, se o histórico confirmado vale nele (RN001),
	 * o envio confirmado e o que aguarda conferência, quando existem.
	 */
	public record HistoricoRecurso(String semestreAtual, boolean valeNoSemestreAtual,
			@Nullable EnvioRecurso confirmado, @Nullable EnvioRecurso pendente) {
	}

	private final HistoricoAcademicoServico servico;

	public HistoricoAcademicoControlador(HistoricoAcademicoServico servico,
			HistoricoAcademicoAplicacaoServico servicoAplicacao) {
		super(servico, servicoAplicacao);
		this.servico = Objects.requireNonNull(servico);
	}

	@GetMapping("visualizacao")
	public HistoricoRecurso visualizacao() {
		var semestreAtual = Semestre.de(LocalDate.now());
		var historico = servico.buscarDoAluno();
		return new HistoricoRecurso(semestreAtual.toString(),
				historico.map(atual -> atual.valeNoSemestre(semestreAtual)).orElse(false),
				historico.flatMap(HistoricoAcademico::getConfirmado).map(EnvioRecurso::de).orElse(null),
				historico.flatMap(HistoricoAcademico::getPendente).map(EnvioRecurso::de).orElse(null));
	}

	/** RN002 a RN004: devolve as disciplinas extraídas, que aguardam a conferência (RN005). */
	@PostMapping("enviar")
	public EnvioRecurso enviar(@RequestBody PedidoEnvio pedido) {
		Objects.requireNonNull(pedido);
		var historico = servico.enviar(Objects.requireNonNull(pedido.conteudo(), HistoricoAcademicoServico.ARQUIVO_VAZIO),
				LocalDateTime.now());
		return EnvioRecurso.de(historico.getPendente().orElseThrow());
	}

	@PostMapping("confirmar")
	public void confirmar() {
		servico.confirmar(LocalDate.now());
	}

	@PostMapping("descartar")
	public void descartar() {
		servico.descartar();
	}
}
