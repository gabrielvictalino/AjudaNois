package br.com.ajudanois.ajudanois.dominio.sala.relatoriomonitoria;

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
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.SituacaoSala;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.spi.ISalaRepositorio;
import br.com.ajudanois.ajudanois.dominio.sala.relatoriomonitoria.spi.IRelatorioMonitoriaRepositorio;
import dev.sauloaraujo.d5.framework.dominio.AgregadoInexistenteExcecao;
import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;
import dev.sauloaraujo.d5.framework.dominio.spi.NaoAutorizadoExcecao;
import io.cucumber.java.pt.Dado;
import io.cucumber.java.pt.Entao;
import io.cucumber.java.pt.Quando;

public final class RelatorioMonitoriaStepDefinitions {
	private static final String TEXTO = "A turma teve dificuldade em laços aninhados.";
	private static final LocalDate INICIO = LocalDate.of(2025, 10, 1);
	private static final LocalDate FIM = LocalDate.of(2025, 10, 31);

	/** Salas guardadas, por nome. */
	private final Map<String, Sala> salas = new LinkedHashMap<>();
	/** Relatórios guardados, por identificador. */
	private final Map<String, RelatorioMonitoria> relatorios = new LinkedHashMap<>();
	private int proximoIdentificador = 1;

	private final ISegurancaServico segurancaServico = mock(ISegurancaServico.class);
	private final IRelatorioMonitoriaRepositorio repositorio = mock(IRelatorioMonitoriaRepositorio.class);
	private final ISalaRepositorio salaRepositorio = mock(ISalaRepositorio.class);
	private final RelatorioMonitoriaServico servico = new RelatorioMonitoriaServico(segurancaServico, repositorio,
			salaRepositorio);

	private @Nullable RuntimeException excecaoCapturada;

	public RelatorioMonitoriaStepDefinitions() {
		when(salaRepositorio.existePorIdentificador(any())).thenAnswer(chamada -> salaPorIdentificador(
				chamada.getArgument(0)).isPresent());
		when(salaRepositorio.buscarPorIdentificador(any()))
				.thenAnswer(chamada -> salaPorIdentificador(chamada.getArgument(0)).orElseThrow());

		when(repositorio.existePorIdentificador(any()))
				.thenAnswer(chamada -> relatorios.containsKey(chamada.getArgument(0).toString()));
		when(repositorio.buscarPorIdentificador(any())).thenAnswer(chamada -> {
			RelatorioMonitoriaIdentificador identificador = chamada.getArgument(0);
			var relatorio = relatorios.get(identificador.toString());
			if (relatorio == null) {
				throw new AgregadoInexistenteExcecao(
						RelatorioMonitoriaServico.IDENTIFICADOR_INEXISTENTE_MODELO.formatted(identificador));
			}
			return relatorio;
		});
		when(repositorio.existePorMonitor(any())).thenAnswer(chamada -> relatorios.values().stream()
				.anyMatch(relatorio -> relatorio.getMonitor().equals(chamada.getArgument(0))));
		when(repositorio.existeSalaAtivaComMonitor(any())).thenAnswer(chamada -> salas.values().stream()
				.anyMatch(sala -> sala.getSituacao() == SituacaoSala.ATIVA
						&& sala.getMonitores().contains(chamada.getArgument(0))));
		when(repositorio.incluir(any())).thenAnswer(chamada -> guardar(chamada.getArgument(0)));
		doAnswer(chamada -> {
			RelatorioMonitoria relatorio = chamada.getArgument(0);
			relatorios.put(relatorio.getIdentificador().orElseThrow().toString(), relatorio);
			return null;
		}).when(repositorio).alterar(any());
		doAnswer(chamada -> {
			relatorios.remove(chamada.getArgument(0).toString());
			return null;
		}).when(repositorio).excluir(any());
	}

	private Optional<Sala> salaPorIdentificador(SalaIdentificador identificador) {
		return salas.values().stream().filter(sala -> sala.getIdentificador().orElseThrow().equals(identificador))
				.findFirst();
	}

	private RelatorioMonitoria guardar(RelatorioMonitoria relatorio) {
		var identificador = new RelatorioMonitoriaIdentificador(String.valueOf(proximoIdentificador++));
		var guardado = new RelatorioMonitoria(Optional.of(identificador), relatorio.getSala(), relatorio.getMonitor(),
				relatorio.getTitulo(), relatorio.getPeriodo(), relatorio.getTexto(), relatorio.getAnexos(),
				Optional.of(relatorio.getSituacao()), relatorio.getEnviadoEm(), relatorio.getExcluidoEm());
		relatorios.put(identificador.toString(), guardado);
		return guardado;
	}

	private static Sala sala(String identificador, String nome, String professor, Set<Email> monitores,
			boolean arquivada) {
		return new Sala(Optional.of(new SalaIdentificador(identificador)), nome, new MateriaIdentificador("1"),
				Optional.empty(), Set.of(new Email(professor)), monitores, Set.of(), 2, CodigoConvite.gerar(), Set.of(),
				new Email(professor), arquivada, Optional.empty(), List.of());
	}

	private SalaIdentificador salaIdentificador(String nome) {
		return salas.get(nome).getIdentificador().orElseThrow();
	}

	private RelatorioMonitoria relatorioPorTitulo(String titulo) {
		return relatorios.values().stream().filter(relatorio -> relatorio.getTitulo().equals(titulo)).findFirst()
				.orElseThrow();
	}

	private RelatorioMonitoriaIdentificador identificador(String titulo) {
		return relatorioPorTitulo(titulo).getIdentificador().orElseThrow();
	}

	private RelatorioMonitoria novo(String sala, String monitor, String titulo, LocalDate inicio, LocalDate fim,
			String texto) {
		return new RelatorioMonitoria(Optional.empty(), salaIdentificador(sala), new Email(monitor), titulo,
				new PeriodoCoberto(inicio, fim), texto, List.of(), Optional.empty(), Optional.empty(), Optional.empty());
	}

	private void executar(Runnable acao) {
		excecaoCapturada = null;
		try {
			acao.run();
		} catch (RuntimeException excecao) {
			excecaoCapturada = excecao;
		}
	}

	private void definirUsuario(Autorizacao papel, String email) {
		when(segurancaServico.getUsuario()).thenReturn(email);
		when(segurancaServico.possuiAutorizacao(anyString()))
				.thenAnswer(chamada -> papel.name().equals(chamada.getArgument(0)));
	}

	private String usuario() {
		return segurancaServico.getUsuario();
	}

	@Dado("que a sala {string} tem o professor {string} e o monitor {string}")
	public void que_a_sala_tem_professor_e_monitor(String nome, String professor, String monitor) {
		var identificador = String.valueOf(salas.size() + 1);
		salas.put(nome, sala(identificador, nome, professor, Set.of(new Email(monitor)), false));
	}

	@Dado("que a sala {string} dos relatórios foi arquivada")
	public void que_a_sala_foi_arquivada(String nome) {
		salas.put(nome, salas.get(nome).arquivar());
	}

	@Dado("que {string} deixou de ser monitor da sala {string}")
	public void que_deixou_de_ser_monitor(String monitor, String nome) {
		var atual = salas.get(nome);
		var professor = atual.getProfessores().iterator().next().toString();
		salas.put(nome, sala(atual.getIdentificador().orElseThrow().toString(), nome, professor, Set.of(), false));
	}

	@Dado("que sou o aluno {string}")
	public void que_sou_o_aluno(String email) {
		definirUsuario(Autorizacao.ALUNO, email);
	}

	@Dado("que sou o professor {string}")
	public void que_sou_o_professor(String email) {
		definirUsuario(Autorizacao.PROFESSOR, email);
	}

	@Dado("que sou da coordenação")
	public void que_sou_da_coordenacao() {
		definirUsuario(Autorizacao.COORDENADOR, "coordenacao@ajudanois.edu");
	}

	@Dado("que o monitor {string} escreveu o rascunho {string} da sala {string}")
	public void que_o_monitor_escreveu_o_rascunho(String monitor, String titulo, String sala) {
		guardar(novo(sala, monitor, titulo, INICIO, FIM, TEXTO));
	}

	@Dado("que o monitor {string} enviou o relatório {string} da sala {string}")
	public void que_o_monitor_enviou_o_relatorio(String monitor, String titulo, String sala) {
		var rascunho = guardar(novo(sala, monitor, titulo, INICIO, FIM, TEXTO));
		var enviado = rascunho.enviar(LocalDateTime.of(2025, 11, 3, 14, 30));
		relatorios.put(enviado.getIdentificador().orElseThrow().toString(), enviado);
	}

	@Quando("eu escrevo o relatório {string} da sala {string} de {string} a {string}")
	public void eu_escrevo_o_relatorio(String titulo, String sala, String inicio, String fim) {
		executar(() -> servico
				.incluir(novo(sala, usuario(), titulo, LocalDate.parse(inicio), LocalDate.parse(fim), TEXTO)));
	}

	@Quando("eu escrevo o relatório {string} da sala {string} em nome de {string}")
	public void eu_escrevo_em_nome_de(String titulo, String sala, String monitor) {
		executar(() -> servico.incluir(novo(sala, monitor, titulo, INICIO, FIM, TEXTO)));
	}

	@Quando("eu escrevo o relatório {string} da sala {string} terminando amanhã")
	public void eu_escrevo_terminando_amanha(String titulo, String sala) {
		var hoje = LocalDate.now();
		executar(() -> servico.incluir(novo(sala, usuario(), titulo, hoje.minusDays(6), hoje.plusDays(1), TEXTO)));
	}

	@Quando("eu escrevo um relatório da sala {string} com um título de {int} caracteres")
	public void eu_escrevo_com_titulo_longo(String sala, int tamanho) {
		executar(() -> servico.incluir(novo(sala, usuario(), "a".repeat(tamanho), INICIO, FIM, TEXTO)));
	}

	@Quando("eu escrevo um relatório da sala {string} com um texto de {int} caracteres")
	public void eu_escrevo_com_texto_longo(String sala, int tamanho) {
		executar(() -> servico.incluir(novo(sala, usuario(), "Relatório", INICIO, FIM, "a".repeat(tamanho))));
	}

	@Quando("eu escrevo o relatório {string} da sala {string} com {int} anexos do tipo {string}")
	public void eu_escrevo_com_anexos(String titulo, String sala, int quantidade, String tipo) {
		executar(() -> {
			var anexos = new java.util.ArrayList<AnexoRelatorio>();
			for (var indice = 1; indice <= quantidade; indice++) {
				anexos.add(new AnexoRelatorio("anexo-" + indice, tipo, new byte[] { 1, 2, 3 }));
			}
			servico.incluir(new RelatorioMonitoria(Optional.empty(), salaIdentificador(sala), new Email(usuario()),
					titulo, new PeriodoCoberto(INICIO, FIM), TEXTO, anexos, Optional.empty(), Optional.empty(),
					Optional.empty()));
		});
	}

	@Entao("o relatório {string} tem {int} anexos")
	public void o_relatorio_tem_anexos(String titulo, int quantidade) {
		assertEquals(quantidade, relatorioPorTitulo(titulo).getAnexos().size());
	}

	private void alterar(String titulo, String novoTitulo, String sala) {
		var atual = relatorioPorTitulo(titulo);
		executar(() -> servico.alterar(new RelatorioMonitoria(atual.getIdentificador(), salaIdentificador(sala),
				atual.getMonitor(), novoTitulo, atual.getPeriodo(), atual.getTexto(), atual.getAnexos(), Optional.empty(),
				Optional.empty(), Optional.empty())));
	}

	@Quando("eu troco a sala do relatório {string} para {string}")
	public void eu_troco_a_sala(String titulo, String sala) {
		alterar(titulo, titulo, sala);
	}

	@Quando("eu troco o título do relatório {string} para {string}")
	public void eu_troco_o_titulo(String titulo, String novoTitulo) {
		var sala = salas.entrySet().stream()
				.filter(entrada -> entrada.getValue().getIdentificador().orElseThrow()
						.equals(relatorioPorTitulo(titulo).getSala()))
				.findFirst().orElseThrow().getKey();
		alterar(titulo, novoTitulo, sala);
	}

	@Quando("eu leio o relatório {string}")
	public void eu_leio_o_relatorio(String titulo) {
		executar(() -> servico.buscar(identificador(titulo)));
	}

	@Quando("eu envio o relatório {string}")
	public void eu_envio_o_relatorio(String titulo) {
		executar(() -> servico.enviar(identificador(titulo)));
	}

	@Quando("eu envio o relatório de identificador {string}")
	public void eu_envio_o_relatorio_de_identificador(String identificador) {
		executar(() -> servico.enviar(new RelatorioMonitoriaIdentificador(identificador)));
	}

	@Quando("eu excluo o relatório {string}")
	public void eu_excluo_o_relatorio(String titulo) {
		executar(() -> servico.excluir(identificador(titulo)));
	}

	@Entao("a ação no relatório é concluída")
	public void a_acao_e_concluida() {
		assertNull(excecaoCapturada);
	}

	@Entao("a ação no relatório é recusada por falta de autorização")
	public void a_acao_e_recusada_por_falta_de_autorizacao() {
		assertInstanceOf(NaoAutorizadoExcecao.class, excecaoCapturada);
	}

	@Entao("a ação no relatório é recusada com a mensagem {string}")
	public void a_acao_e_recusada_com_a_mensagem(String mensagem) {
		assertNotNull(excecaoCapturada);
		assertEquals(mensagem, excecaoCapturada.getMessage());
	}

	@Entao("o relatório {string} está na situação {string}, escrito por {string}")
	public void o_relatorio_esta_na_situacao_escrito_por(String titulo, String situacao, String monitor) {
		var relatorio = relatorioPorTitulo(titulo);
		assertEquals(SituacaoRelatorio.valueOf(situacao), relatorio.getSituacao());
		assertEquals(new Email(monitor), relatorio.getMonitor());
	}

	@Entao("o relatório {string} está na situação {string}, com a data do envio")
	public void o_relatorio_esta_enviado(String titulo, String situacao) {
		var relatorio = relatorioPorTitulo(titulo);
		assertEquals(SituacaoRelatorio.valueOf(situacao), relatorio.getSituacao());
		assertTrue(relatorio.getEnviadoEm().isPresent());
	}

	@Entao("o relatório {string} está na situação {string}, com a data da exclusão")
	public void o_relatorio_esta_excluido(String titulo, String situacao) {
		var relatorio = relatorioPorTitulo(titulo);
		assertEquals(SituacaoRelatorio.valueOf(situacao), relatorio.getSituacao());
		assertTrue(relatorio.getExcluidoEm().isPresent());
	}

	@Entao("existem {int} relatórios da sala {string}")
	public void existem_relatorios_da_sala(int quantidade, String sala) {
		var identificador = salaIdentificador(sala);
		assertEquals(quantidade,
				relatorios.values().stream().filter(relatorio -> relatorio.getSala().equals(identificador)).count());
	}

	@Entao("o relatório {string} aparece para mim só como excluído")
	public void o_relatorio_aparece_so_como_excluido(String titulo) {
		var autorizacoes = servico.criarAutorizacoes(Optional.of(identificador(titulo)));
		assertTrue(autorizacoes.getVisualizar());
		assertFalse(autorizacoes.getBuscar());
	}
}
