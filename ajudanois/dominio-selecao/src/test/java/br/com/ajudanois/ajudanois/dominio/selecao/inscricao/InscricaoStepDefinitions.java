package br.com.ajudanois.ajudanois.dominio.selecao.inscricao;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import br.com.ajudanois.ajudanois.dominio.Email;
import br.com.ajudanois.ajudanois.dominio.administrativo.materia.Materia;
import br.com.ajudanois.ajudanois.dominio.administrativo.materia.MateriaCodigo;
import br.com.ajudanois.ajudanois.dominio.administrativo.materia.MateriaIdentificador;
import br.com.ajudanois.ajudanois.dominio.administrativo.materia.spi.IMateriaRepositorio;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.SalaIdentificador;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.SalaServico;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.spi.ISalaRepositorio;
import br.com.ajudanois.ajudanois.dominio.evento.IPublicadorEventos;
import br.com.ajudanois.ajudanois.dominio.selecao.historico.DisciplinaAprovada;
import br.com.ajudanois.ajudanois.dominio.selecao.historico.EnvioHistorico;
import br.com.ajudanois.ajudanois.dominio.selecao.historico.HistoricoAcademico;
import br.com.ajudanois.ajudanois.dominio.selecao.historico.Semestre;
import br.com.ajudanois.ajudanois.dominio.selecao.historico.spi.IHistoricoAcademicoRepositorio;
import br.com.ajudanois.ajudanois.dominio.selecao.inscricao.spi.IInscricaoRepositorio;
import br.com.ajudanois.ajudanois.dominio.selecao.processoseletivo.Formulario;
import br.com.ajudanois.ajudanois.dominio.selecao.processoseletivo.PeriodoInscricao;
import br.com.ajudanois.ajudanois.dominio.selecao.processoseletivo.Pergunta;
import br.com.ajudanois.ajudanois.dominio.selecao.processoseletivo.ProcessoSeletivo;
import br.com.ajudanois.ajudanois.dominio.selecao.processoseletivo.ProcessoSeletivoAutorizacoes;
import br.com.ajudanois.ajudanois.dominio.selecao.processoseletivo.ProcessoSeletivoIdentificador;
import br.com.ajudanois.ajudanois.dominio.selecao.processoseletivo.ProcessoSeletivoServico;
import br.com.ajudanois.ajudanois.dominio.selecao.processoseletivo.TipoPergunta;
import br.com.ajudanois.ajudanois.dominio.selecao.processoseletivo.spi.IProcessoSeletivoRepositorio;
import dev.sauloaraujo.d5.framework.dominio.AgregadoInexistenteExcecao;
import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;
import dev.sauloaraujo.d5.framework.dominio.spi.NaoAutorizadoExcecao;
import io.cucumber.java.pt.Dado;
import io.cucumber.java.pt.Entao;
import io.cucumber.java.pt.Quando;

public final class InscricaoStepDefinitions {
	/** Formulário de todos os processos do cenário: texto obrigatório, turno e carta em PDF. */
	private static final List<Pergunta> PERGUNTAS = List.of(
			new Pergunta("Por que você quer ser monitor?", TipoPergunta.TEXTO_LONGO, true, List.of()),
			new Pergunta("Turno disponível", TipoPergunta.MULTIPLA_ESCOLHA, false, List.of("Manhã", "Tarde")),
			new Pergunta("Carta de apresentação", TipoPergunta.ENVIO_ARQUIVO, false, List.of()));

	private final Map<String, Materia> materias = new HashMap<>();
	private final Map<String, ProcessoSeletivo> processos = new LinkedHashMap<>();
	private final Map<String, Inscricao> inscricoes = new LinkedHashMap<>();
	private final Map<String, List<ArquivoResposta>> arquivos = new HashMap<>();
	private final Map<String, HistoricoAcademico> historicos = new HashMap<>();

	private final ISegurancaServico segurancaServico = mock(ISegurancaServico.class);
	private final IInscricaoRepositorio repositorio = mock(IInscricaoRepositorio.class);
	private final IProcessoSeletivoRepositorio processoRepositorio = mock(IProcessoSeletivoRepositorio.class);
	private final IMateriaRepositorio materiaRepositorio = mock(IMateriaRepositorio.class);
	private final IHistoricoAcademicoRepositorio historicoRepositorio = mock(IHistoricoAcademicoRepositorio.class);

	private int horasVigentes = 10;
	private int proximoProcesso = 1;
	private int proximaInscricao = 1;
	private LocalDate hoje = LocalDate.now();
	private String usuario = "";
	private String papel = "";
	private RuntimeException excecaoCapturada;

	public InscricaoStepDefinitions() {
		when(segurancaServico.getUsuario()).thenAnswer(chamada -> usuario);
		when(segurancaServico.possuiAutorizacao(anyString()))
				.thenAnswer(chamada -> papel.equals(chamada.getArgument(0)));

		when(materiaRepositorio.existePorIdentificador(any()))
				.thenAnswer(chamada -> materias.containsKey(chamada.getArgument(0).toString()));
		when(materiaRepositorio.buscarPorIdentificador(any()))
				.thenAnswer(chamada -> buscar(materias, chamada.getArgument(0).toString()));

		when(historicoRepositorio.existePorIdentificador(any()))
				.thenAnswer(chamada -> historicos.containsKey(chamada.getArgument(0).toString()));
		when(historicoRepositorio.buscarPorIdentificador(any()))
				.thenAnswer(chamada -> buscar(historicos, chamada.getArgument(0).toString()));

		when(processoRepositorio.existePorIdentificador(any()))
				.thenAnswer(chamada -> processos.containsKey(chamada.getArgument(0).toString()));
		when(processoRepositorio.buscarPorIdentificador(any()))
				.thenAnswer(chamada -> buscar(processos, chamada.getArgument(0).toString()));

		when(repositorio.existePorIdentificador(any()))
				.thenAnswer(chamada -> inscricoes.containsKey(chamada.getArgument(0).toString()));
		when(repositorio.buscarPorIdentificador(any()))
				.thenAnswer(chamada -> buscar(inscricoes, chamada.getArgument(0).toString()));
		when(repositorio.incluir(any())).thenAnswer(chamada -> {
			Inscricao nova = chamada.getArgument(0);
			var salva = comIdentificador(nova, String.valueOf(proximaInscricao++));
			guardar(salva);
			return salva;
		});
		doAnswer(chamada -> {
			guardar(chamada.getArgument(0));
			return null;
		}).when(repositorio).alterar(any());
		when(repositorio.doAlunoNoProcesso(any(), any())).thenAnswer(chamada -> inscricoes.values().stream()
				.filter(inscricao -> inscricao.getProcesso().equals(chamada.getArgument(0))
						&& inscricao.getAluno().equals(chamada.getArgument(1)))
				.findFirst());
		when(repositorio.doAluno(any())).thenAnswer(chamada -> inscricoes.values().stream()
				.filter(inscricao -> inscricao.getAluno().equals(chamada.getArgument(0)))
				.sorted(Comparator.comparing(Inscricao::getInscritaEm).reversed()).toList());
		doAnswer(chamada -> {
			arquivos.put(chamada.getArgument(0).toString(), List.copyOf(chamada.<List<ArquivoResposta>>getArgument(1)));
			return null;
		}).when(repositorio).guardarArquivos(any(), any());
		when(repositorio.buscarArquivo(any(), anyInt())).thenAnswer(chamada -> arquivos
				.getOrDefault(chamada.getArgument(0).toString(), List.of()).stream()
				.filter(arquivo -> arquivo.getPergunta() == (int) chamada.getArgument(1)).findFirst());
	}

	private static <T> T buscar(Map<String, T> mapa, String chave) {
		var valor = mapa.get(chave);
		if (valor == null) {
			throw new AgregadoInexistenteExcecao("inexistente");
		}
		return valor;
	}

	private Clock relogio() {
		return Clock.fixed(hoje.atTime(10, 0).toInstant(ZoneOffset.UTC), ZoneOffset.UTC);
	}

	private InscricaoServico servico() {
		return new InscricaoServico(segurancaServico, repositorio, processoRepositorio, materiaRepositorio,
				historicoRepositorio, () -> Optional.of(horasVigentes), relogio());
	}

	private ProcessoSeletivoServico processoServico() {
		var salaRepositorio = mock(ISalaRepositorio.class);
		return new ProcessoSeletivoServico(segurancaServico, processoRepositorio, repositorio, materiaRepositorio,
				salaRepositorio, new SalaServico(segurancaServico, salaRepositorio, materiaRepositorio, evento -> {
				}),
				mock(IPublicadorEventos.class), relogio());
	}

	private void guardar(Inscricao inscricao) {
		inscricoes.put(inscricao.getIdentificador().orElseThrow().toString(), inscricao);
	}

	private static Inscricao comIdentificador(Inscricao inscricao, String identificador) {
		return new Inscricao(Optional.of(new InscricaoIdentificador(identificador)), inscricao.getProcesso(),
				inscricao.getAluno(), inscricao.getVersaoFormulario(), inscricao.getRespostas(),
				inscricao.getInscritaEm(), inscricao.getSituacao(), inscricao.getSalasAlocadas(),
				inscricao.getHorasMonitoria());
	}

	private ProcessoSeletivo processo(String titulo) {
		return processos.values().stream().filter(processo -> processo.getTitulo().equals(titulo)).findFirst()
				.orElseThrow();
	}

	private ProcessoSeletivoIdentificador identificador(String titulo) {
		return processo(titulo).getIdentificador().orElseThrow();
	}

	private void guardarProcesso(ProcessoSeletivo processo) {
		processos.put(processo.getIdentificador().orElseThrow().toString(), processo);
	}

	private ProcessoSeletivo comFormulario(ProcessoSeletivo processo, Formulario formulario,
			Optional<BigDecimal> notaMinima, boolean cancelado) {
		return new ProcessoSeletivo(processo.getIdentificador(), processo.getTitulo(), processo.getMateria(),
				processo.getSemestre(), processo.getVagas(), processo.getInscricoes(), processo.getSalas(), notaMinima,
				processo.getDescricao(), formulario, processo.getResponsavel(), cancelado, processo.isFinalizado(),
				processo.isInscricoesFinalizadas());
	}

	private Inscricao inscricao(String aluno, String titulo) {
		return inscricoes.values().stream().filter(inscricao -> inscricao.getProcesso().equals(identificador(titulo))
				&& inscricao.getAluno().equals(new Email(aluno))).findFirst().orElseThrow();
	}

	private void executar(Runnable acao) {
		excecaoCapturada = null;
		try {
			acao.run();
		} catch (RuntimeException excecao) {
			excecaoCapturada = excecao;
		}
	}

	private void comoAluno(String aluno, Runnable acao) {
		var usuarioAntes = usuario;
		var papelAntes = papel;
		usuario = aluno;
		papel = "ALUNO";
		try {
			acao.run();
		} finally {
			usuario = usuarioAntes;
			papel = papelAntes;
		}
	}

	private static byte[] conteudo(String arquivo, int kilobytes) {
		var bytes = new byte[kilobytes * 1024];
		var cabecalho = (arquivo.endsWith(".pdf") ? "%PDF-1.7\n" : "\u0089PNG\r\n").getBytes(StandardCharsets.ISO_8859_1);
		System.arraycopy(cabecalho, 0, bytes, 0, cabecalho.length);
		return bytes;
	}

	private void inscrever(String titulo, List<RespostaFormulario> respostas, List<ArquivoResposta> enviados) {
		executar(() -> servico().inscrever(identificador(titulo), processo(titulo).getFormulario().getVersao(),
				respostas, enviados));
	}

	private static List<RespostaFormulario> texto(String resposta) {
		return List.of(new RespostaFormulario(1, List.of(resposta)));
	}

	@Dado("que a matéria de código {string} tem a professora {string}")
	public void que_a_materia_tem_a_professora(String codigo, String professora) {
		materias.put(codigo, new Materia(Optional.of(new MateriaIdentificador(codigo)), new MateriaCodigo(codigo),
				"Matéria " + codigo, Optional.empty(), Set.of(new Email(professora)), Optional.of(false)));
	}

	@Dado("que o calendário da inscrição está em {string}")
	public void que_o_calendario_esta_em(String data) {
		hoje = LocalDate.parse(data);
	}

	@Dado("que existe o processo {string} da matéria {string} com inscrições de {string} a {string}")
	public void que_existe_o_processo(String titulo, String materia, String inicio, String fim) {
		var comeco = LocalDate.parse(inicio);
		var processo = new ProcessoSeletivo(
				Optional.of(new ProcessoSeletivoIdentificador(String.valueOf(proximoProcesso++))), titulo,
				new MateriaIdentificador(materia), Semestre.de(comeco), 2, new PeriodoInscricao(comeco, LocalDate.parse(fim)),
				List.of(new SalaIdentificador("1")), Optional.empty(), Optional.empty(),
				Formulario.vazio().salvar(PERGUNTAS), new Email("helena@ajudanois.edu"), false, false);
		guardarProcesso(processo);
	}

	@Dado("que o processo {string} exige a nota mínima {string}")
	public void que_o_processo_exige_a_nota_minima(String titulo, String nota) {
		var atual = processo(titulo);
		guardarProcesso(comFormulario(atual, atual.getFormulario(), Optional.of(new BigDecimal(nota)), false));
	}

	@Dado("que a professora salvou uma nova versão do formulário do processo {string}")
	public void que_a_professora_salvou_uma_nova_versao(String titulo) {
		var atual = processo(titulo);
		guardarProcesso(comFormulario(atual, atual.getFormulario().salvar(PERGUNTAS), atual.getNotaMinima(), false));
	}

	@Dado("que a professora finalizou as inscrições do processo {string}")
	public void que_a_professora_finalizou_as_inscricoes(String titulo) {
		guardarProcesso(processo(titulo).finalizarInscricoes(hoje));
	}

	@Dado("que o processo {string} foi cancelado pela professora")
	public void que_o_processo_foi_cancelado(String titulo) {
		var atual = processo(titulo);
		guardarProcesso(comFormulario(atual, atual.getFormulario(), atual.getNotaMinima(), true));
	}

	@Dado("que {string} tem o histórico deste semestre com a disciplina {string} e média {string}")
	public void que_tem_o_historico(String aluno, String codigo, String media) {
		var envio = new EnvioHistorico(Semestre.de(hoje), hoje.atTime(9, 0), "2024100010", "Atual",
				List.of(new DisciplinaAprovada(new MateriaCodigo(codigo), "Disciplina " + codigo, new BigDecimal(media))));
		historicos.put(aluno, new HistoricoAcademico(new Email(aluno), Optional.of(envio), Optional.empty()));
	}

	@Dado("que {string} tem também a disciplina {string} com média {string}")
	public void que_tem_tambem_a_disciplina(String aluno, String codigo, String media) {
		var envio = historicos.get(aluno).getConfirmado().orElseThrow();
		var disciplinas = new ArrayList<>(envio.getDisciplinas());
		disciplinas.add(new DisciplinaAprovada(new MateriaCodigo(codigo), "Disciplina " + codigo, new BigDecimal(media)));
		var novo = new EnvioHistorico(envio.getSemestre(), envio.getEnviadoEm(), envio.getMatricula(),
				envio.getFormato(), disciplinas);
		historicos.put(aluno, new HistoricoAcademico(new Email(aluno), Optional.of(novo), Optional.empty()));
	}

	@Dado("que o usuário logado é {string} com o papel {string}")
	public void que_o_usuario_logado_e(String email, String novoPapel) {
		usuario = email;
		papel = novoPapel;
	}

	@Dado("que {string} já se inscreveu no processo {string}")
	public void que_se_inscreveu(String aluno, String titulo) {
		var hojeDoCenario = hoje;
		hoje = processo(titulo).getInscricoes().getInicio();
		comoAluno(aluno, () -> inscrever(titulo, texto("Gosto de ensinar"), List.of()));
		hoje = hojeDoCenario;
		assertNull(excecaoCapturada, () -> "A inscrição falhou: " + excecaoCapturada.getMessage());
	}

	@Dado("que {string} foi aprovado no processo {string}")
	public void que_foi_aprovado(String aluno, String titulo) {
		que_se_inscreveu(aluno, titulo);
		guardar(inscricao(aluno, titulo).aprovar(List.of(new SalaIdentificador("1"))));
	}

	@Dado("que {string} foi reprovado no processo {string}")
	public void que_foi_reprovado(String aluno, String titulo) {
		que_se_inscreveu(aluno, titulo);
		guardar(inscricao(aluno, titulo).reprovar());
	}

	@Quando("eu me inscrevo no processo {string} respondendo {string} à primeira pergunta")
	public void eu_me_inscrevo_respondendo(String titulo, String resposta) {
		inscrever(titulo, texto(resposta), List.of());
	}

	@Quando("eu me inscrevo no processo {string} sem responder à primeira pergunta")
	public void eu_me_inscrevo_sem_responder(String titulo) {
		inscrever(titulo, List.of(new RespostaFormulario(2, List.of("Manhã"))), List.of());
	}

	@Quando("eu me inscrevo no processo {string} marcando {string} no turno")
	public void eu_me_inscrevo_marcando(String titulo, String opcoes) {
		var marcadas = Arrays.stream(opcoes.split(",")).map(String::strip).toList();
		inscrever(titulo, List.of(new RespostaFormulario(1, List.of("Gosto de ensinar")),
				new RespostaFormulario(2, marcadas)), List.of());
	}

	@Quando("eu me inscrevo no processo {string} enviando o arquivo {string} de {int} KB")
	public void eu_me_inscrevo_enviando(String titulo, String arquivo, int kilobytes) {
		executar(() -> inscrever(titulo, texto("Gosto de ensinar"),
				List.of(new ArquivoResposta(3, arquivo, conteudo(arquivo, kilobytes)))));
	}

	@Quando("eu me inscrevo no processo {string} respondendo à versão {int} do formulário")
	public void eu_me_inscrevo_respondendo_a_versao(String titulo, int versao) {
		executar(() -> servico().inscrever(identificador(titulo), versao, texto("Gosto de ensinar"), List.of()));
	}

	@Quando("eu cancelo a minha inscrição no processo {string}")
	public void eu_cancelo_a_minha_inscricao(String titulo) {
		eu_cancelo_a_inscricao_de(usuario, titulo);
	}

	@Quando("eu cancelo a inscrição de {string} no processo {string}")
	public void eu_cancelo_a_inscricao_de(String aluno, String titulo) {
		executar(() -> servico().cancelar(inscricao(aluno, titulo).getIdentificador().orElseThrow()));
	}

	@Entao("a inscrição de {string} no processo {string} está {string}")
	public void a_inscricao_esta(String aluno, String titulo, String situacao) {
		assertNull(excecaoCapturada, () -> "Erro inesperado: " + excecaoCapturada.getMessage());
		assertEquals(SituacaoInscricao.valueOf(situacao), inscricao(aluno, titulo).getSituacao());
	}

	@Entao("a inscrição de {string} no processo {string} responde a versão {int} do formulário")
	public void a_inscricao_responde_a_versao(String aluno, String titulo, int versao) {
		assertEquals(versao, inscricao(aluno, titulo).getVersaoFormulario());
	}

	@Entao("a inscrição de {string} no processo {string} tem a resposta {string} na pergunta {int}")
	public void a_inscricao_tem_a_resposta(String aluno, String titulo, String resposta, int pergunta) {
		assertTrue(inscricao(aluno, titulo).getRespostas().contains(new RespostaFormulario(pergunta, List.of(resposta))));
	}

	@Quando("a coordenação passa a dar {int} horas por monitoria")
	public void a_coordenacao_passa_a_dar_horas(int horas) {
		horasVigentes = horas;
	}

	@Entao("a inscrição de {string} no processo {string} guarda {int} horas por monitoria")
	public void a_inscricao_guarda_horas(String aluno, String titulo, int horas) {
		assertEquals(Optional.of(horas), inscricao(aluno, titulo).getHorasMonitoria());
	}

	@Entao("o processo {string} tem uma única inscrição de {string}")
	public void o_processo_tem_uma_unica_inscricao(String titulo, String aluno) {
		assertEquals(1, inscricoes.values().stream().filter(inscricao -> inscricao.getProcesso()
				.equals(identificador(titulo)) && inscricao.getAluno().equals(new Email(aluno))).count());
	}

	@Entao("o arquivo {string} fica guardado na pergunta {int} da inscrição de {string} no processo {string}")
	public void o_arquivo_fica_guardado(String nome, int pergunta, String aluno, String titulo) {
		var inscricao = inscricao(aluno, titulo);
		var guardado = servico().arquivo(inscricao.getIdentificador().orElseThrow(), pergunta);
		assertEquals(nome, guardado.getNome());
		assertArrayEquals(conteudo(nome, guardado.getTamanho() / 1024), guardado.getConteudo());
		assertTrue(inscricao.getRespostas().contains(new RespostaFormulario(pergunta, List.of(nome))));
	}

	@Entao("eu posso ver a página do processo {string}")
	public void eu_posso_ver_a_pagina(String titulo) {
		assertTrue(processoServico().criarAutorizacoes(Optional.of(identificador(titulo))).getBuscar());
	}

	@Entao("eu não posso ver a página do processo {string}")
	public void eu_nao_posso_ver_a_pagina(String titulo) {
		ProcessoSeletivoAutorizacoes autorizacoes = processoServico()
				.criarAutorizacoes(Optional.of(identificador(titulo)));
		assertFalse(autorizacoes.getBuscar());
	}

	@Entao("eu posso ver a inscrição de {string} no processo {string}")
	public void eu_posso_ver_a_inscricao(String aluno, String titulo) {
		assertNotNull(servico().buscar(inscricao(aluno, titulo).getIdentificador().orElseThrow()));
	}

	@Entao("eu não posso ver a inscrição de {string} no processo {string}")
	public void eu_nao_posso_ver_a_inscricao(String aluno, String titulo) {
		executar(() -> servico().buscar(inscricao(aluno, titulo).getIdentificador().orElseThrow()));
		assertInstanceOf(NaoAutorizadoExcecao.class, excecaoCapturada);
	}

	@Entao("a operação é recusada por falta de autorização")
	public void a_operacao_e_recusada_por_falta_de_autorizacao() {
		assertInstanceOf(NaoAutorizadoExcecao.class, excecaoCapturada);
	}

	@Entao("a operação é recusada com a mensagem {string}")
	public void a_operacao_e_recusada_com_a_mensagem(String mensagem) {
		assertNotNull(excecaoCapturada, "A operação deveria ter sido recusada");
		assertEquals(mensagem, excecaoCapturada.getMessage());
	}
}
