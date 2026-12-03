package br.com.ajudanois.ajudanois.aplicacao.administrativo.usuario;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;

import java.util.Optional;

import org.junit.jupiter.api.Test;

import br.com.ajudanois.ajudanois.aplicacao.administrativo.usuario.spi.IUsuarioAplicacaoRepositorio;
import br.com.ajudanois.ajudanois.dominio.Email;
import br.com.ajudanois.ajudanois.dominio.administrativo.usuario.UsuarioServico;
import br.com.ajudanois.ajudanois.dominio.comunicacao.notificacao.AceiteNotificacaoServico;

class UsuarioAplicacaoServicoTest {
	private static final Email EMAIL = new Email("ana@aluno.edu");
	private static final Optional<String> MATRICULA = Optional.of("2024100011");
	private final UsuarioServico usuarios = mock(UsuarioServico.class);
	private final AceiteNotificacaoServico aceites = mock(AceiteNotificacaoServico.class);
	private final UsuarioAplicacaoServico aplicacao = new UsuarioAplicacaoServico(
			mock(IUsuarioAplicacaoRepositorio.class), usuarios, aceites);

	@Test
	void primeiroAcessoRegistraAceiteDoMesmoUsuarioAposValidarCadastro() {
		aplicacao.concluirPrimeiroAcesso(EMAIL, "convite", "Ana", MATRICULA, "senha-segura", true);

		var ordem = inOrder(usuarios, aceites);
		ordem.verify(usuarios).concluirPrimeiroAcesso(EMAIL, "convite", "Ana", MATRICULA, "senha-segura", true);
		ordem.verify(aceites).aceitar(EMAIL);
	}

	@Test
	void cadastroRecusadoNaoRegistraAceite() {
		doThrow(new IllegalArgumentException("Convite inválido")).when(usuarios)
				.concluirPrimeiroAcesso(EMAIL, "inválido", "Ana", MATRICULA, "senha-segura", true);

		assertThrows(IllegalArgumentException.class, () -> aplicacao.concluirPrimeiroAcesso(
				EMAIL, "inválido", "Ana", MATRICULA, "senha-segura", true));
		verifyNoInteractions(aceites);
	}
}
