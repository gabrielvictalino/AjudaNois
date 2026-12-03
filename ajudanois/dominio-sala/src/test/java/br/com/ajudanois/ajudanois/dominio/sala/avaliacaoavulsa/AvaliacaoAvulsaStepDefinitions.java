package br.com.ajudanois.ajudanois.dominio.sala.avaliacaoavulsa;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import org.jspecify.annotations.Nullable;

import br.com.ajudanois.ajudanois.dominio.Autorizacao;
import br.com.ajudanois.ajudanois.dominio.Email;
import br.com.ajudanois.ajudanois.dominio.administrativo.materia.MateriaIdentificador;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.CodigoConvite;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.Sala;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.SalaIdentificador;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.spi.ISalaRepositorio;
import br.com.ajudanois.ajudanois.dominio.sala.avaliacao.IAvaliacao;
import br.com.ajudanois.ajudanois.dominio.sala.avaliacaoavulsa.spi.IAvaliacaoAvulsaRepositorio;
import dev.sauloaraujo.d5.framework.dominio.AgregadoInexistenteExcecao;
import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;
import dev.sauloaraujo.d5.framework.dominio.spi.NaoAutorizadoExcecao;
import io.cucumber.java.pt.Dado;
import io.cucumber.java.pt.Entao;
import io.cucumber.java.pt.Quando;

public final class AvaliacaoAvulsaStepDefinitions {
	private static final SalaIdentificador SALA = new SalaIdentificador("1");

	private final Map<String, AvaliacaoAvulsa> avaliacoes = new LinkedHashMap<>();
	private int proximoIdentificador = 1;
	private @Nullable Sala sala;
	private String usuario = "";

	private final ISegurancaServico segurancaServico = mock(ISegurancaServico.class);
	private final IAvaliacaoAvulsaRepositorio repositorio = mock(IAvaliacaoAvulsaRepositorio.class);
	private final ISalaRepositorio salaRepositorio = mock(ISalaRepositorio.class);
	private final AvaliacaoAvulsaServico servico = new AvaliacaoAvulsaServico(segurancaServico, repositorio,
			salaRepositorio);

	private List<IAvaliacao> lidas = List.of();
	private @Nullable RuntimeException excecao;

	public AvaliacaoAvulsaStepDefinitions() {
		when(segurancaServico.getUsuario()).thenAnswer(chamada -> usuario);
		when(segurancaServico.possuiAutorizacao(any())).thenAnswer(chamada -> papel(usuario).name()
				.equals(chamada.getArgument(0)));
		when(salaRepositorio.existePorIdentificador(any())).thenAnswer(chamada -> SALA.equals(chamada.getArgument(0)));
		when(salaRepositorio.buscarPorIdentificador(any())).thenAnswer(chamada -> sala);

		when(repositorio.existePorIdentificador(any()))
				.thenAnswer(chamada -> avaliacoes.containsKey(chamada.getArgument(0).toString()));
		when(repositorio.buscarPorIdentificador(any())).thenAnswer(chamada -> {
			var avaliacao = avaliacoes.get(chamada.getArgument(0).toString());
			if (avaliacao == null) {
				throw new AgregadoInexistenteExcecao("inexistente");
			}
			return avaliacao;
		});
		when(repositorio.incluir(any())).thenAnswer(chamada -> {
			AvaliacaoAvulsa nova = chamada.getArgument(0);
			var identificador = new AvaliacaoAvulsaIdentificador(String.valueOf(proximoIdentificador++));
			var incluida = new AvaliacaoAvulsa(Optional.of(identificador), nova.getSala(), nova.getAutor(),
					nova.getMonitor(), nova.getTexto(), nova.getEnviadaEm(), nova.getEditadaEm(),
					nova.getExcluidaEm(), nova.isOcultaDoAutor());
			avaliacoes.put(identificador.toString(), incluida);
			return incluida;
		});
		doAnswer(chamada -> {
			AvaliacaoAvulsa avaliacao = chamada.getArgument(0);
			avaliacoes.put(avaliacao.getIdentificador().orElseThrow().toString(), avaliacao);
			return null;
		}).when(repositorio).alterar(any());
		when(repositorio.existeDoAutorNaSalaDesde(any(), any(), any())).thenAnswer(chamada -> {
			Email autor = chamada.getArgument(0);
			SalaIdentificador sala = chamada.getArgument(1);
			LocalDateTime desde = chamada.getArgument(2);
			return avaliacoes.values().stream().anyMatch(avaliacao -> avaliacao.getAutor().equals(autor)
					&& avaliacao.getSala().equals(sala) && !avaliacao.getEnviadaEm().isBefore(desde));
		});
		when(repositorio.daSala(any())).thenAnswer(chamada -> List.copyOf(avaliacoes.values()));
		when(repositorio.visiveisAoAutor(any())).thenAnswer(chamada -> avaliacoes.values().stream()
				.filter(avaliacao -> avaliacao.getAutor().equals(chamada.getArgument(0))
						&& !avaliacao.isOcultaDoAutor())
				.toList());
	}

	/** Papel pelo e-mail dos usuários de teste. */
	private static Autorizacao papel(String email) {
		if (email.startsWith("coordenacao@")) {
			return Autorizacao.COORDENADOR;
		}
		return email.endsWith("@ajudanois.edu") ? Autorizacao.PROFESSOR : Autorizacao.ALUNO;
	}

	private static Sala sala(String professora, String monitor, List<String> alunos, boolean arquivada) {
		return new Sala(Optional.of(SALA), "Algoritmos · Turma A", new MateriaIdentificador("1"), Optional.empty(),
				Set.of(new Email(professora)), Set.of(new Email(monitor)),
				Set.copyOf(alunos.stream().map(Email::new).toList()), 2, CodigoConvite.gerar(), Set.of(),
				new Email(professora), arquivada, Optional.empty(), List.of());
	}

	private void executar(Runnable acao) {
		try {
			acao.run();
			excecao = null;
		} catch (RuntimeException e) {
			excecao = e;
		}
	}

	private AvaliacaoAvulsa porTexto(String texto) {
		return avaliacoes.values().stream().filter(avaliacao -> avaliacao.getTexto().equals(texto)).findFirst()
				.orElseThrow();
	}

	@Dado("a sala da avaliação avulsa, com a professora {string}, o monitor {string} e os alunos {string} e {string}")
	public void aSala(String professora, String monitor, String aluno1, String aluno2) {
		sala = sala(professora, monitor, List.of(aluno1, aluno2), false);
	}

	@Dado("que a sala da avaliação avulsa foi arquivada")
	public void salaArquivada() {
		var atual = java.util.Objects.requireNonNull(sala);
		sala = atual.arquivar();
	}

	@Dado("que {string} usa a avaliação avulsa")
	public void usa(String email) {
		usuario = email;
	}

	@Dado("que {string} já enviou neste mês a avaliação avulsa {string}")
	public void jaEnviou(String aluno, String texto) {
		var identificador = new AvaliacaoAvulsaIdentificador(String.valueOf(proximoIdentificador++));
		avaliacoes.put(identificador.toString(), new AvaliacaoAvulsa(Optional.of(identificador), SALA,
				new Email(aluno), java.util.Objects.requireNonNull(sala).getMonitores().iterator().next(), texto,
				LocalDateTime.now(), Optional.empty(), Optional.empty(), false));
	}

	@Dado("que a avaliação avulsa {string} foi excluída pelo autor")
	public void foiExcluida(String texto) {
		var avaliacao = porTexto(texto);
		avaliacoes.put(avaliacao.getIdentificador().orElseThrow().toString(), avaliacao.excluir(LocalDateTime.now()));
	}

	@Dado("que a avaliação avulsa {string} foi ocultada pelo autor")
	public void foiOcultada(String texto) {
		var avaliacao = porTexto(texto);
		avaliacoes.put(avaliacao.getIdentificador().orElseThrow().toString(), avaliacao.ocultar());
	}

	@Quando("é enviada a avaliação avulsa do monitor {string} com o texto {string}")
	public void enviar(String monitor, String texto) {
		executar(() -> servico.enviar(SALA, new Email(monitor), texto));
	}

	@Quando("é enviada a avaliação avulsa do monitor {string} com um texto de {int} caracteres")
	public void enviarLongo(String monitor, int tamanho) {
		executar(() -> servico.enviar(SALA, new Email(monitor), "a".repeat(tamanho)));
	}

	@Quando("as avaliações avulsas da sala são lidas")
	public void ler() {
		executar(() -> lidas = servico.lerDaSala(SALA));
	}

	@Quando("a avaliação avulsa {string} é editada para {string}")
	public void editar(String texto, String novoTexto) {
		var identificador = porTexto(texto).getIdentificador().orElseThrow();
		executar(() -> servico.editar(identificador, novoTexto));
	}

	@Quando("a avaliação avulsa {string} é excluída")
	public void excluir(String texto) {
		var identificador = porTexto(texto).getIdentificador().orElseThrow();
		executar(() -> servico.excluir(identificador));
	}

	@Quando("a avaliação avulsa {string} é ocultada")
	public void ocultar(String texto) {
		var identificador = porTexto(texto).getIdentificador().orElseThrow();
		executar(() -> servico.ocultar(identificador));
	}

	@Entao("a ação na avaliação avulsa é concluída")
	public void concluida() {
		assertNull(excecao, () -> "Exceção inesperada: " + excecao);
	}

	@Entao("a ação na avaliação avulsa é negada por falta de autorização")
	public void negada() {
		assertInstanceOf(NaoAutorizadoExcecao.class, excecao);
	}

	@Entao("a ação na avaliação avulsa é recusada com a mensagem {string}")
	public void recusada(String mensagem) {
		assertEquals(mensagem, java.util.Objects.requireNonNull(excecao).getMessage());
	}

	@Entao("a ação na avaliação avulsa é recusada com uma mensagem que começa com {string}")
	public void recusadaComeco(String inicio) {
		var mensagem = java.util.Objects.requireNonNull(excecao).getMessage();
		assertTrue(mensagem.startsWith(inicio), mensagem);
	}

	@Entao("a sala tem {int} avaliação/avaliações avulsa/avulsas na situação {string}")
	public void salaTem(int quantidade, String situacao) {
		assertEquals(quantidade, avaliacoes.size());
		avaliacoes.values().forEach(avaliacao -> assertEquals(situacao, avaliacao.getSituacao().name()));
	}

	@Entao("a avaliação avulsa da sala tem o texto {string}")
	public void temTexto(String texto) {
		assertEquals(texto, avaliacoes.values().iterator().next().getTexto());
	}

	@Entao("a leitura traz {int} avaliação/avaliações avulsa/avulsas de {string} com o texto {string}")
	public void leitura(int quantidade, String autor, String texto) {
		assertNull(excecao, () -> "Exceção inesperada: " + excecao);
		assertEquals(quantidade, lidas.size());
		lidas.forEach(avaliacao -> {
			assertEquals(autor, avaliacao.getAutorExibido());
			assertEquals(texto, avaliacao.getTexto());
		});
	}

	@Entao("o autor da avaliação avulsa lida não pode ser obtido")
	public void autorProtegido() {
		lidas.forEach(avaliacao -> assertThrows(IllegalStateException.class, avaliacao::getAutor));
	}

	@Entao("o aluno vê {int} avaliações avulsas na própria lista")
	public void minhas(int quantidade) {
		assertEquals(quantidade, servico.minhas().size());
	}
}
