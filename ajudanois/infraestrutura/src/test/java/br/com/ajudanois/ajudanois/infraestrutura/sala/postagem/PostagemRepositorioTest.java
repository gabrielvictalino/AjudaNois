package br.com.ajudanois.ajudanois.infraestrutura.sala.postagem;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;

import br.com.ajudanois.ajudanois.dominio.Email;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.SalaIdentificador;
import br.com.ajudanois.ajudanois.dominio.sala.postagem.Anexo;
import br.com.ajudanois.ajudanois.dominio.sala.postagem.DadosAula;
import br.com.ajudanois.ajudanois.dominio.sala.postagem.DadosComunicado;
import br.com.ajudanois.ajudanois.dominio.sala.postagem.LeituraComunicado;
import br.com.ajudanois.ajudanois.dominio.sala.postagem.Link;
import br.com.ajudanois.ajudanois.dominio.sala.postagem.Postagem;
import br.com.ajudanois.ajudanois.dominio.sala.tipopostagem.TipoPostagemIdentificador;
import br.com.ajudanois.ajudanois.dominio.sala.tipopostagem.TipoPostagemSistema;
import br.com.ajudanois.ajudanois.infraestrutura.administrativo.sala.ISalaRepositorioJpa;
import br.com.ajudanois.ajudanois.infraestrutura.administrativo.sala.SalaJpa;
import br.com.ajudanois.ajudanois.infraestrutura.sala.tipopostagem.ITipoPostagemRepositorioJpa;
import br.com.ajudanois.ajudanois.infraestrutura.sala.tipopostagem.TipoPostagemJpa;
import br.com.ajudanois.ajudanois.infraestrutura.sala.tipopostagem.TipoPostagemRepositorio;

@DataJpaTest
class PostagemRepositorioTest {
	private static final Email HELENA = new Email("helena@ajudanois.edu");
	private static final Email ANA = new Email("ana@aluno.edu");

	@Autowired
	private IPostagemRepositorioJpa repositorioJpa;

	@Autowired
	private ISalaRepositorioJpa salaRepositorioJpa;

	@Autowired
	private ITipoPostagemRepositorioJpa tipoRepositorioJpa;

	@Autowired
	private TestEntityManager gerenciador;

	private PostagemRepositorio repositorio;
	private SalaIdentificador sala;
	private TipoPostagemIdentificador aula;
	private TipoPostagemIdentificador comunicado;

	@BeforeEach
	void configurar() {
		repositorio = new PostagemRepositorio(repositorioJpa, salaRepositorioJpa, tipoRepositorioJpa);
		var salaJpa = salaRepositorioJpa.save(new SalaJpa(null, "Algoritmos", 1L, null, 2, "ALG-1234",
				HELENA.toString(), false, null, Set.of(HELENA.toString()), Set.of(), Set.of(ANA.toString()), Set.of(),
				List.of()));
		sala = new SalaIdentificador(salaJpa.getIdentificador().toString());
		aula = new TipoPostagemIdentificador(tipoRepositorioJpa
				.save(new TipoPostagemJpa(null, "Aula", "aula", "#D32F2F", null, true, TipoPostagemSistema.AULA))
				.getIdentificador().toString());
		comunicado = new TipoPostagemIdentificador(tipoRepositorioJpa.save(new TipoPostagemJpa(null, "Comunicado",
				"comunicado", "#E0A800", null, true, TipoPostagemSistema.COMUNICADO)).getIdentificador().toString());
	}

	private Postagem novoComunicado() {
		var dados = new DadosComunicado(Set.of(ANA), true, true,
				List.of(new LeituraComunicado(ANA, LocalDateTime.of(2026, 12, 3, 10, 0))));
		return new Postagem(Optional.empty(), sala, comunicado, TipoPostagemSistema.COMUNICADO, HELENA,
				"Prova adiada", LocalDateTime.of(2026, 12, 3, 9, 0), Optional.empty(), Optional.of("Dia 15"),
				Optional.empty(), Optional.empty(), Optional.empty(), Optional.of(dados), Optional.empty());
	}

	@Test
	void incluiEBuscaOComunicadoComDestinatariosELeituras() {
		var incluida = repositorio.incluir(novoComunicado());
		gerenciador.flush();
		gerenciador.clear();

		var buscada = repositorio.buscarPorIdentificador(incluida.getIdentificador().orElseThrow());
		var dados = buscada.getComunicado().orElseThrow();
		assertEquals(Set.of(ANA), dados.destinatarios());
		assertTrue(dados.urgente());
		assertTrue(buscada.fixada());
		assertTrue(buscada.lidoPor(ANA));
		assertEquals(sala, buscada.getSala());
		assertEquals(comunicado, buscada.getTipo());
	}

	@Test
	void incluiEBuscaAAulaComAnexoNaoPermitidoMasComDados() {
		var postagem = new Postagem(Optional.empty(), sala, aula, TipoPostagemSistema.AULA, HELENA, "Revisão",
				LocalDateTime.of(2026, 12, 3, 9, 0), Optional.empty(), Optional.of("Ponteiros"), Optional.empty(),
				Optional.empty(), Optional.of(new DadosAula(LocalDate.of(2026, 12, 10), LocalTime.of(19, 0),
						new Link("https://meet.google.com/abc"))),
				Optional.empty(), Optional.empty());
		var incluida = repositorio.incluir(postagem);
		gerenciador.flush();
		gerenciador.clear();

		var buscada = repositorio.buscarPorIdentificador(incluida.getIdentificador().orElseThrow());
		var dadosAula = buscada.getAula().orElseThrow();
		assertEquals(LocalTime.of(19, 0), dadosAula.horarioInicio());
		assertEquals(new Link("https://meet.google.com/abc"), dadosAula.linkExterno());
		assertFalse(buscada.ehComunicado());
	}

	@Test
	void guardaOAnexo() {
		var extra = tipoRepositorioJpa
				.save(new TipoPostagemJpa(null, "Extra", "extra", "#5F5E5A", null, true, TipoPostagemSistema.EXTRA));
		var conteudo = new byte[] { 1, 2, 3, 4 };
		var postagem = new Postagem(Optional.empty(), sala,
				new TipoPostagemIdentificador(extra.getIdentificador().toString()), TipoPostagemSistema.EXTRA, HELENA,
				"Lista", LocalDateTime.of(2026, 12, 3, 9, 0), Optional.empty(), Optional.of("Texto"),
				Optional.empty(), Optional.of(new Anexo("lista.pdf", "application/pdf", conteudo)), Optional.empty(),
				Optional.empty(), Optional.empty());
		var incluida = repositorio.incluir(postagem);
		gerenciador.flush();
		gerenciador.clear();

		var anexo = repositorio.buscarPorIdentificador(incluida.getIdentificador().orElseThrow()).getAnexo()
				.orElseThrow();
		assertEquals("lista.pdf", anexo.nome());
		assertArrayEquals(conteudo, anexo.conteudo());
	}

	@Test
	void identificadorQueNaoEhNumeroNaoExiste() {
		assertFalse(repositorio.existePorIdentificador(
				new br.com.ajudanois.ajudanois.dominio.sala.postagem.PostagemIdentificador("abc")));
	}

	@Test
	void contaAsPostagensDoTipo() {
		repositorio.incluir(novoComunicado());
		repositorio.incluir(novoComunicado());
		var tipos = new TipoPostagemRepositorio(tipoRepositorioJpa, repositorioJpa);

		assertEquals(2, tipos.contarPostagens(comunicado));
		assertEquals(0, tipos.contarPostagens(aula));
	}

	@Test
	void apagarASalaApagaAsPostagensDela() {
		repositorio.incluir(novoComunicado());
		gerenciador.flush();
		gerenciador.clear();

		salaRepositorioJpa.deleteById(Long.valueOf(sala.toString()));
		gerenciador.flush();

		assertEquals(0, repositorioJpa.count());
	}
}
