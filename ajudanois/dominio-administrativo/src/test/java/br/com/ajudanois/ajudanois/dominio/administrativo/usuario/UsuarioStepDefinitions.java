package br.com.ajudanois.ajudanois.dominio.administrativo.usuario;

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

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;

import br.com.ajudanois.ajudanois.dominio.Autorizacao;
import br.com.ajudanois.ajudanois.dominio.Email;
import br.com.ajudanois.ajudanois.dominio.administrativo.materia.Materia;
import br.com.ajudanois.ajudanois.dominio.administrativo.materia.MateriaCodigo;
import br.com.ajudanois.ajudanois.dominio.administrativo.materia.MateriaIdentificador;
import br.com.ajudanois.ajudanois.dominio.administrativo.materia.spi.IMateriaRepositorio;
import br.com.ajudanois.ajudanois.dominio.administrativo.usuario.spi.IUsuarioRepositorio;
import br.com.ajudanois.ajudanois.dominio.evento.IEventoDominio;

import dev.sauloaraujo.d5.framework.dominio.AgregadoInexistenteExcecao;
import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;
import dev.sauloaraujo.d5.framework.dominio.spi.NaoAutorizadoExcecao;
import io.cucumber.java.pt.Dado;
import io.cucumber.java.pt.Entao;
import io.cucumber.java.pt.Quando;

public final class UsuarioStepDefinitions {
	private static final String CODIGO = "codigo-do-convite";

	private final Map<Email, Usuario> usuarios = new HashMap<>();
	private final Map<Email, String> senhas = new HashMap<>();
	private final ISegurancaServico segurancaServico = mock(ISegurancaServico.class);
	private final IUsuarioRepositorio repositorio = mock(IUsuarioRepositorio.class);
	/** As matérias por código; o identificador de cada uma é o próprio código. */
	private final Map<String, Materia> materias = new TreeMap<>();
	private final Map<String, List<String>> salasAtivas = new HashMap<>();
	private final IMateriaRepositorio materiaRepositorio = mock(IMateriaRepositorio.class);
	private final List<IEventoDominio> eventos = new ArrayList<>();
	private final UsuarioServico servico = new UsuarioServico(segurancaServico, repositorio, materiaRepositorio,
			senha -> "{codificada}" + senha, eventos::add);

	private String usuarioAtual = "";
	private Autorizacao papelAtual = Autorizacao.ALUNO;
	private RuntimeException excecao;

	public UsuarioStepDefinitions() {
		when(segurancaServico.getUsuario()).thenAnswer(chamada -> usuarioAtual);
		when(segurancaServico.possuiAutorizacao(anyString()))
				.thenAnswer(chamada -> papelAtual.name().equals(chamada.getArgument(0)));

		when(repositorio.existePorIdentificador(any()))
				.thenAnswer(chamada -> usuarios.containsKey(chamada.getArgument(0)));
		when(repositorio.buscarPorIdentificador(any())).thenAnswer(chamada -> {
			Email email = chamada.getArgument(0);
			var usuario = usuarios.get(email);
			if (usuario == null) {
				throw new AgregadoInexistenteExcecao(
						String.format(UsuarioServico.IDENTIFICADOR_INEXISTENTE_MODELO, email));
			}
			return usuario;
		});
		when(repositorio.incluir(any())).thenAnswer(chamada -> {
			Usuario usuario = chamada.getArgument(0);
			usuarios.put(usuario.getEmail(), usuario);
			return usuario;
		});
		doAnswer(chamada -> {
			Usuario usuario = chamada.getArgument(0);
			usuarios.put(usuario.getEmail(), usuario);
			return null;
		}).when(repositorio).alterar(any());
		doAnswer(chamada -> usuarios.remove(chamada.getArgument(0))).when(repositorio).excluir(any());
		when(repositorio.contarCoordenadoresAtivos()).thenAnswer(chamada -> usuarios.values().stream()
				.filter(usuario -> usuario.getPapel() == Autorizacao.COORDENADOR
						&& usuario.getSituacao() == SituacaoUsuario.ATIVO)
				.count());
		when(materiaRepositorio.buscarPorCodigo(any())).thenAnswer(
				chamada -> Optional.ofNullable(materias.get(chamada.getArgument(0).toString())));
		when(materiaRepositorio.lecionadasPor(any())).thenAnswer(chamada -> materias.values().stream()
				.filter(materia -> materia.lecionadaPor(chamada.getArgument(0))).toList());
		when(materiaRepositorio.salasAtivasDoProfessor(any(), any())).thenAnswer(chamada -> salasAtivas
				.getOrDefault(chamada.getArgument(0).toString() + " " + chamada.getArgument(1), List.of()));
		doAnswer(chamada -> {
			Materia materia = chamada.getArgument(0);
			materias.put(materia.getCodigo().toString(), materia);
			return null;
		}).when(materiaRepositorio).alterar(any());
		when(repositorio.existePorMatricula(anyString(), any())).thenAnswer(chamada -> {
			String matricula = chamada.getArgument(0);
			Email ignorado = chamada.getArgument(1);
			return usuarios.values().stream().anyMatch(
					usuario -> !usuario.getEmail().equals(ignorado) && usuario.getMatricula().equals(Optional.of(matricula)));
		});
		doAnswer(chamada -> senhas.put(chamada.getArgument(0), chamada.getArgument(1))).when(repositorio)
				.definirSenha(any(), anyString());
	}

	@Dado("que sou o coordenador {string}")
	public void queSouOCoordenador(String email) {
		usuarioAtual = email;
		papelAtual = Autorizacao.COORDENADOR;
	}

	@Dado("que sou o professor {string}")
	public void queSouOProfessor(String email) {
		usuarioAtual = email;
		papelAtual = Autorizacao.PROFESSOR;
	}

	@Dado("que existe o usuário ativo {string} com o papel {string}")
	public void queExisteOUsuarioAtivo(String email, String papel) {
		guardar(email, papel, SituacaoUsuario.ATIVO, Optional.empty(), List.of(), Optional.empty());
	}

	@Dado("que existe o usuário ativo {string} com o papel {string} e a matrícula {string}")
	public void queExisteOUsuarioAtivoComMatricula(String email, String papel, String matricula) {
		guardar(email, papel, SituacaoUsuario.ATIVO, Optional.of(matricula), List.of(), Optional.empty());
	}

	@Dado("que existe o usuário pendente {string} com o papel {string}")
	public void queExisteOUsuarioPendente(String email, String papel) {
		guardar(email, papel, SituacaoUsuario.CONVITE_PENDENTE, Optional.empty(), List.of(),
				Optional.of(new Convite(CODIGO)));
	}

	@Dado("que existe o professor {string} com as matérias {string}")
	public void queExisteOProfessor(String email, String codigos) {
		guardar(email, "PROFESSOR", SituacaoUsuario.ATIVO, Optional.empty(), lista(codigos), Optional.empty());
		for (var codigo : lista(codigos)) {
			var professor = new Email(email);
			materias.compute(codigo, (chave, materia) -> materia == null ? materia(codigo, false, professor)
					: materia.comProfessor(professor));
		}
	}

	@Dado("que existem as matérias ativas {string} com o professor {string}")
	public void queExistemAsMateriasAtivas(String codigos, String professor) {
		lista(codigos).forEach(codigo -> materias.put(codigo, materia(codigo, false, new Email(professor))));
	}

	@Dado("que existe a matéria arquivada {string} com o professor {string}")
	public void queExisteAMateriaArquivada(String codigo, String professor) {
		materias.put(codigo, materia(codigo, true, new Email(professor)));
	}

	@Dado("que o professor {string} está na sala ativa {string} da matéria {string}")
	public void queEstaNaSalaAtiva(String professor, String sala, String codigo) {
		salasAtivas.computeIfAbsent(codigo + " " + professor, chave -> new ArrayList<>()).add(sala);
	}

	@Dado("que eu removi o usuário {string}")
	public void queEuRemoviOUsuario(String email) {
		servico.remover(new Email(email));
	}

	@Quando("eu adiciono o aluno {string} com o nome {string} e a matrícula {string}")
	public void adicionarAluno(String email, String nome, String matricula) {
		executar(() -> servico.adicionar(new Email(email), Autorizacao.ALUNO, nome, Optional.of(matricula), List.of()));
	}

	@Quando("eu adiciono {string} como {string} com o nome {string}, a matrícula {string} e as matérias {string}")
	public void adicionar(String email, String papel, String nome, String matricula, String materias) {
		executar(() -> servico.adicionar(new Email(email), Autorizacao.valueOf(papel), nome, Optional.of(matricula),
				lista(materias)));
	}

	@Entao("o usuário {string} tem o nome {string} e a matrícula {string}")
	public void temNomeEMatricula(String email, String nome, String matricula) {
		assertEquals(Optional.of(nome), usuario(email).getNome());
		assertEquals(Optional.of(matricula), usuario(email).getMatricula());
	}

	@Quando("eu reenvio o convite de {string}")
	public void euReenvioOConvite(String email) {
		servico.reenviarConvite(new Email(email));
	}

	@Quando("eu cancelo o convite de {string}")
	public void euCanceloOConvite(String email) {
		servico.cancelarConvite(new Email(email));
	}

	@Quando("{string} faz o primeiro acesso com a senha {string}")
	public void fazOPrimeiroAcesso(String email, String senha) {
		executar(() -> servico.concluirPrimeiroAcesso(new Email(email), CODIGO, senha));
	}

	@Entao("o convite de {string} continua pendente")
	public void conferirConvitePendente(String email) {
		assertEquals(SituacaoUsuario.CONVITE_PENDENTE, usuario(email).getSituacao());
	}

	@Quando("eu removo o usuário {string}")
	public void euRemovoOUsuario(String email) {
		executar(() -> servico.remover(new Email(email)));
	}

	@Quando("eu altero as matérias de {string} para {string}")
	public void euAlteroAsMaterias(String email, String materias) {
		executar(() -> servico.alterarMaterias(new Email(email), lista(materias)));
	}

	@Entao("o usuário {string} fica com a situação {string}")
	public void oUsuarioFicaComASituacao(String email, String situacao) {
		semExcecao();
		assertEquals(SituacaoUsuario.valueOf(situacao), usuario(email).getSituacao());
	}

	@Entao("o histórico de {string} termina com {string}")
	public void oHistoricoTerminaCom(String email, String descricao) {
		semExcecao();
		var historico = usuario(email).getHistorico();
		assertEquals(descricao, historico.getLast().descricao());
	}

	@Entao("o histórico de {string} tem {int} alterações")
	public void oHistoricoTem(String email, int quantidade) {
		assertEquals(quantidade, usuario(email).getHistorico().size());
	}

	@Entao("o usuário {string} não existe mais")
	public void naoExisteMais(String email) {
		assertFalse(usuarios.containsKey(new Email(email)));
	}

	@Entao("a senha de {string} fica guardada codificada")
	public void aSenhaFicaGuardadaCodificada(String email) {
		assertEquals("{codificada}senha-segura", senhas.get(new Email(email)));
	}

	/** F10 (RN011): as matérias do professor são as mesmas em que ele aparece entre os professores. */
	@Entao("o professor {string} leciona {string}")
	public void oProfessorLeciona(String email, String codigos) {
		semExcecao();
		assertEquals(lista(codigos), usuario(email).getMaterias());
		assertEquals(lista(codigos), materias.values().stream()
				.filter(materia -> materia.lecionadaPor(new Email(email)))
				.map(materia -> materia.getCodigo().toString()).toList());
	}

	@Entao("a matéria {string} fica só com o professor {string}")
	public void aMateriaFicaSoComOProfessor(String codigo, String professor) {
		semExcecao();
		assertEquals(Set.of(new Email(professor)), materias.get(codigo).getProfessores());
	}

	@Entao("a ação é negada por falta de autorização")
	public void aAcaoENegada() {
		assertInstanceOf(NaoAutorizadoExcecao.class, excecao);
	}

	@Entao("a ação é rejeitada com a mensagem {string}")
	public void aAcaoERejeitada(String mensagem) {
		assertNotNull(excecao, "Esperava uma exceção");
		assertEquals(mensagem, excecao.getMessage());
	}

	private void guardar(String email, String papel, SituacaoUsuario situacao, Optional<String> matricula,
			List<String> materias, Optional<Convite> convite) {
		var nome = situacao == SituacaoUsuario.ATIVO ? Optional.of("Nome de " + email) : Optional.<String>empty();
		var usuario = new Usuario(new Email(email), Autorizacao.valueOf(papel), situacao, nome, matricula, materias,
				convite, List.of(new AlteracaoUsuario(LocalDateTime.now(),
				situacao == SituacaoUsuario.ATIVO ? Usuario.PRIMEIRO_ACESSO : "E-mail autorizado", "coordenacao")));
		usuarios.put(usuario.getEmail(), usuario);
	}

	private static Materia materia(String codigo, boolean arquivada, Email professor) {
		return new Materia(Optional.of(new MateriaIdentificador(codigo)), new MateriaCodigo(codigo),
				"Matéria " + codigo, Optional.empty(), Set.of(professor), Optional.of(arquivada));
	}

	private Usuario usuario(String email) {
		return usuarios.get(new Email(email));
	}

	private void executar(Runnable acao) {
		try {
			acao.run();
		} catch (RuntimeException capturada) {
			excecao = capturada;
		}
	}

	private void semExcecao() {
		if (excecao != null) {
			throw new AssertionError("Exceção inesperada: " + excecao.getMessage(), excecao);
		}
	}

	private static List<String> lista(String texto) {
		return Arrays.stream(texto.split(",")).map(String::strip).filter(item -> !item.isEmpty()).toList();
	}

	@Entao("{string} recebe por e-mail o convite de primeiro acesso")
	public void recebeConviteDeAcesso(String email) {
		var convite = usuario(email).getConvite().orElseThrow();
		assertTrue(eventos.stream().anyMatch(evento -> evento instanceof ConviteAcessoEnviado enviado
				&& enviado.email().equals(new Email(email)) && enviado.getLink().contains(convite.codigo())));
	}

	@Quando("o site é criado")
	public void criarSite() {
		servico.cadastrarCoordenadorInicial();
	}

	@Entao("{string} entra com a senha {string}")
	public void entraComASenha(String email, String senha) {
		assertEquals("{codificada}" + senha, senhas.get(new Email(email)));
	}

	@Entao("é publicado o evento de saída das salas para {string}")
	public void publicadoEventoSaidaSalas(String email) {
		assertTrue(eventos.stream()
				.anyMatch(evento -> evento instanceof UsuarioRemovido removido
						&& removido.email().equals(new Email(email))));
	}
}
