package br.com.ajudanois.ajudanois.dominio.administrativo.sala;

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
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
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
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.spi.ISalaRepositorio;
import br.com.ajudanois.ajudanois.dominio.evento.IEventoDominio;
import dev.sauloaraujo.d5.framework.dominio.AgregadoInexistenteExcecao;
import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;
import dev.sauloaraujo.d5.framework.dominio.spi.NaoAutorizadoExcecao;
import io.cucumber.java.pt.Dado;
import io.cucumber.java.pt.Entao;
import io.cucumber.java.pt.Quando;

public final class SalaStepDefinitions {
	/** Matérias guardadas pelo código; o identificador é o próprio código. */
	private final Map<String, Materia> materias = new HashMap<>();
	/** Salas guardadas pelo identificador artificial, na ordem de criação. */
	private final Map<String, Sala> salas = new LinkedHashMap<>();
	private final Set<String> alunosAtivos = new HashSet<>();
	private final Set<String> emProcessoSeletivo = new HashSet<>();
	private final ISegurancaServico segurancaServico = mock(ISegurancaServico.class);
	private final ISalaRepositorio repositorio = mock(ISalaRepositorio.class);
	private final IMateriaRepositorio materiaRepositorio = mock(IMateriaRepositorio.class);
	private final List<IEventoDominio> eventos = new ArrayList<>();
	private final SalaServico servico = new SalaServico(segurancaServico, repositorio, materiaRepositorio,
			eventos::add);
	private int proximoIdentificador = 1;
	private String usuario = "";
	private String papel = "";
	private CodigoConvite codigoGuardado;
	private ResultadoConvite resultadoConvite;
	private RuntimeException excecaoCapturada;

	public SalaStepDefinitions() {
		when(segurancaServico.getUsuario()).thenAnswer(chamada -> usuario);
		when(segurancaServico.possuiAutorizacao(anyString()))
				.thenAnswer(chamada -> papel.equals(chamada.getArgument(0)));

		when(materiaRepositorio.existePorIdentificador(any()))
				.thenAnswer(chamada -> materias.containsKey(chamada.getArgument(0).toString()));
		when(materiaRepositorio.buscarPorIdentificador(any())).thenAnswer(chamada -> {
			var materia = materias.get(chamada.getArgument(0).toString());
			if (materia == null) {
				throw new AgregadoInexistenteExcecao("inexistente");
			}
			return materia;
		});

		when(repositorio.existePorIdentificador(any()))
				.thenAnswer(chamada -> salas.containsKey(chamada.getArgument(0).toString()));
		when(repositorio.buscarPorIdentificador(any())).thenAnswer(chamada -> {
			var sala = salas.get(chamada.getArgument(0).toString());
			if (sala == null) {
				throw new AgregadoInexistenteExcecao("inexistente");
			}
			return sala;
		});
		when(repositorio.incluir(any())).thenAnswer(chamada -> {
			Sala sala = chamada.getArgument(0);
			var salva = comIdentificador(sala, String.valueOf(proximoIdentificador++));
			salas.put(salva.getIdentificador().orElseThrow().toString(), salva);
			return salva;
		});
		doAnswer(chamada -> {
			Sala sala = chamada.getArgument(0);
			salas.put(sala.getIdentificador().orElseThrow().toString(), sala);
			return null;
		}).when(repositorio).alterar(any());
		doAnswer(chamada -> {
			salas.remove(chamada.getArgument(0).toString());
			return null;
		}).when(repositorio).excluir(any());
		when(repositorio.existeCodigo(any())).thenAnswer(chamada -> {
			CodigoConvite codigo = chamada.getArgument(0);
			return salas.values().stream().anyMatch(
					sala -> sala.getCodigoConvite().equals(codigo) || sala.getCodigosAnteriores().contains(codigo));
		});
		when(repositorio.buscarPorCodigo(any())).thenAnswer(chamada -> salas.values().stream()
				.filter(sala -> sala.getCodigoConvite().equals(chamada.getArgument(0))).findFirst());
		when(repositorio.existeCodigoAnterior(any())).thenAnswer(chamada -> salas.values().stream()
				.anyMatch(sala -> sala.getCodigosAnteriores().contains(chamada.getArgument(0))));
		when(repositorio.existeAlunoAtivo(any()))
				.thenAnswer(chamada -> alunosAtivos.contains(chamada.getArgument(0).toString()));
		when(repositorio.vinculadaAProcessoSeletivo(any()))
				.thenAnswer(chamada -> emProcessoSeletivo.contains(chamada.getArgument(0).toString()));
		when(repositorio.vinculadaAProcessoSeletivoEmAndamento(any()))
				.thenAnswer(chamada -> emProcessoSeletivo.contains(chamada.getArgument(0).toString()));
		when(repositorio.excluidasAntesDe(any())).thenAnswer(chamada -> {
			LocalDate data = chamada.getArgument(0);
			return salas.values().stream()
					.filter(sala -> sala.getExcluidaEm().filter(excluida -> excluida.isBefore(data)).isPresent())
					.map(sala -> sala.getIdentificador().orElseThrow()).toList();
		});
	}

	private static Sala comIdentificador(Sala sala, String identificador) {
		return new Sala(Optional.of(new SalaIdentificador(identificador)), sala.getNome(), sala.getMateria(),
				sala.getDescricao(), sala.getProfessores(), sala.getMonitores(), sala.getAlunos(),
				sala.getMaximoMonitores(), sala.getCodigoConvite(), sala.getCodigosAnteriores(), sala.getCriadaPor(),
				sala.isArquivada(), sala.getExcluidaEm(), sala.getConvites());
	}

	private static Set<Email> emails(String lista) {
		var conjunto = new HashSet<Email>();
		for (var texto : lista.split(",")) {
			if (!texto.isBlank()) {
				conjunto.add(new Email(texto));
			}
		}
		return conjunto;
	}

	private Sala porNome(String nome) {
		return salas.values().stream().filter(sala -> sala.getNome().equals(nome)).findFirst().orElseThrow();
	}

	private SalaIdentificador identificadorDe(String nome) {
		return porNome(nome).getIdentificador().orElseThrow();
	}

	private void guardar(Sala sala) {
		salas.put(sala.getIdentificador().orElseThrow().toString(), sala);
	}

	private void executar(Runnable acao) {
		excecaoCapturada = null;
		try {
			acao.run();
		} catch (RuntimeException excecao) {
			excecaoCapturada = excecao;
		}
	}

	private void editar(String nome, String novoNome, String materia, Set<Email> professores, int maximo) {
		var atual = porNome(nome);
		executar(() -> servico.editar(atual.getIdentificador().orElseThrow(), novoNome,
				new MateriaIdentificador(materia), atual.getDescricao(), professores, maximo));
	}

	private void criar(String nome, String materia, String professores, int maximo) {
		executar(() -> servico.criar(nome, new MateriaIdentificador(materia), Optional.empty(), emails(professores),
				maximo));
	}

	@Dado("que a matéria ativa {string} é lecionada por {string}")
	public void que_a_materia_e_lecionada_por(String codigo, String professores) {
		materias.put(codigo, new Materia(Optional.of(new MateriaIdentificador(codigo)), new MateriaCodigo(codigo),
				"Matéria " + codigo, Optional.empty(), emails(professores), Optional.of(false)));
	}

	@Dado("que a matéria {string} está arquivada")
	public void que_a_materia_esta_arquivada(String codigo) {
		materias.put(codigo, materias.get(codigo).arquivar());
	}

	@Dado("que os alunos cadastrados são {string}")
	public void que_os_alunos_cadastrados_sao(String alunos) {
		emails(alunos).forEach(email -> alunosAtivos.add(email.toString()));
	}

	@Dado("que estou logado como {string} com o papel {string}")
	public void que_estou_logado_como(String email, String novoPapel) {
		usuario = email;
		papel = novoPapel;
	}

	@Dado("que existe a sala {string} da matéria {string} com o professor {string}")
	public void que_existe_a_sala(String nome, String materia, String professor) {
		var sala = Sala.nova(nome, new MateriaIdentificador(materia), Optional.empty(), Set.of(), 2,
				CodigoConvite.gerar(), new Email(professor));
		guardar(comIdentificador(sala, String.valueOf(proximoIdentificador++)));
	}

	@Dado("que {string} é aluno da sala {string}")
	public void que_e_aluno_da_sala(String aluno, String nome) {
		var sala = porNome(nome);
		var alunos = new HashSet<>(sala.getAlunos());
		alunos.add(new Email(aluno));
		guardar(new Sala(sala.getIdentificador(), sala.getNome(), sala.getMateria(), sala.getDescricao(),
				sala.getProfessores(), sala.getMonitores(), alunos, sala.getMaximoMonitores(), sala.getCodigoConvite(),
				sala.getCodigosAnteriores(), sala.getCriadaPor(), sala.isArquivada(), sala.getExcluidaEm(),
				sala.getConvites()));
	}

	@Dado("que {string} é monitor da sala {string}")
	public void que_e_monitor_da_sala(String monitor, String nome) {
		guardar(porNome(nome).alocarMonitor(new Email(monitor)));
	}

	@Dado("que a sala {string} está arquivada")
	public void que_a_sala_esta_arquivada(String nome) {
		guardar(porNome(nome).arquivar());
	}

	@Dado("que a sala {string} foi excluída há {int} dias")
	public void que_a_sala_foi_excluida_ha(String nome, int dias) {
		guardar(porNome(nome).excluir(LocalDate.now().minusDays(dias)));
	}

	@Dado("que {string} foi convidado para a sala {string} há {int} dias")
	public void que_foi_convidado_ha(String aluno, String nome, int dias) {
		guardar(porNome(nome).convidar(new Email(aluno), LocalDate.now().minusDays(dias)));
	}

	@Dado("que a sala {string} está num processo seletivo em andamento")
	public void que_a_sala_esta_em_processo_seletivo(String nome) {
		emProcessoSeletivo.add(identificadorDe(nome).toString());
	}

	@Dado("que guardei o código da sala {string}")
	public void que_guardei_o_codigo(String nome) {
		codigoGuardado = porNome(nome).getCodigoConvite();
	}

	@Quando("eu crio a sala {string} da matéria {string} com no máximo {int} monitores")
	public void eu_crio_a_sala(String nome, String materia, int maximo) {
		criar(nome, materia, "", maximo);
	}

	@Quando("eu crio a sala {string} da matéria {string} com o professor {string}")
	public void eu_crio_a_sala_com_o_professor(String nome, String materia, String professor) {
		criar(nome, materia, professor, 2);
	}

	@Quando("eu deixo a sala {string} sem professores")
	public void eu_deixo_a_sala_sem_professores(String nome) {
		var atual = porNome(nome);
		editar(nome, nome, atual.getMateria().toString(), Set.of(), atual.getMaximoMonitores());
	}

	@Quando("eu mudo o nome da sala {string} para {string}")
	public void eu_mudo_o_nome(String nome, String novoNome) {
		var atual = porNome(nome);
		editar(nome, novoNome, atual.getMateria().toString(), atual.getProfessores(), atual.getMaximoMonitores());
	}

	@Quando("eu mudo a matéria da sala {string} para {string}")
	public void eu_mudo_a_materia(String nome, String materia) {
		var atual = porNome(nome);
		editar(nome, nome, materia, atual.getProfessores(), atual.getMaximoMonitores());
	}

	@Quando("eu mudo o máximo de monitores da sala {string} para {int}")
	public void eu_mudo_o_maximo(String nome, int maximo) {
		var atual = porNome(nome);
		editar(nome, nome, atual.getMateria().toString(), atual.getProfessores(), maximo);
	}

	@Quando("o processo seletivo aloca {string} como monitor da sala {string}")
	public void o_processo_seletivo_aloca(String monitor, String nome) {
		executar(() -> servico.alocarMonitor(identificadorDe(nome), new Email(monitor)));
	}

	@Quando("eu entro com o código da sala {string}")
	public void eu_entro_com_o_codigo_da_sala(String nome) {
		var codigo = porNome(nome).getCodigoConvite().toString();
		executar(() -> servico.entrar(codigo));
	}

	@Quando("eu entro com o código guardado")
	public void eu_entro_com_o_codigo_guardado() {
		executar(() -> servico.entrar(codigoGuardado.toString()));
	}

	@Quando("eu entro com o código {string}")
	public void eu_entro_com_o_codigo(String codigo) {
		executar(() -> servico.entrar(codigo));
	}

	@Quando("eu gero um código novo para a sala {string}")
	public void eu_gero_um_codigo_novo(String nome) {
		executar(() -> servico.gerarCodigo(identificadorDe(nome)));
		assertNull(excecaoCapturada);
	}

	@Quando("eu convido {string} para a sala {string}")
	public void eu_convido(String emails, String nome) {
		executar(() -> resultadoConvite = servico.convidar(identificadorDe(nome), emails));
	}

	@Quando("eu recuso o convite da sala {string}")
	public void eu_recuso_o_convite(String nome) {
		executar(() -> servico.recusarConvite(identificadorDe(nome)));
	}

	@Quando("eu saio da sala {string}")
	public void eu_saio_da_sala(String nome) {
		executar(() -> servico.sair(identificadorDe(nome)));
	}

	@Quando("eu removo {string} da sala {string}")
	public void eu_removo_da_sala(String aluno, String nome) {
		executar(() -> servico.removerAluno(identificadorDe(nome), new Email(aluno)));
	}

	@Quando("eu arquivo a sala {string}")
	public void eu_arquivo_a_sala(String nome) {
		executar(() -> servico.arquivar(identificadorDe(nome)));
	}

	@Quando("eu desarquivo a sala {string}")
	public void eu_desarquivo_a_sala(String nome) {
		executar(() -> servico.desarquivar(identificadorDe(nome)));
	}

	@Quando("eu excluo a sala {string}")
	public void eu_excluo_a_sala(String nome) {
		executar(() -> servico.excluir(identificadorDe(nome)));
	}

	@Quando("eu restauro a sala {string}")
	public void eu_restauro_a_sala(String nome) {
		executar(() -> servico.restaurar(identificadorDe(nome)));
	}

	@Quando("as salas excluídas vencidas são apagadas")
	public void as_salas_excluidas_vencidas_sao_apagadas() {
		executar(servico::apagarExcluidasVencidas);
	}

	@Entao("a sala {string} fica ativa, com os professores {string} e um código de convite")
	public void a_sala_fica_ativa(String nome, String professores) {
		assertNull(excecaoCapturada);
		var sala = porNome(nome);
		assertEquals(SituacaoSala.ATIVA, sala.getSituacao());
		assertEquals(emails(professores), sala.getProfessores());
		assertEquals(new Email(usuario), sala.getCriadaPor());
		assertTrue(sala.getAlunos().isEmpty());
		assertTrue(sala.getMonitores().isEmpty());
		assertNotNull(sala.getCodigoConvite());
	}

	@Entao("existem {int} salas com o nome {string} e códigos de convite diferentes")
	public void existem_salas_com_o_nome(int quantidade, String nome) {
		assertNull(excecaoCapturada);
		var mesmas = salas.values().stream().filter(sala -> sala.getNome().equals(nome)).toList();
		assertEquals(quantidade, mesmas.size());
		assertEquals(quantidade, mesmas.stream().map(Sala::getCodigoConvite).distinct().count());
	}

	@Entao("existe a sala {string}")
	public void existe_a_sala(String nome) {
		assertNull(excecaoCapturada);
		assertNotNull(porNome(nome));
	}

	@Entao("a sala {string} continua com {int} monitores")
	public void a_sala_continua_com_monitores(String nome, int quantidade) {
		assertNull(excecaoCapturada);
		assertEquals(quantidade, porNome(nome).getMonitores().size());
	}

	@Entao("{string} é aluno da sala {string}")
	public void e_aluno_da_sala(String aluno, String nome) {
		assertNull(excecaoCapturada);
		assertTrue(porNome(nome).ehAluno(new Email(aluno)));
	}

	@Entao("{string} não é aluno da sala {string}")
	public void nao_e_aluno_da_sala(String aluno, String nome) {
		assertNull(excecaoCapturada);
		assertFalse(porNome(nome).ehAluno(new Email(aluno)));
	}

	@Entao("são convidados {string}")
	public void sao_convidados(String emails) {
		assertNull(excecaoCapturada);
		assertEquals(emails(emails), new HashSet<>(resultadoConvite.convidados()));
	}

	@Entao("{string} não é convidado porque {string}")
	public void nao_e_convidado_porque(String email, String motivo) {
		assertNull(excecaoCapturada);
		assertTrue(resultadoConvite.recusados().contains(new ConviteRecusado(email, motivo)),
				() -> "Recusados: " + resultadoConvite.recusados());
	}

	@Entao("o convite de {string} para a sala {string} fica {string}")
	public void o_convite_fica(String aluno, String nome, String situacao) {
		assertNull(excecaoCapturada);
		var convites = new ArrayList<>(porNome(nome).getConvites());
		var convite = convites.stream().filter(item -> item.aluno().equals(new Email(aluno))).findFirst()
				.orElseThrow();
		assertEquals(SituacaoConvite.valueOf(situacao), convite.situacao());
	}

	@Entao("a sala {string} fica na situação {string}")
	public void a_sala_fica_na_situacao(String nome, String situacao) {
		assertNull(excecaoCapturada);
		assertEquals(SituacaoSala.valueOf(situacao), porNome(nome).getSituacao());
	}

	@Entao("{string} não vê mais a sala {string}")
	public void nao_ve_mais_a_sala(String professor, String nome) {
		var anterior = List.of(usuario, papel);
		que_estou_logado_como(professor, "PROFESSOR");
		assertFalse(servico.criarAutorizacoes(Optional.of(identificadorDe(nome))).getBuscar());
		que_estou_logado_como(anterior.get(0), anterior.get(1));
	}

	@Entao("a sala {string} não existe mais")
	public void a_sala_nao_existe_mais(String nome) {
		assertNull(excecaoCapturada);
		assertTrue(salas.values().stream().noneMatch(sala -> sala.getNome().equals(nome)));
	}

	@Entao("a sala é recusada por falta de autorização")
	public void recusada_por_autorizacao() {
		assertInstanceOf(NaoAutorizadoExcecao.class, excecaoCapturada);
	}

	@Entao("a sala é recusada com a mensagem {string}")
	public void recusada_com_mensagem(String mensagem) {
		assertNotNull(excecaoCapturada, "Era esperada a mensagem: " + mensagem);
		assertEquals(mensagem, excecaoCapturada.getMessage());
	}

	@Entao("{string} recebe por e-mail o convite para a sala {string}")
	public void recebeConviteDaSala(String aluno, String sala) {
		assertTrue(eventos.stream().anyMatch(evento -> evento instanceof ConviteSalaEnviado convite
				&& convite.sala().equals(sala) && convite.getDestinatarios().contains(new Email(aluno))));
	}
}
