package br.com.ajudanois.ajudanois.dominio.comunicacao.notificacao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.System.Logger;
import java.text.MessageFormat;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;
import java.util.function.Supplier;

import org.junit.jupiter.api.Test;

import br.com.ajudanois.ajudanois.dominio.Email;
import br.com.ajudanois.ajudanois.dominio.comunicacao.notificacao.spi.INotificadorEmail;

/** Testes dos decoradores do notificador de e-mail (padrão Decorator). */
class NotificadorEmailDecoradoresTest {
	private static final Notificacao EMAIL = Notificacao.nova(new Email("ana@aluno.edu"), "Resultado do processo",
			"Você foi aprovada.", "/selecao/inscricao/1/visualizacao", LocalDateTime.of(2026, 12, 3, 10, 0));

	/** Envio falso que falha nas primeiras chamadas e guarda os e-mails enviados. */
	private static final class EnvioFalso implements INotificadorEmail {
		private int falhasRestantes;
		private int chamadas;
		private final List<Notificacao> enviados = new ArrayList<>();

		EnvioFalso(int falhas) {
			this.falhasRestantes = falhas;
		}

		@Override
		public void enviar(Notificacao notificacao) {
			chamadas++;
			if (falhasRestantes > 0) {
				falhasRestantes--;
				throw new IllegalStateException("servidor de e-mail fora do ar");
			}
			enviados.add(notificacao);
		}
	}

	/** Registro em memória, para conferir o que foi para o log. */
	private static final class RegistroFalso implements Logger {
		private final List<String> linhas = new ArrayList<>();

		@Override
		public String getName() {
			return "teste";
		}

		@Override
		public boolean isLoggable(Level level) {
			return true;
		}

		@Override
		public void log(Level level, ResourceBundle bundle, String msg, Throwable thrown) {
			linhas.add(level + " " + msg);
		}

		@Override
		public void log(Level level, ResourceBundle bundle, String format, Object... params) {
			linhas.add(level + " " + MessageFormat.format(format, params));
		}

		@Override
		public void log(Level level, Supplier<String> msgSupplier) {
			linhas.add(level + " " + msgSupplier.get());
		}
	}

	@Test
	void novaTentativaEnviaDepoisDeFalhas() {
		var envio = new EnvioFalso(2);

		new NotificadorEmailComNovaTentativa(envio, 3).enviar(EMAIL);

		assertEquals(3, envio.chamadas);
		assertEquals(List.of(EMAIL), envio.enviados);
	}

	@Test
	void novaTentativaDesisteDepoisDoLimite() {
		var envio = new EnvioFalso(5);

		var falha = assertThrows(IllegalStateException.class,
				() -> new NotificadorEmailComNovaTentativa(envio, 3).enviar(EMAIL));

		assertEquals("servidor de e-mail fora do ar", falha.getMessage());
		assertEquals(3, envio.chamadas);
		assertTrue(envio.enviados.isEmpty());
	}

	@Test
	void novaTentativaExigePeloMenosUmaTentativa() {
		assertThrows(IllegalArgumentException.class, () -> new NotificadorEmailComNovaTentativa(new EnvioFalso(0), 0));
	}

	@Test
	void registroAnotaEnvioComSucesso() {
		var envio = new EnvioFalso(0);
		var registro = new RegistroFalso();

		new NotificadorEmailComRegistro(envio, registro).enviar(EMAIL);

		assertEquals(List.of(EMAIL), envio.enviados);
		assertEquals(List.of("INFO E-mail enviado para ana@aluno.edu: Resultado do processo"), registro.linhas);
	}

	@Test
	void registroAnotaFalhaERepassaAExcecao() {
		var registro = new RegistroFalso();
		var decorador = new NotificadorEmailComRegistro(new EnvioFalso(1), registro);

		assertThrows(IllegalStateException.class, () -> decorador.enviar(EMAIL));

		assertEquals(List.of("WARNING Falha ao enviar e-mail para ana@aluno.edu: Resultado do processo"),
				registro.linhas);
	}

	@Test
	void decoradoresEmpilhadosRegistramUmEnvioSoDepoisDasNovasTentativas() {
		var envio = new EnvioFalso(1);
		var registro = new RegistroFalso();
		INotificadorEmail notificador = new NotificadorEmailComRegistro(new NotificadorEmailComNovaTentativa(envio, 3),
				registro);

		notificador.enviar(EMAIL);

		assertEquals(2, envio.chamadas);
		assertSame(EMAIL, envio.enviados.getFirst());
		assertEquals(List.of("INFO E-mail enviado para ana@aluno.edu: Resultado do processo"), registro.linhas);
	}
}
