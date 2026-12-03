package br.com.ajudanois.ajudanois.dominio.selecao.historico;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import br.com.ajudanois.ajudanois.dominio.Autorizacao;
import br.com.ajudanois.ajudanois.dominio.Email;
import br.com.ajudanois.ajudanois.dominio.administrativo.materia.MateriaCodigo;
import br.com.ajudanois.ajudanois.dominio.selecao.historico.spi.IHistoricoAcademicoRepositorio;
import br.com.ajudanois.ajudanois.dominio.selecao.historico.spi.ILeitorPdf;
import dev.sauloaraujo.d5.framework.dominio.AgregadoInexistenteExcecao;
import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;
import dev.sauloaraujo.d5.framework.dominio.spi.NaoAutorizadoExcecao;
import io.cucumber.java.pt.Dado;
import io.cucumber.java.pt.Entao;
import io.cucumber.java.pt.Quando;

public final class HistoricoAcademicoStepDefinitions {
	private final Map<Email, HistoricoAcademico> historicos = new HashMap<>();
	private final Map<Email, String> matriculas = new HashMap<>();
	private final ISegurancaServico segurancaServico = mock(ISegurancaServico.class);
	private final IHistoricoAcademicoRepositorio repositorio = mock(IHistoricoAcademicoRepositorio.class);
	private final ILeitorPdf leitorPdf = mock(ILeitorPdf.class);
	private final HistoricoAcademicoServico servico = new HistoricoAcademicoServico(segurancaServico, repositorio,
			leitorPdf);
	private Email usuario = new Email("lucas@aluno.edu");
	private LocalDate hoje = LocalDate.now();
	private String textoPdf = "";
	private RuntimeException excecaoCapturada;

	public HistoricoAcademicoStepDefinitions() {
		when(segurancaServico.getUsuario()).thenAnswer(chamada -> usuario.toString());
		when(leitorPdf.lerTexto(any())).thenAnswer(chamada -> textoPdf);
		when(repositorio.existePorIdentificador(any()))
				.thenAnswer(chamada -> historicos.containsKey(chamada.<Email>getArgument(0)));
		when(repositorio.buscarPorIdentificador(any())).thenAnswer(chamada -> {
			var historico = historicos.get(chamada.<Email>getArgument(0));
			if (historico == null) {
				throw new AgregadoInexistenteExcecao("inexistente");
			}
			return historico;
		});
		when(repositorio.buscarMatricula(any()))
				.thenAnswer(chamada -> Optional.ofNullable(matriculas.get(chamada.<Email>getArgument(0))));
		when(repositorio.incluir(any())).thenAnswer(chamada -> {
			HistoricoAcademico historico = chamada.getArgument(0);
			historicos.put(historico.getAluno(), historico);
			return historico;
		});
		doAnswer(chamada -> {
			HistoricoAcademico historico = chamada.getArgument(0);
			historicos.put(historico.getAluno(), historico);
			return null;
		}).when(repositorio).alterar(any());
		doAnswer(chamada -> {
			historicos.remove(chamada.<Email>getArgument(0));
			return null;
		}).when(repositorio).excluir(any());
	}

	private void executar(Runnable acao) {
		try {
			acao.run();
		} catch (RuntimeException excecao) {
			excecaoCapturada = excecao;
		}
	}

	private HistoricoAcademico meuHistorico() {
		return historicos.get(usuario);
	}

	@Dado("que sou o aluno {string} com a matrícula {string}")
	public void que_sou_o_aluno(String email, String matricula) {
		usuario = new Email(email);
		matriculas.put(usuario, matricula);
		when(segurancaServico.possuiAutorizacao(Autorizacao.ALUNO.name())).thenReturn(true);
	}

	@Dado("que sou o professor {string}")
	public void que_sou_o_professor(String email) {
		usuario = new Email(email);
		when(segurancaServico.possuiAutorizacao(Autorizacao.ALUNO.name())).thenReturn(false);
	}

	@Dado("que hoje é {string}")
	@Dado("que hoje passa a ser {string}")
	@Quando("o semestre muda e hoje passa a ser {string}")
	public void que_hoje_e(String data) {
		hoje = LocalDate.parse(data);
	}

	@Dado("que o PDF enviado tem o texto:")
	public void que_o_pdf_tem_o_texto(String texto) {
		textoPdf = texto;
	}

	@Dado("que o PDF enviado não tem texto")
	public void que_o_pdf_nao_tem_texto() {
		textoPdf = " \n ";
	}

	@Dado("que enviei um histórico com a disciplina {string} {string} e média {string}")
	public void que_enviei_um_historico(String codigo, String nome, String media) {
		textoPdf = """
				HISTÓRICO ACADÊMICO
				Matrícula: %s
				Código Disciplina Média Situação
				%s %s %s Aprovado
				""".formatted(matriculas.get(usuario), codigo, nome, media);
		eu_envio_o_historico();
		assertNull(excecaoCapturada);
	}

	@Quando("eu envio o histórico")
	public void eu_envio_o_historico() {
		executar(() -> servico.enviar(new byte[] { 1 }, hoje.atTime(10, 0)));
	}

	@Quando("eu confirmo as disciplinas extraídas")
	public void eu_confirmo() {
		executar(() -> servico.confirmar(hoje));
	}

	@Quando("eu descarto o envio")
	public void eu_descarto() {
		executar(servico::descartar);
	}

	@Entao("o envio aguarda a minha conferência com as disciplinas:")
	public void o_envio_aguarda_conferencia(List<Map<String, String>> esperadas) {
		assertNull(excecaoCapturada);
		var disciplinas = meuHistorico().getPendente().orElseThrow().getDisciplinas();
		assertEquals(esperadas.size(), disciplinas.size());
		for (int indice = 0; indice < esperadas.size(); indice++) {
			var esperada = esperadas.get(indice);
			var disciplina = disciplinas.get(indice);
			assertEquals(esperada.get("codigo"), disciplina.getCodigo().toString());
			assertEquals(esperada.get("nome"), disciplina.getNome());
			assertEquals(new BigDecimal(esperada.get("media")), disciplina.getMedia());
		}
	}

	@Entao("o formato reconhecido é {string}")
	public void o_formato_reconhecido_e(String formato) {
		assertEquals(formato, meuHistorico().getPendente().orElseThrow().getFormato());
	}

	@Entao("não há envio aguardando a minha conferência")
	public void nao_ha_envio_pendente() {
		assertNull(excecaoCapturada);
		assertTrue(meuHistorico().getPendente().isEmpty());
	}

	@Entao("eu tenho histórico válido no semestre atual")
	public void tenho_historico_valido() {
		assertNull(excecaoCapturada);
		assertTrue(servico.valeNoSemestre(usuario, hoje));
	}

	@Entao("eu ainda não tenho histórico válido no semestre atual")
	public void nao_tenho_historico_valido() {
		assertFalse(servico.valeNoSemestre(usuario, hoje));
	}

	@Entao("a minha média na disciplina {string} é {string}")
	public void a_minha_media_e(String codigo, String media) {
		assertNull(excecaoCapturada);
		assertEquals(Optional.of(new BigDecimal(media)), meuHistorico().mediaNaDisciplina(new MateriaCodigo(codigo)));
	}

	@Entao("eu não tenho média na disciplina {string}")
	public void nao_tenho_media(String codigo) {
		assertTrue(meuHistorico().mediaNaDisciplina(new MateriaCodigo(codigo)).isEmpty());
	}

	@Entao("a ação é recusada por falta de autorização")
	public void recusada_por_autorizacao() {
		assertInstanceOf(NaoAutorizadoExcecao.class, excecaoCapturada);
	}

	@Entao("a ação é recusada com a mensagem {string}")
	public void recusada_com_mensagem(String mensagem) {
		assertNotNull(excecaoCapturada);
		assertEquals(mensagem, excecaoCapturada.getMessage());
	}
}
