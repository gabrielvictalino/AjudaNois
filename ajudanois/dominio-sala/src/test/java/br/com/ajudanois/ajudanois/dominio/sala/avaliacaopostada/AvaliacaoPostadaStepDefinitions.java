package br.com.ajudanois.ajudanois.dominio.sala.avaliacaopostada;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

import org.jspecify.annotations.Nullable;

import br.com.ajudanois.ajudanois.dominio.Autorizacao;
import br.com.ajudanois.ajudanois.dominio.Email;
import br.com.ajudanois.ajudanois.dominio.administrativo.materia.MateriaIdentificador;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.CodigoConvite;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.Sala;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.SalaArquivada;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.SalaIdentificador;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.spi.ISalaRepositorio;
import br.com.ajudanois.ajudanois.dominio.sala.EncerramentoNaSalaArquivada;
import br.com.ajudanois.ajudanois.dominio.sala.avaliacaopostada.spi.IAvaliacaoPostadaRepositorio;
import br.com.ajudanois.ajudanois.dominio.sala.chamada.spi.IChamadaRepositorio;
import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;
import dev.sauloaraujo.d5.framework.dominio.spi.NaoAutorizadoExcecao;
import io.cucumber.java.pt.Dado;
import io.cucumber.java.pt.Entao;
import io.cucumber.java.pt.Quando;

public final class AvaliacaoPostadaStepDefinitions {
	private static final SalaIdentificador SALA = new SalaIdentificador("1");
	private static final AvaliacaoPostadaIdentificador IDENTIFICADOR = new AvaliacaoPostadaIdentificador("1");

	private @Nullable Sala sala;
	private @Nullable AvaliacaoPostada avaliacao;
	private String usuario = "";

	private final ISegurancaServico segurancaServico = mock(ISegurancaServico.class);
	private final IAvaliacaoPostadaRepositorio repositorio = mock(IAvaliacaoPostadaRepositorio.class);
	private final ISalaRepositorio salaRepositorio = mock(ISalaRepositorio.class);
	private final AvaliacaoPostadaServico servico = new AvaliacaoPostadaServico(segurancaServico, repositorio,
			salaRepositorio);

	private @Nullable AcompanhamentoAvaliacao acompanhamento;
	private @Nullable RuntimeException excecao;

	public AvaliacaoPostadaStepDefinitions() {
		when(segurancaServico.getUsuario()).thenAnswer(chamada -> usuario);
		when(segurancaServico.possuiAutorizacao(any())).thenAnswer(chamada -> papel(usuario).name()
				.equals(chamada.getArgument(0)));
		when(salaRepositorio.existePorIdentificador(any())).thenAnswer(chamada -> SALA.equals(chamada.getArgument(0)));
		when(salaRepositorio.buscarPorIdentificador(any())).thenAnswer(chamada -> sala);

		when(repositorio.existePorIdentificador(any()))
				.thenAnswer(chamada -> avaliacao != null && IDENTIFICADOR.equals(chamada.getArgument(0)));
		when(repositorio.buscarPorIdentificador(any())).thenAnswer(chamada -> Objects.requireNonNull(avaliacao));
		when(repositorio.existePorSala(any())).thenAnswer(chamada -> avaliacao != null);
		when(repositorio.buscarPorSala(any())).thenAnswer(chamada -> Objects.requireNonNull(avaliacao));
		when(repositorio.incluir(any())).thenAnswer(chamada -> {
			AvaliacaoPostada nova = chamada.getArgument(0);
			avaliacao = comPrazo(nova, nova.getPrazo());
			return avaliacao;
		});
		doAnswer(chamada -> {
			avaliacao = chamada.getArgument(0);
			return null;
		}).when(repositorio).alterar(any());
	}

	private static Autorizacao papel(String email) {
		if (email.startsWith("coordenacao@")) {
			return Autorizacao.COORDENADOR;
		}
		return email.endsWith("@ajudanois.edu") ? Autorizacao.PROFESSOR : Autorizacao.ALUNO;
	}

	private static AvaliacaoPostada comPrazo(AvaliacaoPostada base, LocalDate prazo) {
		return new AvaliacaoPostada(Optional.of(IDENTIFICADOR), base.getSala(), base.getProfessor(), base.getTitulo(),
				prazo, base.getInstrucoes(), base.getPostadaEm(), base.getRespostas(), base.getEncerradaEm());
	}

	private void executar(Runnable acao) {
		try {
			acao.run();
			excecao = null;
		} catch (RuntimeException e) {
			excecao = e;
		}
	}

	private static NotaMonitor nota(String monitor, int estrelas) {
		return new NotaMonitor(new Email(monitor), estrelas, "Resposta com " + estrelas + " estrelas");
	}

	@Dado("a sala da avaliação postada, com a professora {string}, os monitores {string} e {string} e os alunos {string} e {string}")
	public void aSala(String professora, String monitor1, String monitor2, String aluno1, String aluno2) {
		sala = new Sala(Optional.of(SALA), "Algoritmos · Turma A", new MateriaIdentificador("1"), Optional.empty(),
				Set.of(new Email(professora)), Set.of(new Email(monitor1), new Email(monitor2)),
				Set.of(new Email(aluno1), new Email(aluno2)), 2, CodigoConvite.gerar(), Set.of(),
				new Email(professora), false, Optional.empty(), List.of());
	}

	@Dado("que a sala da avaliação postada foi arquivada")
	public void arquivada() {
		sala = Objects.requireNonNull(sala).arquivar();
		// F04 publica o arquivamento; o ouvinte da F13 encerra a avaliação aberta (RN012).
		new EncerramentoNaSalaArquivada(mock(IChamadaRepositorio.class), repositorio)
				.receber(new SalaArquivada(SALA, LocalDateTime.now()));
	}

	@Dado("que a sala da avaliação postada foi desarquivada")
	public void desarquivada() {
		sala = Objects.requireNonNull(sala).desarquivar();
	}

	@Dado("que {string} usa a avaliação postada")
	public void usa(String email) {
		usuario = email;
	}

	@Dado("que a avaliação postada da sala está aberta até daqui a {int} dias")
	public void postada(int dias) {
		avaliacao = new AvaliacaoPostada(Optional.of(IDENTIFICADOR), SALA,
				Objects.requireNonNull(sala).getProfessores().iterator().next(), "Avaliação do monitor",
				LocalDate.now().plusDays(dias), Optional.empty(), LocalDateTime.now().minusDays(20), List.of(),
				Optional.empty());
	}

	@Dado("que o prazo da avaliação postada já passou")
	public void prazoPassou() {
		avaliacao = comPrazo(Objects.requireNonNull(avaliacao), LocalDate.now().minusDays(1));
	}

	@Dado("que {string} respondeu {int} estrelas para {string} e {int} estrelas para {string}")
	public void respondeu(String aluno, int estrelas1, String monitor1, int estrelas2, String monitor2) {
		avaliacao = Objects.requireNonNull(avaliacao).responder(new Email(aluno),
				List.of(nota(monitor1, estrelas1), nota(monitor2, estrelas2)), LocalDateTime.now(), true);
	}

	@Dado("que a resposta sobre {string} foi excluída")
	public void respostaExcluida(String monitor) {
		avaliacao = Objects.requireNonNull(avaliacao).excluirResposta(new Email(usuario), new Email(monitor),
				LocalDateTime.now(), true);
	}

	@Dado("que a resposta sobre {string} foi editada para {int} estrelas")
	public void respostaEditada(String monitor, int estrelas) {
		avaliacao = Objects.requireNonNull(avaliacao).editarResposta(new Email(usuario), nota(monitor, estrelas),
				LocalDateTime.now(), true);
	}

	@Quando("é postada a avaliação {string} com prazo daqui a {int} dias")
	public void postar(String titulo, int dias) {
		executar(() -> servico.postar(SALA, titulo, LocalDate.now().plusDays(dias), Optional.empty()));
	}

	@Quando("são respondidas {int} estrelas para {string} e {int} estrelas para {string}")
	public void responder(int estrelas1, String monitor1, int estrelas2, String monitor2) {
		executar(() -> servico.responder(IDENTIFICADOR,
				List.of(nota(monitor1, estrelas1), nota(monitor2, estrelas2))));
	}

	@Quando("são respondidas {int} estrelas só para {string}")
	public void responderUm(int estrelas, String monitor) {
		executar(() -> servico.responder(IDENTIFICADOR, List.of(nota(monitor, estrelas))));
	}

	@Quando("a avaliação postada é acompanhada")
	public void acompanhar() {
		executar(() -> acompanhamento = servico.acompanhar(IDENTIFICADOR));
	}

	@Quando("a resposta sobre {string} é editada para {int} estrelas")
	public void editar(String monitor, int estrelas) {
		executar(() -> servico.editarResposta(IDENTIFICADOR, nota(monitor, estrelas)));
	}

	@Quando("a resposta sobre {string} é ocultada")
	public void ocultar(String monitor) {
		executar(() -> servico.ocultarResposta(IDENTIFICADOR, new Email(monitor)));
	}

	@Entao("a ação na avaliação postada é concluída")
	public void concluida() {
		assertNull(excecao, () -> "Exceção inesperada: " + excecao);
	}

	@Entao("a ação na avaliação postada é negada por falta de autorização")
	public void negada() {
		assertInstanceOf(NaoAutorizadoExcecao.class, excecao);
	}

	@Entao("a ação na avaliação postada é recusada com a mensagem {string}")
	public void recusada(String mensagem) {
		assertEquals(mensagem, Objects.requireNonNull(excecao).getMessage());
	}

	@Entao("a sala tem a avaliação postada {string}")
	public void temPostada(String titulo) {
		assertEquals(titulo, Objects.requireNonNull(avaliacao).getTitulo());
		assertTrue(servico.postadaNaSala(SALA));
	}

	@Entao("a avaliação postada tem {int} respostas")
	public void respostas(int quantidade) {
		assertEquals(quantidade, Objects.requireNonNull(avaliacao).getRespostas().size());
	}

	@Entao("a avaliação postada está {string}")
	public void situacao(String situacao) {
		assertEquals(situacao, servico.situacao(Objects.requireNonNull(avaliacao)).name());
	}

	@Entao("o acompanhamento mostra {int} de {int} alunos que responderam")
	public void respondentes(int respondentes, int alunos) {
		assertNull(excecao, () -> "Exceção inesperada: " + excecao);
		var atual = Objects.requireNonNull(acompanhamento);
		assertEquals(respondentes, atual.respondentes());
		assertEquals(alunos, atual.alunosAtivos());
	}

	@Entao("a média de {string} é {double} e a de {string} é {double}")
	public void medias(String monitor1, double media1, String monitor2, double media2) {
		var medias = Objects.requireNonNull(acompanhamento).medias();
		assertEquals(media1, medias.stream().filter(m -> m.monitor().equals(new Email(monitor1))).findFirst()
				.orElseThrow().media().orElseThrow(), 0.001);
		assertEquals(media2, medias.stream().filter(m -> m.monitor().equals(new Email(monitor2))).findFirst()
				.orElseThrow().media().orElseThrow(), 0.001);
	}

	@Entao("as {int} respostas aparecem como de {string}")
	public void anonimas(int quantidade, String autor) {
		var respostas = Objects.requireNonNull(acompanhamento).respostas();
		assertEquals(quantidade, respostas.size());
		respostas.forEach(resposta -> {
			assertEquals(autor, resposta.getAutorExibido());
			assertNotNull(resposta.getTexto());
			assertThrows(IllegalStateException.class, resposta::getAutor);
		});
	}

	@Entao("a resposta sobre {string} está oculta para o aluno")
	public void oculta(String monitor) {
		assertTrue(Objects.requireNonNull(avaliacao).respostaDe(new Email(usuario), new Email(monitor))
				.isOcultaDoAutor());
	}
}
