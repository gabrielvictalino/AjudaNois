package br.com.ajudanois.ajudanois.dominio.sala.atividade;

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

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.regex.Pattern;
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
import br.com.ajudanois.ajudanois.dominio.sala.atividade.spi.IAtividadeRepositorio;
import br.com.ajudanois.ajudanois.dominio.sala.entrega.ArquivoPdf;
import br.com.ajudanois.ajudanois.dominio.sala.entrega.Entrega;
import br.com.ajudanois.ajudanois.dominio.sala.entrega.EntregaIdentificador;
import br.com.ajudanois.ajudanois.dominio.sala.entrega.EntregaServico;
import br.com.ajudanois.ajudanois.dominio.sala.entrega.NotaRevisada;
import br.com.ajudanois.ajudanois.dominio.sala.entrega.RespostaQuestao;
import br.com.ajudanois.ajudanois.dominio.sala.entrega.SituacaoEntrega;
import br.com.ajudanois.ajudanois.dominio.sala.entrega.spi.IEntregaRepositorio;
import dev.sauloaraujo.d5.framework.dominio.AgregadoInexistenteExcecao;
import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;
import dev.sauloaraujo.d5.framework.dominio.spi.NaoAutorizadoExcecao;
import io.cucumber.datatable.DataTable;
import io.cucumber.java.pt.Dado;
import io.cucumber.java.pt.Entao;
import io.cucumber.java.pt.Quando;

/** Passos da F05 - Atividades, com os repositórios em memória e o relógio controlado pelos cenários. */
public final class AtividadeStepDefinitions {
	/** Relógio que os cenários acertam (RN005, RN015 e RN018). */
	private static final class Relogio extends Clock {
		private Instant agora = Instant.EPOCH;

		@Override
		public ZoneId getZone() {
			return ZoneId.systemDefault();
		}

		@Override
		public Clock withZone(ZoneId zona) {
			return this;
		}

		@Override
		public Instant instant() {
			return agora;
		}
	}

	private static final Pattern REGRA = Pattern.compile(
			"(não aceita atraso|aceita atraso sem penalidade|aceita atraso com (\\d+)% por dia|aceita atraso com nota máxima ([\\d,]+))(?: até (\\S+))?");

	private final Relogio relogio = new Relogio();
	private final Map<String, Sala> salas = new LinkedHashMap<>();
	private final Map<String, Atividade> atividades = new LinkedHashMap<>();
	private final Map<String, Entrega> entregas = new LinkedHashMap<>();
	private final List<IEventoDominio> eventos = new ArrayList<>();
	private int proximaAtividade = 1;
	private int proximaEntrega = 1;

	private final ISegurancaServico segurancaServico = mock(ISegurancaServico.class);
	private final IAtividadeRepositorio repositorio = mock(IAtividadeRepositorio.class);
	private final IEntregaRepositorio entregaRepositorio = mock(IEntregaRepositorio.class);
	private final ISalaRepositorio salaRepositorio = mock(ISalaRepositorio.class);
	private final IPublicadorEventos publicador = eventos::add;
	private final AtividadeServico servico = new AtividadeServico(segurancaServico, repositorio, salaRepositorio,
			publicador, relogio);
	private final EntregaServico entregaServico = new EntregaServico(segurancaServico, entregaRepositorio, repositorio,
			salaRepositorio, publicador, relogio);

	private @Nullable RuntimeException excecaoCapturada;

	public AtividadeStepDefinitions() {
		when(salaRepositorio.existePorIdentificador(any()))
				.thenAnswer(chamada -> salas.containsKey(chamada.getArgument(0).toString()));
		when(salaRepositorio.buscarPorIdentificador(any()))
				.thenAnswer(chamada -> salas.get(chamada.getArgument(0).toString()));

		when(repositorio.existePorIdentificador(any()))
				.thenAnswer(chamada -> atividades.containsKey(chamada.getArgument(0).toString()));
		when(repositorio.buscarPorIdentificador(any())).thenAnswer(chamada -> {
			AtividadeIdentificador identificador = chamada.getArgument(0);
			var encontrada = atividades.get(identificador.toString());
			if (encontrada == null) {
				throw new AgregadoInexistenteExcecao(
						AtividadeServico.IDENTIFICADOR_INEXISTENTE_MODELO.formatted(identificador));
			}
			return encontrada;
		});
		when(repositorio.incluir(any())).thenAnswer(chamada -> guardarNova(chamada.getArgument(0)));
		doAnswer(chamada -> {
			Atividade alterada = chamada.getArgument(0);
			atividades.put(alterada.getIdentificador().orElseThrow().toString(), alterada);
			return null;
		}).when(repositorio).alterar(any());
		doAnswer(chamada -> atividades.remove(chamada.getArgument(0).toString())).when(repositorio).excluir(any());
		when(repositorio.possuiEntrega(any())).thenAnswer(chamada -> !entregasDe(chamada.getArgument(0)).isEmpty());
		when(repositorio.possuiEntregaAtrasada(any())).thenAnswer(chamada -> {
			AtividadeIdentificador identificador = chamada.getArgument(0);
			var atividade = atividades.get(identificador.toString());
			return entregasDe(identificador).stream().anyMatch(entrega -> atividade.atrasada(entrega.getEntregueEm()));
		});
		when(repositorio.possuiEntregaDe(any(), any())).thenAnswer(chamada -> entregasDe(chamada.getArgument(0))
				.stream().anyMatch(entrega -> entrega.getAluno().equals(chamada.getArgument(1))));
		when(repositorio.listarPorSala(any())).thenAnswer(chamada -> atividades.values().stream()
				.filter(atividade -> atividade.getSala().equals(chamada.getArgument(0))).toList());

		when(entregaRepositorio.existePorIdentificador(any()))
				.thenAnswer(chamada -> entregas.containsKey(chamada.getArgument(0).toString()));
		when(entregaRepositorio.buscarPorIdentificador(any()))
				.thenAnswer(chamada -> entregas.get(chamada.getArgument(0).toString()));
		when(entregaRepositorio.incluir(any())).thenAnswer(chamada -> guardarNovaEntrega(chamada.getArgument(0)));
		doAnswer(chamada -> {
			Entrega alterada = chamada.getArgument(0);
			entregas.put(alterada.getIdentificador().orElseThrow().toString(), alterada);
			return null;
		}).when(entregaRepositorio).alterar(any());
		when(entregaRepositorio.buscarPorAtividadeEAluno(any(), any())).thenAnswer(chamada -> entregasDe(
				chamada.getArgument(0)).stream().filter(entrega -> entrega.getAluno().equals(chamada.getArgument(1)))
				.findFirst());
		when(entregaRepositorio.listarPorAtividade(any())).thenAnswer(chamada -> entregasDe(chamada.getArgument(0)));
	}

	private List<Entrega> entregasDe(AtividadeIdentificador atividade) {
		return entregas.values().stream().filter(entrega -> entrega.getAtividade().equals(atividade))
				.sorted(Comparator.comparing(Entrega::getEntregueEm)).toList();
	}

	private Atividade guardarNova(Atividade nova) {
		var identificador = new AtividadeIdentificador(String.valueOf(proximaAtividade++));
		var guardada = new Atividade(Optional.of(identificador), nova.getSala(), nova.getAutor(), nova.getTitulo(),
				nova.getInstrucoes(), nova.getPrazo(), nova.getQuestoes(), nova.getAtraso(), nova.getPublicadaEm(),
				nova.getEditadaEm());
		atividades.put(identificador.toString(), guardada);
		return guardada;
	}

	private Entrega guardarNovaEntrega(Entrega nova) {
		var identificador = new EntregaIdentificador(String.valueOf(proximaEntrega++));
		var guardada = new Entrega(Optional.of(identificador), nova.getAtividade(), nova.getAluno(),
				nova.getEntregueEm(), nova.getRespostas(), nova.getComentario(), nova.getCorrigidaEm());
		entregas.put(identificador.toString(), guardada);
		return guardada;
	}

	private Atividade atividade(String titulo) {
		return atividades.values().stream().filter(atividade -> atividade.getTitulo().equals(titulo)).findFirst()
				.orElseThrow(() -> new AssertionError("Não existe a atividade " + titulo));
	}

	private AtividadeIdentificador identificador(String titulo) {
		return atividade(titulo).getIdentificador().orElseThrow();
	}

	private Optional<Entrega> entrega(String aluno, String titulo) {
		return entregasDe(identificador(titulo)).stream().filter(entrega -> entrega.getAluno().equals(new Email(aluno)))
				.findFirst();
	}

	private Sala sala(String nome) {
		return salas.values().stream().filter(sala -> sala.getNome().equals(nome)).findFirst().orElseThrow();
	}

	private void executar(Runnable acao) {
		try {
			acao.run();
		} catch (RuntimeException excecao) {
			excecaoCapturada = excecao;
		}
	}

	private static BigDecimal numero(String texto) {
		return new BigDecimal(texto.strip().replace(',', '.'));
	}

	private static String formatar(BigDecimal valor) {
		return valor.setScale(2).toPlainString().replace('.', ',');
	}

	private static Set<Email> emails(String lista) {
		return Arrays.stream(lista.split(",")).map(String::strip).map(Email::new).collect(Collectors.toSet());
	}

	/** Os índices da feature começam em 1; os do domínio, em 0. */
	private static Set<Integer> indices(@Nullable String lista) {
		if (lista == null || lista.isBlank()) {
			return Set.of();
		}
		return Arrays.stream(lista.split(",")).map(String::strip).map(valor -> Integer.parseInt(valor) - 1)
				.collect(Collectors.toSet());
	}

	private static List<Questao> questoes(DataTable tabela) {
		return tabela.asMaps().stream().map(linha -> {
			var opcoes = linha.get("opcoes") == null || linha.get("opcoes").isBlank() ? List.<String>of()
					: Arrays.stream(linha.get("opcoes").split(";")).map(String::strip).toList();
			var pontos = linha.get("pontos") == null ? BigDecimal.ZERO : numero(linha.get("pontos"));
			return new Questao(linha.get("enunciado"), TipoQuestao.valueOf(linha.get("tipo")), pontos, opcoes,
					indices(linha.get("gabarito")));
		}).toList();
	}

	private static RegraAtraso regra(String texto) {
		var correspondencia = REGRA.matcher(texto.strip());
		if (!correspondencia.matches()) {
			throw new IllegalArgumentException("Regra de atraso desconhecida: " + texto);
		}
		var prazoFinal = Optional.ofNullable(correspondencia.group(4)).map(LocalDateTime::parse);
		var tipo = correspondencia.group(1);
		if (tipo.equals("não aceita atraso")) {
			return RegraAtraso.naoAceita();
		}
		if (correspondencia.group(2) != null) {
			return new RegraAtraso(true, TipoPenalidade.PERCENTUAL_POR_DIA,
					Optional.of(Integer.parseInt(correspondencia.group(2))), Optional.empty(), prazoFinal);
		}
		if (correspondencia.group(3) != null) {
			return new RegraAtraso(true, TipoPenalidade.NOTA_MAXIMA, Optional.empty(),
					Optional.of(numero(correspondencia.group(3))), prazoFinal);
		}
		return new RegraAtraso(true, TipoPenalidade.NENHUMA, Optional.empty(), Optional.empty(), prazoFinal);
	}

	/** "opções 1, 3 | texto: ... | pdf: lista.pdf | arquivo: notas.txt", na ordem das questões. */
	private static List<RespostaQuestao> respostas(String texto) {
		var respostas = new ArrayList<RespostaQuestao>();
		for (var parte : texto.split("\\|")) {
			var resposta = parte.strip();
			if (resposta.startsWith("opções")) {
				respostas.add(RespostaQuestao.deMarcar(indices(resposta.substring("opções".length()))));
			} else if (resposta.startsWith("texto:")) {
				respostas.add(new RespostaQuestao(Optional.of(resposta.substring("texto:".length())), Set.of(),
						Optional.empty(), Optional.empty()));
			} else if (resposta.startsWith("pdf:")) {
				respostas.add(RespostaQuestao.dePdf(new ArquivoPdf(resposta.substring("pdf:".length()).strip(),
						"%PDF-1.4 conteúdo".getBytes(StandardCharsets.US_ASCII))));
			} else if (resposta.startsWith("arquivo:")) {
				respostas.add(RespostaQuestao.dePdf(new ArquivoPdf(resposta.substring("arquivo:".length()).strip(),
						"apenas texto".getBytes(StandardCharsets.UTF_8))));
			} else {
				throw new IllegalArgumentException("Resposta desconhecida: " + resposta);
			}
		}
		return respostas;
	}

	@Dado("que a sala {string} está ativa para as atividades, com o professor {string}, o monitor {string} e os alunos {string}")
	public void que_a_sala_esta_ativa(String nome, String professor, String monitor, String alunos) {
		var identificador = new SalaIdentificador(String.valueOf(salas.size() + 1));
		salas.put(identificador.toString(),
				new Sala(Optional.of(identificador), nome, new MateriaIdentificador("1"), Optional.empty(),
						Set.of(new Email(professor)), Set.of(new Email(monitor)), emails(alunos), 2,
						new CodigoConvite("ALG-7K2Q"), Set.of(), new Email(professor), false, Optional.empty(),
						List.of()));
	}

	@Dado("que o relógio das atividades marca {string}")
	@Quando("o relógio das atividades marca {string}")
	public void que_o_relogio_marca(String momento) {
		relogio.agora = LocalDateTime.parse(momento).atZone(ZoneId.systemDefault()).toInstant();
	}

	@Dado("que a coordenação arquivou a sala das atividades {string}")
	public void que_a_coordenacao_arquivou(String nome) {
		var sala = sala(nome).arquivar();
		salas.put(sala.getIdentificador().orElseThrow().toString(), sala);
	}

	@Dado("que acesso as atividades como {word} {string}")
	public void que_acesso_como(String papel, String email) {
		var autorizacao = switch (papel) {
		case "coordenador" -> Autorizacao.COORDENADOR;
		case "professor" -> Autorizacao.PROFESSOR;
		default -> Autorizacao.ALUNO;
		};
		when(segurancaServico.getUsuario()).thenReturn(email);
		when(segurancaServico.possuiAutorizacao(anyString()))
				.thenAnswer(chamada -> autorizacao.name().equals(chamada.getArgument(0)));
	}

	@Quando("eu publico na sala {string} a atividade {string} com prazo {string}, regra {string} e as questões:")
	public void eu_publico(String nomeSala, String titulo, String prazo, String textoRegra, DataTable tabela) {
		executar(() -> servico.publicar(sala(nomeSala).getIdentificador().orElseThrow(), titulo, Optional.empty(),
				LocalDateTime.parse(prazo), questoes(tabela), regra(textoRegra)));
	}

	@Dado("que existe na sala {string} a atividade {string} com prazo {string}, regra {string} e as questões:")
	public void que_existe_atividade(String nomeSala, String titulo, String prazo, String textoRegra,
			DataTable tabela) {
		var sala = sala(nomeSala);
		guardarNova(Atividade.publicar(sala.getIdentificador().orElseThrow(), titulo, Optional.empty(),
				LocalDateTime.parse(prazo), questoes(tabela), regra(textoRegra), sala.getProfessores().iterator().next(),
				servico.agora()));
	}

	@Dado("que {string} entregou a atividade {string} em {string} respondendo {string}")
	public void que_aluno_entregou(String aluno, String titulo, String momento, String texto) {
		guardarNovaEntrega(
				Entrega.entregar(atividade(titulo), new Email(aluno), respostas(texto), LocalDateTime.parse(momento)));
	}

	@Dado("que a entrega de {string} na atividade {string} foi corrigida com {string} pontos na questão {int}")
	public void que_a_entrega_foi_corrigida(String aluno, String titulo, String pontos, int questao) {
		var entrega = entrega(aluno, titulo).orElseThrow();
		var corrigida = entrega.corrigir(atividade(titulo), Map.of(questao - 1, numero(pontos)), Optional.empty(),
				servico.agora().isBefore(entrega.getEntregueEm()) ? entrega.getEntregueEm() : servico.agora());
		entregas.put(corrigida.getIdentificador().orElseThrow().toString(), corrigida);
	}

	@Quando("eu entrego a atividade {string} respondendo {string}")
	public void eu_entrego(String titulo, String texto) {
		executar(() -> entregaServico.entregar(identificador(titulo), respostas(texto)));
	}

	@Quando("eu corrijo a entrega de {string} na atividade {string} com {string} pontos na questão {int} e o comentário {string}")
	public void eu_corrijo(String aluno, String titulo, String pontos, int questao, String comentario) {
		var entrega = entrega(aluno, titulo).orElseThrow().getIdentificador().orElseThrow();
		executar(() -> entregaServico.corrigir(entrega, Map.of(questao - 1, numero(pontos)), Optional.of(comentario)));
	}

	@Quando("eu abro a entrega de {string} na atividade {string}")
	public void eu_abro_a_entrega(String aluno, String titulo) {
		var entrega = entrega(aluno, titulo).orElseThrow().getIdentificador().orElseThrow();
		executar(() -> entregaServico.buscar(entrega));
	}

	private void editar(String titulo, java.util.function.UnaryOperator<Atividade> mudanca) {
		var atual = atividade(titulo);
		var nova = mudanca.apply(atual);
		executar(() -> servico.editar(atual.getIdentificador().orElseThrow(), nova.getTitulo(), nova.getInstrucoes(),
				nova.getPrazo(), nova.getQuestoes(), nova.getAtraso()));
	}

	private static Atividade com(Atividade atual, String titulo, LocalDateTime prazo, List<Questao> questoes,
			RegraAtraso atraso) {
		return new Atividade(atual.getIdentificador(), atual.getSala(), atual.getAutor(), titulo, atual.getInstrucoes(),
				prazo, questoes, atraso, atual.getPublicadaEm(), atual.getEditadaEm());
	}

	@Quando("eu altero o título da atividade {string} para {string}")
	public void eu_altero_o_titulo(String titulo, String novo) {
		editar(titulo, atual -> com(atual, novo, atual.getPrazo(), atual.getQuestoes(), atual.getAtraso()));
	}

	@Quando("eu altero o prazo da atividade {string} para {string}")
	public void eu_altero_o_prazo(String titulo, String prazo) {
		var atual = atividade(titulo);
		executar(() -> servico.editar(atual.getIdentificador().orElseThrow(), atual.getTitulo(), atual.getInstrucoes(),
				LocalDateTime.parse(prazo), atual.getQuestoes(), atual.getAtraso()));
	}

	@Quando("eu altero os pontos da questão {int} da atividade {string} para {string}")
	public void eu_altero_os_pontos(int questao, String titulo, String pontos) {
		editar(titulo, atual -> {
			var questoes = new ArrayList<>(atual.getQuestoes());
			var original = questoes.get(questao - 1);
			questoes.set(questao - 1, new Questao(original.getEnunciado(), original.getTipo(), numero(pontos),
					original.getOpcoes(), original.getGabarito()));
			return com(atual, atual.getTitulo(), atual.getPrazo(), questoes, atual.getAtraso());
		});
	}

	@Quando("eu altero a regra de atraso da atividade {string} para {string}")
	public void eu_altero_a_regra(String titulo, String textoRegra) {
		editar(titulo, atual -> com(atual, atual.getTitulo(), atual.getPrazo(), atual.getQuestoes(), regra(textoRegra)));
	}

	@Quando("eu excluo a atividade {string}")
	public void eu_excluo(String titulo) {
		executar(() -> servico.excluir(identificador(titulo)));
	}

	@Entao("a atividade aceita a operação")
	public void a_atividade_aceita() {
		assertNull(excecaoCapturada, () -> "Recusada: " + excecaoCapturada.getMessage());
	}

	@Entao("a atividade recusa a operação com a mensagem {string}")
	public void a_atividade_recusa(String mensagem) {
		assertNotNull(excecaoCapturada, "A operação deveria ter sido recusada");
		assertEquals(mensagem, excecaoCapturada.getMessage());
	}

	@Entao("a atividade recusa a operação por falta de autorização")
	public void a_atividade_recusa_por_autorizacao() {
		assertInstanceOf(NaoAutorizadoExcecao.class, excecaoCapturada);
	}

	@Entao("a atividade {string} existe com {int} questões e {int} pontos no total")
	public void a_atividade_existe(String titulo, int questoes, int pontos) {
		var atividade = atividade(titulo);
		assertEquals(questoes, atividade.quantidadeQuestoes());
		assertEquals(0, BigDecimal.valueOf(pontos).compareTo(atividade.totalPontos()));
	}

	@Entao("a atividade {string} não existe mais")
	public void a_atividade_nao_existe(String titulo) {
		assertTrue(atividades.values().stream().noneMatch(atividade -> atividade.getTitulo().equals(titulo)));
	}

	@Entao("os alunos da sala recebem o aviso da atividade {string}")
	public void os_alunos_recebem_o_aviso(String titulo) {
		var aviso = eventos.stream().filter(AtividadePublicada.class::isInstance).map(AtividadePublicada.class::cast)
				.findFirst().orElseThrow(() -> new AssertionError("Nenhum aviso de atividade"));
		assertEquals(titulo, aviso.titulo());
		assertEquals(sala("Algoritmos").getAlunos(), Set.copyOf(aviso.getDestinatarios()));
		assertEquals("/sala/atividade/" + identificador(titulo) + "/visualizacao", aviso.getLink());
	}

	private static String rotulo(SituacaoEntrega situacao) {
		return switch (situacao) {
		case PENDENTE -> "pendente";
		case AGUARDANDO_CORRECAO -> "aguardando correção";
		case CORRIGIDA -> "corrigida";
		case NAO_ENTREGUE -> "não entregue";
		};
	}

	@Entao("a entrega de {string} na atividade {string} está {string}")
	public void a_entrega_esta(String aluno, String titulo, String situacao) {
		assertEquals(situacao, rotulo(entregaServico.situacao(atividade(titulo), entrega(aluno, titulo))));
	}

	@Entao("a nota de {string} na atividade {string} é {string}")
	public void a_nota_e(String aluno, String titulo, String nota) {
		var valor = entrega(aluno, titulo).orElseThrow().nota(atividade(titulo)).orElseThrow().valor();
		assertEquals(nota, formatar(valor));
	}

	@Entao("a nota de {string} na atividade {string} é {string}, com desconto de {string}")
	public void a_nota_e_com_desconto(String aluno, String titulo, String nota, String desconto) {
		var calculada = entrega(aluno, titulo).orElseThrow().nota(atividade(titulo)).orElseThrow();
		assertEquals(nota, formatar(calculada.valor()));
		assertEquals(desconto, formatar(calculada.desconto()));
	}

	@Entao("a entrega de {string} na atividade {string} ainda não tem nota")
	public void a_entrega_nao_tem_nota(String aluno, String titulo) {
		assertTrue(entrega(aluno, titulo).flatMap(entrega -> entrega.nota(atividade(titulo))).isEmpty());
	}

	@Entao("a entrega de {string} na atividade {string} é atrasada")
	public void a_entrega_e_atrasada(String aluno, String titulo) {
		assertTrue(atividade(titulo).atrasada(entrega(aluno, titulo).orElseThrow().getEntregueEm()));
	}

	@Entao("a entrega de {string} na atividade {string} não é atrasada")
	public void a_entrega_nao_e_atrasada(String aluno, String titulo) {
		assertFalse(atividade(titulo).atrasada(entrega(aluno, titulo).orElseThrow().getEntregueEm()));
	}

	@Entao("{string} recebe o aviso de nota revisada de {string} para {string}")
	public void recebe_o_aviso_de_nota(String aluno, String anterior, String nova) {
		var aviso = eventos.stream().filter(NotaRevisada.class::isInstance).map(NotaRevisada.class::cast).findFirst()
				.orElseThrow(() -> new AssertionError("Nenhum aviso de nota revisada"));
		assertEquals(List.of(new Email(aluno)), aviso.getDestinatarios());
		assertEquals(anterior, formatar(aviso.notaAnterior()));
		assertEquals(nova, formatar(aviso.notaNova()));
	}

	@Entao("nenhum aviso de nota revisada é enviado")
	public void nenhum_aviso_de_nota() {
		assertTrue(eventos.stream().noneMatch(NotaRevisada.class::isInstance));
	}
}
