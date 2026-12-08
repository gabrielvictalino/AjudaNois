package br.com.ajudanois.ajudanois.dominio.selecao.processoseletivo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Arrays;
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
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.CodigoConvite;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.Sala;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.SalaIdentificador;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.SalaServico;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.spi.ISalaRepositorio;
import br.com.ajudanois.ajudanois.dominio.evento.IEventoDominio;
import br.com.ajudanois.ajudanois.dominio.evento.IPublicadorEventos;
import br.com.ajudanois.ajudanois.dominio.selecao.historico.Semestre;
import br.com.ajudanois.ajudanois.dominio.selecao.inscricao.Inscricao;
import br.com.ajudanois.ajudanois.dominio.selecao.inscricao.InscricaoIdentificador;
import br.com.ajudanois.ajudanois.dominio.selecao.inscricao.RespostaFormulario;
import br.com.ajudanois.ajudanois.dominio.selecao.inscricao.SituacaoInscricao;
import br.com.ajudanois.ajudanois.dominio.selecao.inscricao.spi.IInscricaoRepositorio;
import br.com.ajudanois.ajudanois.dominio.selecao.processoseletivo.spi.IProcessoSeletivoRepositorio;
import dev.sauloaraujo.d5.framework.dominio.AgregadoInexistenteExcecao;
import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;
import dev.sauloaraujo.d5.framework.dominio.spi.NaoAutorizadoExcecao;
import io.cucumber.datatable.DataTable;
import io.cucumber.java.pt.Dado;
import io.cucumber.java.pt.Entao;
import io.cucumber.java.pt.Quando;

public final class ProcessoSeletivoStepDefinitions {
	/** Matérias guardadas pelo código; o identificador é o próprio código. */
	private final Map<String, Materia> materias = new HashMap<>();
	private final Map<String, Sala> salas = new LinkedHashMap<>();
	private final Map<String, ProcessoSeletivo> processos = new LinkedHashMap<>();
	private final Map<String, Inscricao> inscricoes = new LinkedHashMap<>();
	private final List<IEventoDominio> eventos = new ArrayList<>();

	private final ISegurancaServico segurancaServico = mock(ISegurancaServico.class);
	private final IProcessoSeletivoRepositorio repositorio = mock(IProcessoSeletivoRepositorio.class);
	private final IInscricaoRepositorio inscricaoRepositorio = mock(IInscricaoRepositorio.class);
	private final IMateriaRepositorio materiaRepositorio = mock(IMateriaRepositorio.class);
	private final ISalaRepositorio salaRepositorio = mock(ISalaRepositorio.class);
	private final IPublicadorEventos publicador = mock(IPublicadorEventos.class);
	private final SalaServico salaServico = new SalaServico(segurancaServico, salaRepositorio, materiaRepositorio,
			evento -> {
			});

	private int proximaSala = 1;
	private int proximoProcesso = 1;
	private int proximaInscricao = 1;
	private LocalDate hoje = LocalDate.now();
	private String usuario = "";
	private String papel = "";
	private RuntimeException excecaoCapturada;

	public ProcessoSeletivoStepDefinitions() {
		when(segurancaServico.getUsuario()).thenAnswer(chamada -> usuario);
		when(segurancaServico.possuiAutorizacao(anyString()))
				.thenAnswer(chamada -> papel.equals(chamada.getArgument(0)));

		when(materiaRepositorio.existePorIdentificador(any()))
				.thenAnswer(chamada -> materias.containsKey(chamada.getArgument(0).toString()));
		when(materiaRepositorio.buscarPorIdentificador(any()))
				.thenAnswer(chamada -> buscar(materias, chamada.getArgument(0).toString()));

		when(salaRepositorio.existePorIdentificador(any()))
				.thenAnswer(chamada -> salas.containsKey(chamada.getArgument(0).toString()));
		when(salaRepositorio.buscarPorIdentificador(any()))
				.thenAnswer(chamada -> buscar(salas, chamada.getArgument(0).toString()));
		doAnswer(chamada -> {
			Sala sala = chamada.getArgument(0);
			salas.put(sala.getIdentificador().orElseThrow().toString(), sala);
			return null;
		}).when(salaRepositorio).alterar(any());

		when(repositorio.existePorIdentificador(any()))
				.thenAnswer(chamada -> processos.containsKey(chamada.getArgument(0).toString()));
		when(repositorio.buscarPorIdentificador(any()))
				.thenAnswer(chamada -> buscar(processos, chamada.getArgument(0).toString()));
		when(repositorio.incluir(any())).thenAnswer(chamada -> {
			ProcessoSeletivo processo = chamada.getArgument(0);
			var salvo = comIdentificador(processo, String.valueOf(proximoProcesso++));
			guardar(salvo);
			return salvo;
		});
		doAnswer(chamada -> {
			guardar(chamada.getArgument(0));
			return null;
		}).when(repositorio).alterar(any());
		doAnswer(chamada -> {
			processos.remove(chamada.getArgument(0).toString());
			return null;
		}).when(repositorio).excluir(any());

		when(inscricaoRepositorio.existePorIdentificador(any()))
				.thenAnswer(chamada -> inscricoes.containsKey(chamada.getArgument(0).toString()));
		when(inscricaoRepositorio.buscarPorIdentificador(any()))
				.thenAnswer(chamada -> buscar(inscricoes, chamada.getArgument(0).toString()));
		doAnswer(chamada -> {
			Inscricao inscricao = chamada.getArgument(0);
			inscricoes.put(inscricao.getIdentificador().orElseThrow().toString(), inscricao);
			return null;
		}).when(inscricaoRepositorio).alterar(any());
		when(inscricaoRepositorio.existeDoProcesso(any())).thenAnswer(chamada -> inscricoes.values().stream()
				.anyMatch(inscricao -> inscricao.getProcesso().equals(chamada.getArgument(0))));
		when(inscricaoRepositorio.existeCandidatoDoProcesso(any()))
				.thenAnswer(chamada -> !candidatos(chamada.getArgument(0)).isEmpty());
		when(inscricaoRepositorio.candidatosDoProcesso(any())).thenAnswer(chamada -> candidatos(chamada.getArgument(0)));

		doAnswer(chamada -> eventos.add(chamada.getArgument(0))).when(publicador).publicar(any());
	}

	private static <T> T buscar(Map<String, T> mapa, String chave) {
		var valor = mapa.get(chave);
		if (valor == null) {
			throw new AgregadoInexistenteExcecao("inexistente");
		}
		return valor;
	}

	private List<Inscricao> candidatos(ProcessoSeletivoIdentificador processo) {
		return inscricoes.values().stream()
				.filter(inscricao -> inscricao.getProcesso().equals(processo) && inscricao.isCandidato()).toList();
	}

	/** O serviço com o relógio parado no dia de hoje do cenário. */
	private ProcessoSeletivoServico servico() {
		var relogio = Clock.fixed(hoje.atStartOfDay().toInstant(ZoneOffset.UTC), ZoneOffset.UTC);
		return new ProcessoSeletivoServico(segurancaServico, repositorio, inscricaoRepositorio, materiaRepositorio,
				salaRepositorio, salaServico, publicador, relogio);
	}

	private void guardar(ProcessoSeletivo processo) {
		processos.put(processo.getIdentificador().orElseThrow().toString(), processo);
	}

	private static ProcessoSeletivo comIdentificador(ProcessoSeletivo processo, String identificador) {
		return new ProcessoSeletivo(Optional.of(new ProcessoSeletivoIdentificador(identificador)), processo.getTitulo(),
				processo.getMateria(), processo.getSemestre(), processo.getVagas(), processo.getInscricoes(),
				processo.getSalas(), processo.getNotaMinima(), processo.getDescricao(), processo.getFormulario(),
				processo.getResponsavel(), processo.isCancelado(), processo.isFinalizado());
	}

	private static List<String> lista(String texto) {
		return Arrays.stream(texto.split(",")).map(String::strip).filter(parte -> !parte.isEmpty()).toList();
	}

	private SalaIdentificador sala(String nome) {
		return salas.values().stream().filter(sala -> sala.getNome().equals(nome)).findFirst().orElseThrow()
				.getIdentificador().orElseThrow();
	}

	private List<SalaIdentificador> salasPorNome(String nomes) {
		return lista(nomes).stream().map(this::sala).toList();
	}

	private ProcessoSeletivo processo(String titulo) {
		return processos.values().stream().filter(processo -> processo.getTitulo().equals(titulo)).findFirst()
				.orElseThrow();
	}

	private ProcessoSeletivoIdentificador identificador(String titulo) {
		return processo(titulo).getIdentificador().orElseThrow();
	}

	private Inscricao inscricao(String aluno, String titulo) {
		var processo = identificador(titulo);
		return inscricoes.values().stream().filter(
				inscricao -> inscricao.getProcesso().equals(processo) && inscricao.getAluno().equals(new Email(aluno)))
				.reduce((primeira, ultima) -> ultima).orElseThrow();
	}

	private void executar(Runnable acao) {
		excecaoCapturada = null;
		try {
			acao.run();
		} catch (RuntimeException excecao) {
			excecaoCapturada = excecao;
		}
	}

	private void semErro() {
		if (excecaoCapturada != null) {
			throw excecaoCapturada;
		}
	}

	private void criar(String titulo, String materia, int vagas, String inicio, String fim, String nomesSalas) {
		executar(() -> {
			var periodo = new PeriodoInscricao(LocalDate.parse(inicio), LocalDate.parse(fim));
			servico().criar(titulo, new MateriaIdentificador(materia), Semestre.de(periodo.getInicio()), vagas, periodo,
					salasPorNome(nomesSalas), Optional.of(new BigDecimal("7.0")), Optional.empty());
		});
	}

	private Materia materia(String codigo, String professores) {
		return new Materia(Optional.of(new MateriaIdentificador(codigo)), new MateriaCodigo(codigo), "Matéria " + codigo,
				Optional.empty(), Set.copyOf(lista(professores).stream().map(Email::new).toList()), Optional.of(false));
	}

	@Dado("que a matéria {string} é lecionada por {string}")
	public void que_a_materia_e_lecionada_por(String codigo, String professores) {
		materias.put(codigo, materia(codigo, professores));
	}

	@Dado("que a matéria {string} passou a ser lecionada só por {string}")
	public void que_a_materia_passou_a_ser_lecionada_so_por(String codigo, String professores) {
		materias.put(codigo, materia(codigo, professores));
	}

	@Dado("que a matéria {string} foi arquivada")
	public void que_a_materia_foi_arquivada(String codigo) {
		materias.put(codigo, materias.get(codigo).arquivar());
	}

	@Dado("que a sala {string} da matéria {string} tem o professor {string} e no máximo {int} monitores")
	public void que_a_sala_tem_o_professor(String nome, String materia, String professor, int maximo) {
		var nova = Sala.nova(nome, new MateriaIdentificador(materia), Optional.empty(), Set.of(), maximo,
				CodigoConvite.gerar(), new Email(professor));
		var identificador = new SalaIdentificador(String.valueOf(proximaSala++));
		salas.put(identificador.toString(),
				new Sala(Optional.of(identificador), nova.getNome(), nova.getMateria(), nova.getDescricao(),
						nova.getProfessores(), nova.getMonitores(), nova.getAlunos(), nova.getMaximoMonitores(),
						nova.getCodigoConvite(), nova.getCodigosAnteriores(), nova.getCriadaPor(), nova.isArquivada(),
						nova.getExcluidaEm(), nova.getConvites()));
	}

	@Dado("que a data de hoje é {string}")
	@Quando("a data de hoje passa a ser {string}")
	public void que_a_data_de_hoje_e(String data) {
		hoje = LocalDate.parse(data);
	}

	@Dado("que entrei como {string} com o papel {string}")
	public void que_entrei_como(String email, String novoPapel) {
		usuario = email;
		papel = novoPapel;
	}

	@Quando("eu crio o processo {string} da matéria {string} com {int} vagas, inscrições de {string} a {string} e as salas {string}")
	public void eu_crio_o_processo(String titulo, String materia, int vagas, String inicio, String fim, String nomesSalas) {
		criar(titulo, materia, vagas, inicio, fim, nomesSalas);
	}

	@Dado("que eu criei o processo {string} com inscrições de {string} a {string} e as salas {string}")
	public void que_eu_criei_o_processo(String titulo, String inicio, String fim, String nomesSalas) {
		criar(titulo, "00008", 2, inicio, fim, nomesSalas);
		semErro();
	}

	/** Processo da matéria 00008 já com o formulário montado, para receber inscrições. */
	@Dado("que o processo {string} com {int} vagas tem inscrições de {string} a {string} e as salas {string}")
	public void que_o_processo_com_vagas_tem_inscricoes(String titulo, int vagas, String inicio, String fim,
			String nomesSalas) {
		var periodo = new PeriodoInscricao(LocalDate.parse(inicio), LocalDate.parse(fim));
		var formulario = Formulario.vazio()
				.salvar(List.of(new Pergunta("Por que quer ser monitor?", TipoPergunta.TEXTO_LONGO, true, List.of())));
		var processo = new ProcessoSeletivo(Optional.empty(), titulo, new MateriaIdentificador("00008"),
				Semestre.de(periodo.getInicio()), vagas, periodo, salasPorNome(nomesSalas), Optional.empty(),
				Optional.empty(), formulario, new Email(usuario), false, false);
		guardar(comIdentificador(processo, String.valueOf(proximoProcesso++)));
	}

	@Dado("que o processo {string} tem inscrições de {string} a {string} e as salas {string}")
	public void que_o_processo_tem_inscricoes(String titulo, String inicio, String fim, String nomesSalas) {
		que_o_processo_com_vagas_tem_inscricoes(titulo, 2, inicio, fim, nomesSalas);
	}

	@Dado("que {string} se inscreveu no processo {string}")
	public void que_se_inscreveu_no_processo(String aluno, String titulo) {
		var processo = processo(titulo);
		var identificador = new InscricaoIdentificador(String.valueOf(proximaInscricao++));
		inscricoes.put(identificador.toString(),
				new Inscricao(Optional.of(identificador), processo.getIdentificador().orElseThrow(), new Email(aluno),
						processo.getFormulario().getVersao(), List.of(new RespostaFormulario(1, List.of("Gosto de ensinar"))),
						LocalDateTime.of(processo.getInscricoes().getInicio(), java.time.LocalTime.NOON),
						SituacaoInscricao.INSCRITA, List.of(), Optional.of(10)));
	}

	@Dado("que {string} cancelou a inscrição no processo {string}")
	public void que_cancelou_a_inscricao(String aluno, String titulo) {
		var atual = inscricao(aluno, titulo);
		inscricoes.put(atual.getIdentificador().orElseThrow().toString(),
				new Inscricao(atual.getIdentificador(), atual.getProcesso(), atual.getAluno(), atual.getVersaoFormulario(),
						atual.getRespostas(), atual.getInscritaEm(), SituacaoInscricao.CANCELADA, List.of(),
						atual.getHorasMonitoria()));
	}

	@Quando("eu aprovo {string} no processo {string} para as salas {string}")
	public void eu_aprovo(String aluno, String titulo, String nomesSalas) {
		executar(() -> servico().aprovar(identificador(titulo), inscricao(aluno, titulo).getIdentificador().orElseThrow(),
				nomesSalas.isBlank() ? List.of()
						: lista(nomesSalas).stream().map(nome -> salas.values().stream()
								.filter(sala -> sala.getNome().equals(nome)).findFirst().orElseThrow()
								.getIdentificador().orElseThrow()).toList()));
	}

	@Dado("que eu aprovei {string} no processo {string} para as salas {string}")
	public void que_eu_aprovei(String aluno, String titulo, String nomesSalas) {
		var hojeDoCenario = hoje;
		// A avaliação acontece depois do fim das inscrições.
		hoje = processo(titulo).getInscricoes().getFim().plusDays(1);
		eu_aprovo(aluno, titulo, nomesSalas);
		hoje = hojeDoCenario;
		semErro();
	}

	@Quando("eu reprovo {string} no processo {string}")
	public void eu_reprovo(String aluno, String titulo) {
		executar(() -> servico().reprovar(identificador(titulo), inscricao(aluno, titulo).getIdentificador().orElseThrow()));
	}

	@Dado("que eu reprovei {string} no processo {string}")
	public void que_eu_reprovei(String aluno, String titulo) {
		eu_reprovo(aluno, titulo);
		semErro();
	}

	@Quando("eu finalizo o processo {string}")
	public void eu_finalizo(String titulo) {
		executar(() -> servico().finalizar(identificador(titulo)));
	}

	@Dado("que eu finalizei o processo {string}")
	public void que_eu_finalizei(String titulo) {
		eu_finalizo(titulo);
		semErro();
	}

	@Quando("eu finalizo as inscrições do processo {string}")
	public void eu_finalizo_as_inscricoes(String titulo) {
		executar(() -> servico().finalizarInscricoes(identificador(titulo)));
	}

	@Dado("que eu finalizei as inscrições do processo {string}")
	public void que_eu_finalizei_as_inscricoes(String titulo) {
		eu_finalizo_as_inscricoes(titulo);
		semErro();
	}

	@Quando("eu cancelo o processo {string}")
	public void eu_cancelo(String titulo) {
		executar(() -> servico().cancelar(identificador(titulo)));
	}

	@Quando("eu excluo o processo {string}")
	public void eu_excluo(String titulo) {
		executar(() -> servico().excluir(identificador(titulo)));
	}

	@Quando("eu salvo o formulário do processo {string} com as perguntas:")
	public void eu_salvo_o_formulario(String titulo, DataTable tabela) {
		executar(() -> {
			var perguntas = tabela.asMaps().stream()
					.map(linha -> new Pergunta(linha.get("enunciado"), TipoPergunta.valueOf(linha.get("tipo")),
							"sim".equals(linha.get("obrigatoria")),
							linha.get("opcoes") == null ? List.of() : lista(linha.get("opcoes"))))
					.toList();
			servico().salvarFormulario(identificador(titulo), perguntas);
		});
	}

	@Quando("eu troco a matéria do processo {string} para {string} com as salas {string}")
	public void eu_troco_a_materia(String titulo, String materia, String nomesSalas) {
		var atual = processo(titulo);
		executar(() -> servico().editar(identificador(titulo), atual.getTitulo(), new MateriaIdentificador(materia),
				atual.getSemestre(), atual.getVagas(), atual.getInscricoes(), salasPorNome(nomesSalas),
				atual.getNotaMinima(), atual.getDescricao()));
	}

	@Quando("eu mudo as vagas do processo {string} para {int}")
	public void eu_mudo_as_vagas(String titulo, int vagas) {
		var atual = processo(titulo);
		executar(() -> servico().editar(identificador(titulo), atual.getTitulo(), atual.getMateria(),
				atual.getSemestre(), vagas, atual.getInscricoes(), atual.getSalas(), atual.getNotaMinima(),
				atual.getDescricao()));
	}

	@Quando("eu mudo as inscrições do processo {string} para {string} a {string}")
	public void eu_mudo_as_inscricoes(String titulo, String inicio, String fim) {
		var atual = processo(titulo);
		executar(() -> servico().editar(identificador(titulo), atual.getTitulo(), atual.getMateria(),
				atual.getSemestre(), atual.getVagas(), new PeriodoInscricao(LocalDate.parse(inicio), LocalDate.parse(fim)),
				atual.getSalas(), atual.getNotaMinima(), atual.getDescricao()));
	}

	@Entao("o processo {string} fica na situação {string}")
	public void o_processo_fica_na_situacao(String titulo, String situacao) {
		semErro();
		assertEquals(SituacaoProcesso.valueOf(situacao), processo(titulo).situacao(hoje));
	}

	@Entao("o processo {string} tem o responsável {string} e o formulário ainda não montado")
	public void o_processo_tem_o_responsavel(String titulo, String responsavel) {
		var processo = processo(titulo);
		assertEquals(new Email(responsavel), processo.getResponsavel());
		assertFalse(processo.getFormulario().isMontado());
		assertEquals(0, processo.getFormulario().getQuantidade());
	}

	@Entao("o processo {string} é da matéria {string}")
	public void o_processo_e_da_materia(String titulo, String materia) {
		semErro();
		assertEquals(new MateriaIdentificador(materia), processo(titulo).getMateria());
	}

	@Entao("o processo {string} não existe mais")
	public void o_processo_nao_existe_mais(String titulo) {
		semErro();
		assertTrue(processos.values().stream().noneMatch(processo -> processo.getTitulo().equals(titulo)));
	}

	@Entao("o formulário do processo {string} está na versão {int} com as perguntas {string}")
	public void o_formulario_esta_na_versao(String titulo, int versao, String enunciados) {
		semErro();
		var formulario = processo(titulo).getFormulario();
		assertEquals(versao, formulario.getVersao());
		var lidos = new ArrayList<String>();
		formulario.forEach(pergunta -> lidos.add(pergunta.getEnunciado()));
		assertEquals(lista(enunciados), lidos);
	}

	@Entao("percorrer o formulário do processo {string} dá {string}")
	public void percorrer_o_formulario_da(String titulo, String esperado) {
		semErro();
		var lidos = new ArrayList<String>();
		for (var iterador = processo(titulo).getFormulario().iterator(); iterador.hasNext();) {
			var pergunta = iterador.next();
			lidos.add(iterador.getNumero() + ". " + pergunta.getEnunciado());
		}
		assertEquals(esperado, String.join(", ", lidos));
	}

	@Entao("as perguntas obrigatórias do processo {string} são as de número {string}")
	public void as_perguntas_obrigatorias_sao(String titulo, String numeros) {
		assertEquals(lista(numeros).stream().map(Integer::valueOf).toList(),
				processo(titulo).getFormulario().numerosObrigatorios());
	}

	@Entao("a inscrição de {string} no processo {string} fica {string}")
	public void a_inscricao_fica(String aluno, String titulo, String situacao) {
		assertEquals(SituacaoInscricao.valueOf(situacao), inscricao(aluno, titulo).getSituacao());
	}

	@Entao("{string} é monitor das salas {string}")
	public void e_monitor_das_salas(String aluno, String nomesSalas) {
		semErro();
		for (var nome : lista(nomesSalas)) {
			assertTrue(salas.get(sala(nome).toString()).getMonitores().contains(new Email(aluno)), nome);
		}
		assertEquals(salasPorNome(nomesSalas), inscricoes.values().stream()
				.filter(inscricao -> inscricao.getAluno().equals(new Email(aluno))).findFirst().orElseThrow()
				.getSalasAlocadas());
	}

	@Entao("{string} passa a ser monitor da matéria {string} no semestre {string}")
	public void passa_a_ser_monitor_da_materia(String aluno, String materia, String semestre) {
		var aprovado = eventos.stream().filter(MonitorAprovado.class::isInstance).map(MonitorAprovado.class::cast)
				.findFirst().orElseThrow();
		assertEquals(new Email(aluno), aprovado.aluno());
		assertEquals(new MateriaIdentificador(materia), aprovado.materia());
		assertEquals(Semestre.ler(semestre), aprovado.semestre());
	}

	@Entao("é enviado o aviso {string} para {string}")
	public void e_enviado_o_aviso(String assunto, String destinatarios) {
		semErro();
		var aviso = eventos.stream().filter(ProcessoSeletivoCancelado.class::isInstance)
				.map(ProcessoSeletivoCancelado.class::cast).findFirst().orElseThrow();
		assertEquals(assunto, aviso.getAssunto());
		assertEquals(lista(destinatarios).stream().map(Email::new).toList(), aviso.getDestinatarios());
	}

	@Entao("é enviado o aviso {string} de aprovação para {string}")
	public void e_enviado_o_aviso_de_aprovacao(String assunto, String destinatarios) {
		conferirResultado(assunto, true, destinatarios);
	}

	@Entao("é enviado o aviso {string} de lista de espera para {string}")
	public void e_enviado_o_aviso_de_lista_de_espera(String assunto, String destinatarios) {
		conferirResultado(assunto, false, destinatarios);
	}

	private void conferirResultado(String assunto, boolean aprovados, String destinatarios) {
		semErro();
		var aviso = eventos.stream().filter(ResultadoProcessoSeletivo.class::isInstance)
				.map(ResultadoProcessoSeletivo.class::cast).filter(evento -> evento.aprovados() == aprovados)
				.findFirst().orElseThrow();
		assertEquals(assunto, aviso.getAssunto());
		assertEquals(lista(destinatarios).stream().map(Email::new).toList(), aviso.getDestinatarios());
		assertNotNull(aviso.getTexto());
	}

	@Entao("o pedido é recusado por falta de autorização")
	public void o_pedido_e_recusado_por_falta_de_autorizacao() {
		assertInstanceOf(NaoAutorizadoExcecao.class, excecaoCapturada);
	}

	@Entao("o pedido é recusado com a mensagem {string}")
	public void o_pedido_e_recusado_com_a_mensagem(String mensagem) {
		assertNotNull(excecaoCapturada, "O pedido deveria ter sido recusado");
		assertEquals(mensagem, excecaoCapturada.getMessage());
		excecaoCapturada = null;
	}
}
