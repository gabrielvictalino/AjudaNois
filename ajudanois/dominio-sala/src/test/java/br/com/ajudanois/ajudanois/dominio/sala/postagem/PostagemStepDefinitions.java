package br.com.ajudanois.ajudanois.dominio.sala.postagem;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import org.jspecify.annotations.Nullable;

import br.com.ajudanois.ajudanois.dominio.Autorizacao;
import br.com.ajudanois.ajudanois.dominio.Email;
import br.com.ajudanois.ajudanois.dominio.administrativo.materia.MateriaIdentificador;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.CodigoConvite;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.Sala;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.SalaIdentificador;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.spi.ISalaRepositorio;
import br.com.ajudanois.ajudanois.dominio.evento.IEventoDominio;
import br.com.ajudanois.ajudanois.dominio.evento.IPublicadorEventos;
import br.com.ajudanois.ajudanois.dominio.sala.postagem.spi.IPostagemRepositorio;
import br.com.ajudanois.ajudanois.dominio.sala.tipopostagem.Cor;
import br.com.ajudanois.ajudanois.dominio.sala.tipopostagem.TipoPostagem;
import br.com.ajudanois.ajudanois.dominio.sala.tipopostagem.TipoPostagemIdentificador;
import br.com.ajudanois.ajudanois.dominio.sala.tipopostagem.TipoPostagemSistema;
import br.com.ajudanois.ajudanois.dominio.sala.tipopostagem.spi.ITipoPostagemRepositorio;
import dev.sauloaraujo.d5.framework.dominio.AgregadoInexistenteExcecao;
import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;
import dev.sauloaraujo.d5.framework.dominio.spi.NaoAutorizadoExcecao;
import io.cucumber.java.pt.Dado;
import io.cucumber.java.pt.Entao;
import io.cucumber.java.pt.Quando;

public final class PostagemStepDefinitions {
	private static final SalaIdentificador SALA = new SalaIdentificador("1");
	private static final Map<String, Autorizacao> PAPEIS = Map.of("helena@ajudanois.edu", Autorizacao.PROFESSOR,
			"ricardo@ajudanois.edu", Autorizacao.PROFESSOR, "coordenacao@ajudanois.edu", Autorizacao.COORDENADOR);

	private final Map<String, Postagem> postagens = new LinkedHashMap<>();
	private final Map<String, TipoPostagem> tipos = new LinkedHashMap<>();
	private final List<IEventoDominio> eventos = new ArrayList<>();
	private int proximaPostagem = 1;
	private @Nullable Sala sala;
	private String usuario = "helena@ajudanois.edu";

	private final ISegurancaServico segurancaServico = mock(ISegurancaServico.class);
	private final IPostagemRepositorio repositorio = mock(IPostagemRepositorio.class);
	private final ISalaRepositorio salaRepositorio = mock(ISalaRepositorio.class);
	private final ITipoPostagemRepositorio tipoRepositorio = mock(ITipoPostagemRepositorio.class);
	private final IPublicadorEventos publicador = mock(IPublicadorEventos.class);
	private final PostagemServico servico = new PostagemServico(segurancaServico, repositorio, salaRepositorio,
			tipoRepositorio, publicador);

	private @Nullable RuntimeException excecaoCapturada;
	private @Nullable Boolean muralDaEquipe;

	public PostagemStepDefinitions() {
		when(segurancaServico.getUsuario()).thenAnswer(chamada -> usuario);
		when(segurancaServico.possuiAutorizacao(anyString())).thenAnswer(
				chamada -> PAPEIS.getOrDefault(usuario, Autorizacao.ALUNO).name().equals(chamada.getArgument(0)));

		when(salaRepositorio.existePorIdentificador(any()))
				.thenAnswer(chamada -> sala != null && SALA.equals(chamada.getArgument(0)));
		when(salaRepositorio.buscarPorIdentificador(any())).thenAnswer(chamada -> sala);

		when(tipoRepositorio.existePorIdentificador(any()))
				.thenAnswer(chamada -> tipos.containsKey(chamada.getArgument(0).toString()));
		when(tipoRepositorio.buscarPorIdentificador(any()))
				.thenAnswer(chamada -> tipos.get(chamada.getArgument(0).toString()));

		when(repositorio.existePorIdentificador(any()))
				.thenAnswer(chamada -> postagens.containsKey(chamada.getArgument(0).toString()));
		when(repositorio.buscarPorIdentificador(any())).thenAnswer(chamada -> {
			PostagemIdentificador identificador = chamada.getArgument(0);
			var postagem = postagens.get(identificador.toString());
			if (postagem == null) {
				throw new AgregadoInexistenteExcecao(
						PostagemServico.IDENTIFICADOR_INEXISTENTE_MODELO.formatted(identificador));
			}
			return postagem;
		});
		when(repositorio.incluir(any())).thenAnswer(chamada -> {
			Postagem postagem = chamada.getArgument(0);
			var identificador = new PostagemIdentificador(String.valueOf(proximaPostagem++));
			var incluida = new Postagem(Optional.of(identificador), postagem.getSala(), postagem.getTipo(),
					postagem.getModelo(), postagem.getAutor(), postagem.getTitulo(), postagem.getPublicadaEm(),
					postagem.getEditadaEm(), postagem.getTexto(), postagem.getLink(), postagem.getAnexo(),
					postagem.getAula(), postagem.getComunicado(), postagem.getUnidade());
			postagens.put(identificador.toString(), incluida);
			return incluida;
		});
		doAnswer(chamada -> {
			Postagem postagem = chamada.getArgument(0);
			postagens.put(postagem.getIdentificador().orElseThrow().toString(), postagem);
			return null;
		}).when(repositorio).alterar(any());
		doAnswer(chamada -> {
			postagens.remove(chamada.getArgument(0).toString());
			return null;
		}).when(repositorio).excluir(any());
		doAnswer(chamada -> eventos.add(chamada.getArgument(0))).when(publicador).publicar(any());
	}

	private static Set<Email> emails(String lista) {
		return Arrays.stream(lista.split(",")).map(String::strip).filter(texto -> !texto.isEmpty()).map(Email::new)
				.collect(Collectors.toSet());
	}

	private void executar(Runnable acao) {
		excecaoCapturada = null;
		try {
			acao.run();
		} catch (RuntimeException excecao) {
			excecaoCapturada = excecao;
		}
	}

	private TipoPostagem tipoPorNome(String nome) {
		return tipos.values().stream().filter(tipo -> tipo.getNome().equals(nome)).findFirst().orElseThrow();
	}

	private Postagem postagemPorTitulo(String titulo) {
		return postagens.values().stream().filter(postagem -> postagem.getTitulo().equals(titulo)).findFirst()
				.orElseThrow();
	}

	private PostagemIdentificador identificador(String titulo) {
		return postagemPorTitulo(titulo).getIdentificador().orElseThrow();
	}

	/** Monta a postagem como o formulário a envia: autor e momento são trocados pelo serviço. */
	private Postagem montar(String tipoNome, Map<String, String> campos) {
		var tipo = tipoPorNome(tipoNome);
		var texto = Optional.ofNullable(campos.get("texto"));
		var link = Optional.ofNullable(campos.get("link")).map(Link::new);
		var anexo = Optional.ofNullable(campos.get("anexo"))
				.map(nome -> new Anexo(nome, "application/pdf", new byte[] { 1, 2, 3 }));
		Optional<DadosAula> aula = Optional.empty();
		if (campos.containsKey("data") || campos.containsKey("horário")) {
			var data = Optional.ofNullable(campos.get("data")).map(LocalDate::parse).orElse(null);
			var horario = Optional.ofNullable(campos.get("horário")).map(LocalTime::parse).orElse(null);
			aula = Optional.of(new DadosAula(data, horario, link.orElse(null)));
			link = Optional.empty();
		}
		Optional<DadosComunicado> comunicado = Optional.empty();
		if (campos.containsKey("destinatários")) {
			var destinatarios = campos.get("destinatários");
			comunicado = Optional.of(new DadosComunicado(
					"sala toda".equals(destinatarios) ? Set.of() : emails(destinatarios),
					"sim".equals(campos.get("urgente")), "sim".equals(campos.get("fixado")), List.of()));
		}
		return new Postagem(Optional.empty(), SALA, tipo.getIdentificador().orElseThrow(),
				tipo.getSistema().orElse(TipoPostagemSistema.EXTRA), new Email(usuario),
				campos.getOrDefault("título", ""), LocalDateTime.now(), Optional.empty(), texto, link, anexo, aula,
				comunicado, Optional.ofNullable(campos.get("unidade")));
	}

	private void publicar(String pessoa, String tipo, Map<String, String> campos) {
		usuario = pessoa;
		executar(() -> servico.incluir(montar(tipo, campos)));
	}

	@Dado("que a sala {string} está ativa, com o professor {string}, o monitor {string} e os alunos {string}")
	public void que_a_sala_esta_ativa(String nome, String professor, String monitor, String alunos) {
		sala = new Sala(Optional.of(SALA), nome, new MateriaIdentificador("1"), Optional.empty(),
				Set.of(new Email(professor)), Set.of(new Email(monitor)), emails(alunos), 2,
				new CodigoConvite("ALG-1234"), Set.of(), new Email(professor), false, Optional.empty(), List.of());
	}

	@Dado("que os tipos de postagem do sistema e o tipo personalizado {string} estão ativos")
	public void que_os_tipos_estao_ativos(String personalizado) {
		var numero = 1;
		for (var sistema : TipoPostagemSistema.values()) {
			var tipo = TipoPostagem.doSistema(sistema);
			var identificador = String.valueOf(numero++);
			tipos.put(identificador,
					new TipoPostagem(Optional.of(new TipoPostagemIdentificador(identificador)), tipo.getNome(),
							tipo.getCor(), tipo.getDescricao(), Optional.of(true), tipo.getSistema()));
		}
		var identificador = String.valueOf(numero);
		tipos.put(identificador, new TipoPostagem(Optional.of(new TipoPostagemIdentificador(identificador)),
				personalizado, new Cor("#7B4FD1"), Optional.empty(), Optional.of(true), Optional.empty()));
	}

	@Dado("que a sala {string} foi arquivada")
	public void que_a_sala_foi_arquivada(String nome) {
		sala = sala.arquivar();
	}

	@Dado("que a coordenação desativou o tipo {string}")
	public void que_a_coordenacao_desativou_o_tipo(String nome) {
		var tipo = tipoPorNome(nome);
		tipos.put(tipo.getIdentificador().orElseThrow().toString(), tipo.desativar());
	}

	@Quando("{string} publica no mural uma postagem do tipo {string}:")
	public void publica_no_mural(String pessoa, String tipo, Map<String, String> campos) {
		publicar(pessoa, tipo, campos);
	}

	@Quando("{string} publica no mural uma postagem do tipo {string} com um título de {int} caracteres")
	public void publica_com_titulo_longo(String pessoa, String tipo, int tamanho) {
		publicar(pessoa, tipo, Map.of("título", "a".repeat(tamanho), "texto", "Texto"));
	}

	@Quando("{string} publica no mural uma postagem do tipo {string} com um anexo de {int} MB")
	public void publica_com_anexo_grande(String pessoa, String tipo, int megabytes) {
		usuario = pessoa;
		executar(() -> {
			var campos = Map.of("título", "Arquivo grande", "texto", "Texto");
			var postagem = montar(tipo, campos);
			var anexo = new Anexo("grande.zip", "application/zip", new byte[megabytes * 1024 * 1024]);
			servico.incluir(new Postagem(Optional.empty(), postagem.getSala(), postagem.getTipo(),
					postagem.getModelo(), postagem.getAutor(), postagem.getTitulo(), postagem.getPublicadaEm(),
					Optional.empty(), postagem.getTexto(), Optional.empty(), Optional.of(anexo), Optional.empty(),
					Optional.empty(), Optional.empty()));
		});
	}

	@Dado("que {string} publicou o comunicado {string} para {string}")
	public void que_publicou_o_comunicado(String pessoa, String titulo, String destinatarios) {
		publicar(pessoa, "Comunicado", Map.of("título", titulo, "texto", "Mensagem do comunicado",
				"destinatários", destinatarios));
		assertNull(excecaoCapturada);
	}

	@Dado("que {string} publicou a postagem extra {string}")
	public void que_publicou_a_postagem_extra(String pessoa, String titulo) {
		publicar(pessoa, "Extra", Map.of("título", titulo, "texto", "Texto da postagem"));
		assertNull(excecaoCapturada);
	}

	@Dado("que {string} marcou o comunicado {string} como lido")
	public void que_marcou_como_lido(String pessoa, String titulo) {
		marca_como_lido(pessoa, titulo);
		assertNull(excecaoCapturada);
	}

	@Quando("{string} marca o comunicado {string} como lido")
	public void marca_como_lido(String pessoa, String titulo) {
		usuario = pessoa;
		executar(() -> servico.marcarComoLido(identificador(titulo)));
	}

	@Quando("{string} fixa a postagem {string}")
	public void fixa(String pessoa, String titulo) {
		usuario = pessoa;
		executar(() -> servico.fixar(identificador(titulo)));
	}

	@Quando("{string} desafixa a postagem {string}")
	public void desafixa(String pessoa, String titulo) {
		usuario = pessoa;
		executar(() -> servico.desafixar(identificador(titulo)));
	}

	private Postagem comTituloETipo(Postagem atual, String titulo, TipoPostagemIdentificador tipo) {
		return new Postagem(atual.getIdentificador(), atual.getSala(), tipo, atual.getModelo(), atual.getAutor(),
				titulo, atual.getPublicadaEm(), atual.getEditadaEm(), atual.getTexto(), atual.getLink(),
				atual.getAnexo(), atual.getAula(), atual.getComunicado(), atual.getUnidade());
	}

	@Quando("{string} muda o título da postagem {string} para {string}")
	public void muda_o_titulo(String pessoa, String titulo, String novoTitulo) {
		usuario = pessoa;
		var atual = postagemPorTitulo(titulo);
		executar(() -> servico.alterar(comTituloETipo(atual, novoTitulo, atual.getTipo())));
	}

	@Quando("{string} muda o tipo da postagem {string} para {string}")
	public void muda_o_tipo(String pessoa, String titulo, String tipo) {
		usuario = pessoa;
		var atual = postagemPorTitulo(titulo);
		executar(() -> servico
				.alterar(comTituloETipo(atual, titulo, tipoPorNome(tipo).getIdentificador().orElseThrow())));
	}

	@Quando("{string} exclui a postagem {string}")
	public void exclui(String pessoa, String titulo) {
		usuario = pessoa;
		executar(() -> servico.excluir(identificador(titulo)));
	}

	@Quando("{string} abre o mural da sala")
	public void abre_o_mural(String pessoa) {
		usuario = pessoa;
		muralDaEquipe = null;
		executar(() -> muralDaEquipe = servico.validarLeituraMural(SALA));
	}

	@Entao("a postagem {string} está no mural, do tipo {string}, com o autor {string}")
	public void a_postagem_esta_no_mural(String titulo, String tipo, String autor) {
		assertNull(excecaoCapturada, () -> "Exceção inesperada: " + excecaoCapturada);
		var postagem = postagemPorTitulo(titulo);
		assertEquals(tipoPorNome(tipo).getIdentificador().orElseThrow(), postagem.getTipo());
		assertEquals(new Email(autor), postagem.getAutor());
		assertTrue(postagem.getEditadaEm().isEmpty());
		assertTrue(eventos.stream().anyMatch(evento -> evento instanceof PostagemPublicada publicada
				&& publicada.postagem().equals(postagem.getIdentificador().orElseThrow())));
	}

	@Entao("a publicação no mural é recusada com a mensagem {string}")
	public void a_publicacao_e_recusada(String mensagem) {
		assertNotNull(excecaoCapturada, "A operação deveria ter sido recusada");
		assertEquals(mensagem, excecaoCapturada.getMessage());
	}

	@Entao("a ação no mural é recusada por falta de permissão")
	public void a_acao_e_recusada_por_permissao() {
		assertInstanceOf(NaoAutorizadoExcecao.class, excecaoCapturada);
	}

	@Entao("a aula {string} acontece em {string} às {string} pelo link {string}")
	public void a_aula_acontece(String titulo, String data, String horario, String link) {
		var aula = postagemPorTitulo(titulo).getAula().orElseThrow();
		assertEquals(LocalDate.parse(data), aula.data());
		assertEquals(LocalTime.parse(horario), aula.horarioInicio());
		assertEquals(new Link(link), aula.linkExterno());
	}

	@Entao("um e-mail com o assunto {string} é enviado para {string}")
	public void um_email_e_enviado(String assunto, String destinatarios) {
		var comunicado = eventos.stream().filter(ComunicadoPublicado.class::isInstance)
				.map(ComunicadoPublicado.class::cast).filter(evento -> evento.getAssunto().equals(assunto))
				.findFirst().orElseThrow();
		assertEquals(emails(destinatarios), new HashSet<>(comunicado.getDestinatarios()));
		assertTrue(comunicado.getLink().startsWith("/sala/postagem/"));
	}

	private boolean visivel(String pessoa, String titulo) {
		usuario = pessoa;
		return servico.criarAutorizacoes(Optional.of(identificador(titulo))).getBuscar();
	}

	@Entao("a postagem {string} é visível para {string}")
	public void a_postagem_e_visivel(String titulo, String pessoas) {
		for (var pessoa : emails(pessoas)) {
			assertTrue(visivel(pessoa.toString(), titulo), pessoa::toString);
		}
	}

	@Entao("a postagem {string} não é visível para {string}")
	public void a_postagem_nao_e_visivel(String titulo, String pessoas) {
		for (var pessoa : emails(pessoas)) {
			assertFalse(visivel(pessoa.toString(), titulo), pessoa::toString);
		}
	}

	@Entao("o comunicado {string} tem {int} leitura(s)")
	public void o_comunicado_tem_leituras(String titulo, int quantidade) {
		assertEquals(quantidade, postagemPorTitulo(titulo).getComunicado().orElseThrow().leituras().size());
	}

	@Entao("a postagem {string} está fixada")
	public void a_postagem_esta_fixada(String titulo) {
		assertNull(excecaoCapturada);
		assertTrue(postagemPorTitulo(titulo).fixada());
	}

	@Entao("a postagem {string} não está fixada")
	public void a_postagem_nao_esta_fixada(String titulo) {
		assertNull(excecaoCapturada);
		assertFalse(postagemPorTitulo(titulo).fixada());
	}

	@Entao("a postagem {string} está editada")
	public void a_postagem_esta_editada(String titulo) {
		assertNull(excecaoCapturada, () -> "Exceção inesperada: " + excecaoCapturada);
		assertTrue(postagemPorTitulo(titulo).getEditadaEm().isPresent());
	}

	@Entao("a postagem {string} não está mais no mural")
	public void a_postagem_nao_esta_mais_no_mural(String titulo) {
		assertNull(excecaoCapturada, () -> "Exceção inesperada: " + excecaoCapturada);
		assertTrue(postagens.values().stream().noneMatch(postagem -> postagem.getTitulo().equals(titulo)));
	}

	@Entao("a postagem {string} continua no mural")
	public void a_postagem_continua_no_mural(String titulo) {
		assertInstanceOf(NaoAutorizadoExcecao.class, excecaoCapturada);
		assertNotNull(postagemPorTitulo(titulo));
	}

	@Entao("o mural é mostrado, sem os comunicados de outros")
	public void o_mural_e_mostrado_sem_comunicados_de_outros() {
		assertNull(excecaoCapturada);
		assertEquals(Boolean.FALSE, muralDaEquipe);
	}

	@Entao("o mural é mostrado, com todos os comunicados")
	public void o_mural_e_mostrado_com_todos() {
		assertNull(excecaoCapturada);
		assertEquals(Boolean.TRUE, muralDaEquipe);
	}

	@Entao("o mural é recusado por falta de permissão")
	public void o_mural_e_recusado() {
		assertInstanceOf(NaoAutorizadoExcecao.class, excecaoCapturada);
	}
}
