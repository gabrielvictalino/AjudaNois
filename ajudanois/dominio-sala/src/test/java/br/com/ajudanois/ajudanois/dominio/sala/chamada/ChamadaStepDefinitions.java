package br.com.ajudanois.ajudanois.dominio.sala.chamada;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Arrays;
import java.util.Comparator;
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
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.SalaArquivada;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.SalaIdentificador;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.spi.ISalaRepositorio;
import br.com.ajudanois.ajudanois.dominio.sala.EncerramentoNaSalaArquivada;
import br.com.ajudanois.ajudanois.dominio.sala.avaliacaopostada.spi.IAvaliacaoPostadaRepositorio;
import br.com.ajudanois.ajudanois.dominio.sala.chamada.spi.IChamadaRepositorio;
import br.com.ajudanois.ajudanois.dominio.sala.postagem.DadosAula;
import br.com.ajudanois.ajudanois.dominio.sala.postagem.Link;
import br.com.ajudanois.ajudanois.dominio.sala.postagem.Postagem;
import br.com.ajudanois.ajudanois.dominio.sala.postagem.PostagemIdentificador;
import br.com.ajudanois.ajudanois.dominio.sala.postagem.spi.IPostagemRepositorio;
import br.com.ajudanois.ajudanois.dominio.sala.tipopostagem.TipoPostagemSistema;
import dev.sauloaraujo.d5.framework.dominio.AgregadoInexistenteExcecao;
import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;
import dev.sauloaraujo.d5.framework.dominio.spi.NaoAutorizadoExcecao;
import io.cucumber.java.pt.Dado;
import io.cucumber.java.pt.Entao;
import io.cucumber.java.pt.Quando;

public final class ChamadaStepDefinitions {
	/** Relógio que os cenários avançam (RN006). */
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

	private final Relogio relogio = new Relogio();
	private LocalDateTime inicioAula = LocalDateTime.of(2026, 1, 5, 14, 0);
	private final Map<String, Sala> salas = new LinkedHashMap<>();
	private final Map<String, Chamada> chamadas = new LinkedHashMap<>();
	private int proximaChamada = 1;

	private final ISegurancaServico segurancaServico = mock(ISegurancaServico.class);
	private final IChamadaRepositorio repositorio = mock(IChamadaRepositorio.class);
	private final ISalaRepositorio salaRepositorio = mock(ISalaRepositorio.class);
	private final IPostagemRepositorio postagemRepositorio = mock(IPostagemRepositorio.class);
	private final ChamadaServico servico = new ChamadaServico(segurancaServico, repositorio, salaRepositorio,
			postagemRepositorio, relogio);

	private @Nullable RuntimeException excecaoCapturada;

	public ChamadaStepDefinitions() {
		when(salaRepositorio.existePorIdentificador(any()))
				.thenAnswer(chamada -> salas.containsKey(chamada.getArgument(0).toString()));
		when(salaRepositorio.buscarPorIdentificador(any()))
				.thenAnswer(chamada -> salas.get(chamada.getArgument(0).toString()));

		when(repositorio.existePorIdentificador(any()))
				.thenAnswer(chamada -> chamadas.containsKey(chamada.getArgument(0).toString()));
		when(repositorio.buscarPorIdentificador(any())).thenAnswer(chamada -> {
			ChamadaIdentificador identificador = chamada.getArgument(0);
			var encontrada = chamadas.get(identificador.toString());
			if (encontrada == null) {
				throw new AgregadoInexistenteExcecao(
						ChamadaServico.IDENTIFICADOR_INEXISTENTE_MODELO.formatted(identificador));
			}
			return encontrada;
		});
		when(repositorio.incluir(any())).thenAnswer(chamada -> guardarNova(chamada.getArgument(0)));
		doAnswer(chamada -> {
			Chamada alterada = chamada.getArgument(0);
			chamadas.put(alterada.getIdentificador().orElseThrow().toString(), alterada);
			return null;
		}).when(repositorio).alterar(any());
		when(repositorio.existeNaoCanceladaNoDia(any(), any())).thenAnswer(chamada -> {
			SalaIdentificador sala = chamada.getArgument(0);
			LocalDate dia = chamada.getArgument(1);
			return chamadas.values().stream().anyMatch(
					registrada -> registrada.getSala().equals(sala) && registrada.getDia().equals(dia)
							&& !registrada.isCancelada());
		});
		when(repositorio.existeCodigo(any())).thenAnswer(chamada -> chamadas.values().stream()
				.anyMatch(registrada -> registrada.getCodigo().equals(Optional.of(chamada.getArgument(0)))));
		when(repositorio.buscarPorCodigo(any())).thenAnswer(chamada -> chamadas.values().stream()
				.filter(registrada -> registrada.getCodigo().equals(Optional.of(chamada.getArgument(0))))
				.findFirst());
		when(repositorio.listarPorSala(any())).thenAnswer(chamada -> chamadas.values().stream()
				.filter(registrada -> registrada.getSala().equals(chamada.getArgument(0)))
				.sorted(Comparator.comparing(Chamada::getAbertaEm).reversed()).toList());
		when(repositorio.listarPorAluno(any())).thenAnswer(chamada -> chamadas.values().stream()
				.filter(registrada -> registrada.getAlunos().contains(chamada.getArgument(0))).toList());
	}

	private Chamada guardarNova(Chamada nova) {
		var identificador = new ChamadaIdentificador(String.valueOf(proximaChamada++));
		var guardada = new Chamada(Optional.of(identificador), nova.getSala(), nova.getTitulo(), nova.getDia(),
				nova.getForma(), nova.getLimiteHoras(), nova.getCodigo(), nova.getAbertaPor(), nova.getAbertaEm(),
				nova.getEncerradaEm(), nova.isCancelada(), nova.getAlunos(), nova.getPresencas(), nova.getAula());
		chamadas.put(identificador.toString(), guardada);
		return guardada;
	}

	private void guardar(Chamada chamada) {
		chamadas.put(chamada.getIdentificador().orElseThrow().toString(), chamada);
	}

	private Chamada chamada(String titulo) {
		return chamadas.values().stream().filter(chamada -> chamada.getTitulo().equals(titulo)).findFirst()
				.orElseThrow();
	}

	private ChamadaIdentificador identificador(String titulo) {
		return chamada(titulo).getIdentificador().orElseThrow();
	}

	private Sala sala(String nome) {
		return salas.values().stream().filter(sala -> sala.getNome().equals(nome)).findFirst().orElseThrow();
	}

	private SalaIdentificador identificadorSala(String nome) {
		return sala(nome).getIdentificador().orElseThrow();
	}

	private void trocarSala(Sala sala) {
		salas.put(sala.getIdentificador().orElseThrow().toString(), sala);
	}

	private LocalDateTime agora() {
		return servico.agora();
	}

	private void executar(Runnable acao) {
		try {
			acao.run();
		} catch (RuntimeException excecao) {
			excecaoCapturada = excecao;
		}
	}

	private static Set<Email> emails(String lista) {
		return Arrays.stream(lista.split(",")).map(String::strip).map(Email::new).collect(Collectors.toSet());
	}

	@Dado("que a sala {string} está ativa para a chamada, com o professor {string}, o monitor {string} e os alunos {string}")
	public void que_a_sala_esta_ativa(String nome, String professor, String monitor, String alunos) {
		var identificador = new SalaIdentificador(String.valueOf(salas.size() + 1));
		var sala = new Sala(Optional.of(identificador), nome, new MateriaIdentificador("1"), Optional.empty(),
				Set.of(new Email(professor)), Set.of(new Email(monitor)), emails(alunos), 2,
				new CodigoConvite("ALG-7K2Q"), Set.of(), new Email(professor), false, Optional.empty(), List.of());
		trocarSala(sala);
	}

	@Dado("que o relógio marca {string}")
	public void que_o_relogio_marca(String momento) {
		relogio.agora = LocalDateTime.parse(momento).atZone(ZoneId.systemDefault()).toInstant();
	}

	@Dado("o relógio avança {int} horas")
	public void o_relogio_avanca(int horas) {
		relogio.agora = relogio.agora.plus(Duration.ofHours(horas));
	}

	@Dado("que acesso a presença como {word} {string}")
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

	private void existeChamada(String nomeSala, String titulo, FormaRegistro forma, Optional<Integer> limite) {
		var sala = sala(nomeSala);
		var nova = Chamada.abrir(sala.getIdentificador().orElseThrow(), titulo, forma, limite, sala.getAlunos(),
				sala.getProfessores().iterator().next(), agora(), CodigoPresenca::gerar, Optional.empty());
		guardarNova(nova);
	}

	@Dado("que existe na sala {string} a chamada {string} pelo link")
	public void que_existe_chamada_pelo_link(String sala, String titulo) {
		existeChamada(sala, titulo, FormaRegistro.PELO_LINK, Optional.empty());
	}

	@Dado("que existe na sala {string} a chamada {string} manual")
	public void que_existe_chamada_manual(String sala, String titulo) {
		existeChamada(sala, titulo, FormaRegistro.MANUAL, Optional.empty());
	}

	@Dado("que existe na sala {string} a chamada {string} pelo link, com tempo limite de {int} horas")
	public void que_existe_chamada_com_limite(String sala, String titulo, int horas) {
		existeChamada(sala, titulo, FormaRegistro.PELO_LINK, Optional.of(horas));
	}

	@Dado("que a chamada {string} foi cancelada")
	public void que_a_chamada_foi_cancelada(String titulo) {
		guardar(chamada(titulo).cancelar());
	}

	@Dado("que a chamada {string} foi encerrada")
	public void que_a_chamada_foi_encerrada(String titulo) {
		guardar(chamada(titulo).encerrar(agora()));
	}

	@Dado("que {string} marcou presença pelo link da chamada {string}")
	public void que_aluno_marcou_presenca(String aluno, String titulo) {
		guardar(chamada(titulo).marcarPeloLink(new Email(aluno), agora()));
	}

	@Dado("que eu marquei presença pelo link da chamada {string}")
	public void que_eu_marquei_presenca(String titulo) {
		servico.marcarPeloLink(chamada(titulo).getCodigo().orElseThrow().toString());
	}

	@Dado("que a coordenação arquivou a sala {string}")
	public void que_a_coordenacao_arquivou(String nome) {
		trocarSala(sala(nome).arquivar());
		// F04 publica o arquivamento; o ouvinte da F11 encerra a chamada aberta (RN012).
		new EncerramentoNaSalaArquivada(repositorio, mock(IAvaliacaoPostadaRepositorio.class))
				.receber(new SalaArquivada(identificadorSala(nome), agora()));
	}

	@Dado("que a coordenação desarquivou a sala {string}")
	public void que_a_coordenacao_desarquivou(String nome) {
		trocarSala(sala(nome).desarquivar());
	}

	@Dado("que {string} entrou depois na sala {string}")
	public void que_aluno_entrou_depois(String aluno, String nome) {
		trocarSala(sala(nome).entrar(new Email(aluno), agora().toLocalDate()));
	}

	@Dado("que {string} deixou a sala {string}")
	public void que_aluno_deixou(String aluno, String nome) {
		trocarSala(sala(nome).retirarAluno(new Email(aluno)));
	}

	@Quando("eu abro na sala {string} a chamada {string} pelo link")
	public void eu_abro_pelo_link(String sala, String titulo) {
		executar(() -> servico.abrir(identificadorSala(sala), titulo, FormaRegistro.PELO_LINK, Optional.empty(),
				Optional.empty()));
	}

	@Quando("eu abro na sala {string} a chamada {string} manual")
	public void eu_abro_manual(String sala, String titulo) {
		executar(() -> servico.abrir(identificadorSala(sala), titulo, FormaRegistro.MANUAL, Optional.empty(),
				Optional.empty()));
	}

	@Quando("eu abro na sala {string} a chamada {string} pelo link, com tempo limite de {int} horas")
	public void eu_abro_com_limite(String sala, String titulo, int horas) {
		executar(() -> servico.abrir(identificadorSala(sala), titulo, FormaRegistro.PELO_LINK, Optional.of(horas),
				Optional.empty()));
	}

	@Dado("que a aula começa daqui a {int} horas")
	public void que_a_aula_comeca_daqui_a(int horas) {
		inicioAula = servico.agora().plusHours(horas);
	}

	/** Aula publicada no mural da sala dada (F06), simulada só com a sala e o modelo. */
	private PostagemIdentificador aula(String identificador, String nomeSala) {
		var postagem = mock(Postagem.class);
		// Uma sala que não está no contexto é outra sala qualquer.
		var sala = salas.values().stream().anyMatch(registrada -> registrada.getNome().equals(nomeSala))
				? identificadorSala(nomeSala)
				: new SalaIdentificador("999");
		when(postagem.getSala()).thenReturn(sala);
		when(postagem.getModelo()).thenReturn(TipoPostagemSistema.AULA);
		when(postagem.getAula()).thenReturn(Optional.of(new DadosAula(inicioAula.toLocalDate(), inicioAula.toLocalTime(),
				new Link("https://meet.google.com/abc"))));
		var aula = new PostagemIdentificador(identificador);
		when(postagemRepositorio.existePorIdentificador(aula)).thenReturn(true);
		when(postagemRepositorio.buscarPorIdentificador(aula)).thenReturn(postagem);
		return aula;
	}

	@Quando("eu abro na sala {string} a chamada {string} pelo link, ligada à aula {string} da sala {string}")
	public void eu_abro_ligada_a_aula(String sala, String titulo, String aula, String salaDaAula) {
		var identificador = aula(aula, salaDaAula);
		executar(() -> servico.abrir(identificadorSala(sala), titulo, FormaRegistro.PELO_LINK, Optional.empty(),
				Optional.of(identificador)));
	}

	@Entao("a chamada {string} está ligada à aula {string}")
	public void a_chamada_esta_ligada_a_aula(String titulo, String aula) {
		assertEquals(Optional.of(new PostagemIdentificador(aula)), chamada(titulo).getAula());
	}

	@Quando("eu altero o título da chamada {string} para {string}")
	public void eu_altero_o_titulo(String titulo, String novo) {
		executar(() -> servico.editar(identificador(titulo), novo));
	}

	@Quando("eu marco presença pelo link da chamada {string}")
	public void eu_marco_presenca_pelo_link(String titulo) {
		executar(() -> servico.marcarPeloLink(chamada(titulo).getCodigo().orElseThrow().toString()));
	}

	@Quando("eu marco presença pelo código {string}")
	public void eu_marco_presenca_pelo_codigo(String codigo) {
		executar(() -> servico.marcarPeloLink(codigo));
	}

	@Quando("eu marco a minha presença na chamada {string}")
	public void eu_marco_a_minha_presenca(String titulo) {
		executar(() -> servico.marcarMinhaPresenca(identificador(titulo)));
	}

	@Quando("eu marco a presença de {string} na chamada {string}")
	public void eu_marco_a_presenca_de(String aluno, String titulo) {
		executar(() -> servico.marcarManualmente(identificador(titulo), new Email(aluno)));
	}

	@Quando("eu retiro a presença de {string} na chamada {string}")
	public void eu_retiro_a_presenca_de(String aluno, String titulo) {
		executar(() -> servico.retirarPresenca(identificador(titulo), new Email(aluno)));
	}

	@Quando("eu encerro a chamada {string}")
	public void eu_encerro(String titulo) {
		executar(() -> servico.encerrar(identificador(titulo)));
	}

	@Quando("eu cancelo a chamada {string}")
	public void eu_cancelo(String titulo) {
		executar(() -> servico.cancelar(identificador(titulo)));
	}

	@Entao("a chamada aceita a operação")
	public void a_chamada_aceita_a_operacao() {
		assertNull(excecaoCapturada);
	}

	@Entao("a chamada recusa a operação por falta de autorização")
	public void a_chamada_recusa_por_falta_de_autorizacao() {
		assertInstanceOf(NaoAutorizadoExcecao.class, excecaoCapturada);
		excecaoCapturada = null;
	}

	@Entao("a chamada recusa a operação com a mensagem {string}")
	public void a_chamada_recusa_com_a_mensagem(String mensagem) {
		assertNotNull(excecaoCapturada);
		assertEquals(mensagem, excecaoCapturada.getMessage());
		excecaoCapturada = null;
	}

	@Entao("a chamada {string} está {word}")
	public void a_chamada_esta(String titulo, String situacao) {
		var esperada = switch (situacao) {
		case "aberta" -> SituacaoChamada.ABERTA;
		case "encerrada" -> SituacaoChamada.ENCERRADA;
		default -> SituacaoChamada.CANCELADA;
		};
		assertEquals(esperada, servico.situacao(chamada(titulo)));
	}

	@Entao("a chamada {string} tem link de presença")
	public void a_chamada_tem_link(String titulo) {
		assertTrue(chamada(titulo).getCodigo().isPresent());
	}

	@Entao("a chamada {string} não tem link de presença")
	public void a_chamada_nao_tem_link(String titulo) {
		assertTrue(chamada(titulo).getCodigo().isEmpty());
	}

	@Entao("a chamada {string} foi aberta por {string} no dia {string}")
	public void a_chamada_foi_aberta_por(String titulo, String email, String dia) {
		var chamada = chamada(titulo);
		assertEquals(new Email(email), chamada.getAbertaPor());
		assertEquals(LocalDate.parse(dia), chamada.getDia());
		assertEquals(sala("Algoritmos").getAlunos(), chamada.getAlunos());
	}

	@Entao("existe a chamada {string}")
	public void existe_a_chamada(String titulo) {
		assertNotNull(chamada(titulo));
	}

	@Entao("{string} está presente na chamada {string} pelo link, às {string}")
	public void esta_presente_pelo_link(String aluno, String titulo, String momento) {
		var presenca = chamada(titulo).presenca(new Email(aluno)).orElseThrow();
		assertFalse(presenca.manual());
		assertEquals(LocalDateTime.parse(momento), presenca.registradaEm());
	}

	@Entao("{string} está presente na chamada {string}, marcada à mão por {string}")
	public void esta_presente_manual(String aluno, String titulo, String responsavel) {
		var presenca = chamada(titulo).presenca(new Email(aluno)).orElseThrow();
		assertTrue(presenca.manual());
		assertEquals(Optional.of(new Email(responsavel)), presenca.responsavel());
	}

	@Entao("{string} está ausente na chamada {string}")
	public void esta_ausente(String aluno, String titulo) {
		var chamada = chamada(titulo);
		assertTrue(chamada.getAlunos().contains(new Email(aluno)));
		assertFalse(chamada.presente(new Email(aluno)));
	}

	@Entao("as chamadas {string} e {string} têm links diferentes")
	public void tem_links_diferentes(String uma, String outra) {
		assertNotEquals(chamada(uma).getCodigo().orElseThrow(), chamada(outra).getCodigo().orElseThrow());
	}

	@Entao("a frequência de {string} na sala {string} é de {int} presença(s) em {int} chamada(s) encerrada(s), {int}%")
	public void a_frequencia_e(String aluno, String nomeSala, int presencas, int total, int percentual) {
		var frequencia = servico.calcularFrequencia(identificadorSala(nomeSala), new Email(aluno));
		assertEquals(presencas, frequencia.presencas());
		assertEquals(total, frequencia.chamadas());
		assertEquals(Optional.of(percentual), frequencia.percentual());
	}
}
