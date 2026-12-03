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

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import br.com.ajudanois.ajudanois.dominio.Autorizacao;
import br.com.ajudanois.ajudanois.dominio.Email;
import br.com.ajudanois.ajudanois.dominio.administrativo.usuario.spi.IUsuarioRepositorio;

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
	private final UsuarioServico servico = new UsuarioServico(segurancaServico, repositorio,
			senha -> "{codificada}" + senha);

	private String usuarioAtual = "";
	private Autorizacao papelAtual = Autorizacao.ALUNO;
	private ResultadoAutorizacao resultado;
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
		when(repositorio.existeOutroProfessor(anyString(), any())).thenAnswer(chamada -> {
			String materia = chamada.getArgument(0);
			Email ignorado = chamada.getArgument(1);
			return usuarios.values().stream()
					.anyMatch(usuario -> !usuario.getEmail().equals(ignorado)
							&& usuario.getSituacao() != SituacaoUsuario.REMOVIDO
							&& usuario.getMaterias().contains(materia));
		});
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
				Optional.of(Convite.novo(CODIGO, LocalDate.now())));
	}

	@Dado("que existe o usuário pendente {string} com o papel {string} e o convite vencido")
	public void queExisteOUsuarioPendenteComConviteVencido(String email, String papel) {
		guardar(email, papel, SituacaoUsuario.CONVITE_PENDENTE, Optional.empty(), List.of(),
				Optional.of(Convite.novo(CODIGO, LocalDate.now().minusDays(8))));
	}

	@Dado("que existe o professor {string} com as matérias {string}")
	public void queExisteOProfessor(String email, String materias) {
		guardar(email, "PROFESSOR", SituacaoUsuario.ATIVO, Optional.empty(), lista(materias), Optional.empty());
	}

	@Dado("que eu removi o usuário {string}")
	public void queEuRemoviOUsuario(String email) {
		servico.remover(new Email(email));
	}

	@Quando("eu autorizo os e-mails {string} como {string}")
	public void euAutorizoOsEmails(String emails, String papel) {
		resultado = servico.autorizar(emails, Autorizacao.valueOf(papel), List.of());
	}

	@Quando("eu tento autorizar os e-mails {string} como {string}")
	public void euTentoAutorizarOsEmails(String emails, String papel) {
		executar(() -> servico.autorizar(emails, Autorizacao.valueOf(papel), List.of()));
	}

	@Quando("eu tento autorizar os e-mails {string} como {string} com as matérias {string}")
	public void euTentoAutorizarOsEmailsComMaterias(String emails, String papel, String materias) {
		executar(() -> servico.autorizar(emails, Autorizacao.valueOf(papel), lista(materias)));
	}

	@Quando("eu reenvio o convite de {string}")
	public void euReenvioOConvite(String email) {
		servico.reenviarConvite(new Email(email));
	}

	@Quando("eu cancelo o convite de {string}")
	public void euCanceloOConvite(String email) {
		servico.cancelarConvite(new Email(email));
	}

	@Quando("{string} faz o primeiro acesso com o nome {string}, a matrícula {string} e a senha {string}")
	public void fazOPrimeiroAcesso(String email, String nome, String matricula, String senha) {
		executar(() -> servico.concluirPrimeiroAcesso(new Email(email), CODIGO, nome, Optional.of(matricula), senha,
				true));
	}

	@Quando("{string} tenta o primeiro acesso sem aceitar notificações")
	public void tentarPrimeiroAcessoSemAceite(String email) {
		executar(() -> servico.concluirPrimeiroAcesso(new Email(email), CODIGO, "Ana", Optional.of("2024100011"),
				"senha-segura", false));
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

	@Entao("os e-mails aceitos são {string}")
	public void osEmailsAceitosSao(String emails) {
		assertEquals(lista(emails), resultado.aceitos());
	}

	@Entao("o e-mail {string} é recusado com o motivo {string}")
	public void oEmailERecusado(String email, String motivo) {
		assertTrue(resultado.recusados().contains(new EmailRecusado(email, motivo)), resultado.recusados()::toString);
	}

	@Entao("o usuário {string} fica com a situação {string}")
	public void oUsuarioFicaComASituacao(String email, String situacao) {
		semExcecao();
		assertEquals(SituacaoUsuario.valueOf(situacao), usuario(email).getSituacao());
	}

	@Entao("o usuário {string} tem um convite que vale por 7 dias")
	public void temUmConvite(String email) {
		var convite = usuario(email).getConvite().orElseThrow();
		assertEquals(LocalDate.now().plusDays(7), convite.validade());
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

	@Entao("o professor {string} leciona {string}")
	public void oProfessorLeciona(String email, String materias) {
		semExcecao();
		assertEquals(lista(materias), usuario(email).getMaterias());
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
				convite, List.of(new AlteracaoUsuario(LocalDateTime.now(), "E-mail autorizado", "coordenacao")));
		usuarios.put(usuario.getEmail(), usuario);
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
}
