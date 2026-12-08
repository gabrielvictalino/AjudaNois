package br.com.ajudanois.ajudanois.infraestrutura.selecao.inscricao;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import br.com.ajudanois.ajudanois.dominio.Email;
import br.com.ajudanois.ajudanois.dominio.selecao.inscricao.ArquivoResposta;
import br.com.ajudanois.ajudanois.dominio.selecao.inscricao.Inscricao;
import br.com.ajudanois.ajudanois.dominio.selecao.inscricao.RespostaFormulario;
import br.com.ajudanois.ajudanois.dominio.selecao.inscricao.SituacaoInscricao;
import br.com.ajudanois.ajudanois.dominio.selecao.processoseletivo.Formulario;
import br.com.ajudanois.ajudanois.dominio.selecao.processoseletivo.Pergunta;
import br.com.ajudanois.ajudanois.dominio.selecao.processoseletivo.ProcessoSeletivoIdentificador;
import br.com.ajudanois.ajudanois.dominio.selecao.processoseletivo.TipoPergunta;

@DataJpaTest
class InscricaoRepositorioTest {
	private static final ProcessoSeletivoIdentificador PROCESSO = new ProcessoSeletivoIdentificador("1");
	private static final ProcessoSeletivoIdentificador OUTRO = new ProcessoSeletivoIdentificador("2");
	private static final Email LUCAS = new Email("lucas@aluno.edu");
	private static final Formulario FORMULARIO = Formulario.vazio()
			.salvar(List.of(new Pergunta("Por que quer ser monitor?", TipoPergunta.TEXTO_LONGO, true, List.of()),
					new Pergunta("Carta", TipoPergunta.ENVIO_ARQUIVO, false, List.of())));
	private static final byte[] PDF = "%PDF-1.7 carta".getBytes(StandardCharsets.US_ASCII);

	@Autowired
	private IInscricaoRepositorioJpa repositorioJpa;

	@Autowired
	private IArquivoRespostaRepositorioJpa arquivoRepositorioJpa;

	private InscricaoRepositorio repositorio;

	@BeforeEach
	void configurar() {
		repositorio = new InscricaoRepositorio(repositorioJpa, arquivoRepositorioJpa);
	}

	private Inscricao inscrever(ProcessoSeletivoIdentificador processo, LocalDateTime momento,
			List<ArquivoResposta> arquivos) {
		var inscricao = repositorio.incluir(Inscricao.nova(processo, LUCAS, FORMULARIO,
				List.of(new RespostaFormulario(1, List.of("Gosto de ensinar"))), arquivos, momento, Optional.of(10)));
		repositorio.guardarArquivos(inscricao.getIdentificador().orElseThrow(), arquivos);
		return inscricao;
	}

	@Test
	void guardaOArquivoEDevolveARespostaComONome() {
		var arquivo = new ArquivoResposta(2, "carta.pdf", PDF);
		var inscricao = inscrever(PROCESSO, LocalDateTime.of(2027, 2, 10, 9, 0), List.of(arquivo));
		var identificador = inscricao.getIdentificador().orElseThrow();

		var guardado = repositorio.buscarArquivo(identificador, 2).orElseThrow();
		assertEquals("carta.pdf", guardado.getNome());
		assertArrayEquals(PDF, guardado.getConteudo());
		assertTrue(repositorio.buscarArquivo(identificador, 1).isEmpty());
		assertEquals(List.of(new RespostaFormulario(1, List.of("Gosto de ensinar")),
				new RespostaFormulario(2, List.of("carta.pdf"))),
				repositorio.buscarPorIdentificador(identificador).getRespostas());
	}

	@Test
	void reabrirSemArquivoTiraOArquivoAnterior() {
		var inscricao = inscrever(PROCESSO, LocalDateTime.of(2027, 2, 10, 9, 0),
				List.of(new ArquivoResposta(2, "carta.pdf", PDF)));
		var identificador = inscricao.getIdentificador().orElseThrow();
		repositorio.alterar(inscricao.cancelar());
		var reaberta = repositorio.buscarPorIdentificador(identificador).reabrir(FORMULARIO,
				List.of(new RespostaFormulario(1, List.of("Mudei de ideia"))), List.of(),
				LocalDateTime.of(2027, 2, 11, 9, 0), Optional.of(15));
		repositorio.alterar(reaberta);
		repositorio.guardarArquivos(identificador, List.of());

		assertTrue(repositorio.buscarArquivo(identificador, 2).isEmpty());
		assertEquals(SituacaoInscricao.INSCRITA, repositorio.buscarPorIdentificador(identificador).getSituacao());
		assertEquals(Optional.of(10), inscricao.getHorasMonitoria());
		assertEquals(Optional.of(15), repositorio.buscarPorIdentificador(identificador).getHorasMonitoria());
	}

	@Test
	void buscaAsInscricoesDoAlunoDaMaisRecente() {
		inscrever(PROCESSO, LocalDateTime.of(2027, 1, 3, 9, 0), List.of());
		inscrever(OUTRO, LocalDateTime.of(2027, 2, 10, 9, 0), List.of());

		var doAluno = repositorio.doAluno(LUCAS);
		assertEquals(List.of(OUTRO, PROCESSO), doAluno.stream().map(Inscricao::getProcesso).toList());
		assertTrue(repositorio.doAlunoNoProcesso(PROCESSO, LUCAS).isPresent());
		assertFalse(repositorio.doAlunoNoProcesso(PROCESSO, new Email("ana@aluno.edu")).isPresent());
	}
}
