package br.com.ajudanois.ajudanois.infraestrutura.sala.postagem;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;

import br.com.ajudanois.ajudanois.aplicacao.sala.postagem.PostagemConsulta;
import br.com.ajudanois.ajudanois.aplicacao.sala.postagem.PostagemProjecao;
import br.com.ajudanois.ajudanois.dominio.Email;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.SalaIdentificador;
import br.com.ajudanois.ajudanois.dominio.sala.postagem.Postagem;
import br.com.ajudanois.ajudanois.dominio.sala.tipopostagem.TipoPostagemIdentificador;
import br.com.ajudanois.ajudanois.dominio.sala.tipopostagem.TipoPostagemSistema;
import br.com.ajudanois.ajudanois.infraestrutura.administrativo.sala.ISalaRepositorioJpa;
import br.com.ajudanois.ajudanois.infraestrutura.administrativo.sala.SalaJpa;
import br.com.ajudanois.ajudanois.infraestrutura.sala.tipopostagem.ITipoPostagemRepositorioJpa;
import br.com.ajudanois.ajudanois.infraestrutura.sala.tipopostagem.TipoPostagemJpa;

@DataJpaTest
class PostagemAplicacaoRepositorioTest {
	private static final Email HELENA = new Email("helena@ajudanois.edu");
	private static final Email ANA = new Email("ana@aluno.edu");
	private static final Email LUCAS = new Email("lucas@aluno.edu");

	@Autowired
	private IPostagemRepositorioJpa repositorioJpa;

	@Autowired
	private ISalaRepositorioJpa salaRepositorioJpa;

	@Autowired
	private ITipoPostagemRepositorioJpa tipoRepositorioJpa;

	@Autowired
	private TestEntityManager gerenciador;

	private PostagemAplicacaoRepositorio repositorio;
	private SalaIdentificador sala;
	private TipoPostagemIdentificador extra;
	private TipoPostagemIdentificador comunicado;

	@BeforeEach
	void configurar() {
		repositorio = new PostagemAplicacaoRepositorio(repositorioJpa);
		var dominio = new PostagemRepositorio(repositorioJpa, salaRepositorioJpa, tipoRepositorioJpa);
		var salaJpa = salaRepositorioJpa.save(new SalaJpa(null, "Algoritmos", 1L, null, 2, "ALG-1234",
				HELENA.toString(), false, null, Set.of(HELENA.toString()), Set.of(),
				Set.of(ANA.toString(), LUCAS.toString()), Set.of(), List.of()));
		sala = new SalaIdentificador(salaJpa.getIdentificador().toString());
		var extraJpa = tipoRepositorioJpa
				.save(new TipoPostagemJpa(null, "Extra", "extra", "#5F5E5A", null, true, TipoPostagemSistema.EXTRA));
		extra = new TipoPostagemIdentificador(extraJpa.getIdentificador().toString());
		comunicado = new TipoPostagemIdentificador(tipoRepositorioJpa.save(new TipoPostagemJpa(null, "Comunicado",
				"comunicado", "#E0A800", null, true, TipoPostagemSistema.COMUNICADO)).getIdentificador().toString());

		dominio.incluir(extra("Antiga", 1));
		dominio.incluir(comunicado("Fixado", 2, true));
		dominio.incluir(comunicado("Comum", 3, false));
		dominio.incluir(extra("Recente", 4));
		gerenciador.flush();
		gerenciador.clear();
	}

	private Postagem extra(String titulo, int dia) {
		return new Postagem(Optional.empty(), sala, extra, TipoPostagemSistema.EXTRA, HELENA, titulo,
				LocalDateTime.of(2026, 12, dia, 9, 0), Optional.empty(), Optional.of("Texto"), Optional.empty(),
				Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty());
	}

	private Postagem comunicado(String titulo, int dia, boolean fixado) {
		return new Postagem(Optional.empty(), sala, comunicado, TipoPostagemSistema.COMUNICADO, HELENA, titulo,
				LocalDateTime.of(2026, 12, dia, 9, 0), Optional.empty(), Optional.of("Mensagem"), Optional.empty(),
				Optional.empty(), Optional.empty(), Optional.of(fixado), Optional.empty());
	}

	private List<PostagemProjecao> mural(Optional<TipoPostagemIdentificador> tipo) {
		var consulta = new PostagemConsulta(Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty(),
				Optional.of(sala), tipo);
		return repositorio.pesquisar(consulta).getProjecoes();
	}

	private static List<String> titulos(List<PostagemProjecao> postagens) {
		return postagens.stream().map(PostagemProjecao::getTitulo).toList();
	}

	@Test
	void mostraOsFixadosPrimeiroEDepoisOsMaisRecentes() {
		assertEquals(List.of("Fixado", "Recente", "Comum", "Antiga"), titulos(mural(Optional.empty())));
	}

	@Test
	void filtraPorTipo() {
		assertEquals(List.of("Recente", "Antiga"), titulos(mural(Optional.of(extra))));
	}

	@Test
	void mostraOTipoEOAutorDoComunicado() {
		var fixado = mural(Optional.of(comunicado)).get(0);
		assertEquals("Fixado", fixado.getTitulo());
		assertTrue(fixado.isFixado());
		assertEquals("Comunicado", fixado.getTipoNome());
		assertEquals("helena@ajudanois.edu", fixado.getAutorNome());
	}

	@Test
	void buscaAProjecaoDeUmaPostagem() {
		var primeira = mural(Optional.empty()).get(0);
		var projecao = repositorio.buscarProjecao(primeira.getIdentificador());
		assertEquals("Fixado", projecao.getTitulo());
	}
}
