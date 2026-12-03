package br.com.ajudanois.ajudanois.dominio.comunicacao.notificacao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import br.com.ajudanois.ajudanois.dominio.Email;
import br.com.ajudanois.ajudanois.dominio.administrativo.usuario.SituacaoUsuario;
import br.com.ajudanois.ajudanois.dominio.administrativo.usuario.Usuario;
import br.com.ajudanois.ajudanois.dominio.administrativo.usuario.spi.IUsuarioRepositorio;
import br.com.ajudanois.ajudanois.dominio.comunicacao.notificacao.spi.IAceiteNotificacaoRepositorio;
import br.com.ajudanois.ajudanois.dominio.comunicacao.notificacao.spi.INotificadorEmail;
import br.com.ajudanois.ajudanois.dominio.evento.IEventoComEmail;

/** Regras do EX01 aplicadas pelo ouvinte de e-mail. */
class OuvinteEventoEmailTest {
	private static final Email ANA = new Email("ana@aluno.edu");
	private static final Email BRUNO = new Email("bruno@aluno.edu");
	private static final Email LUCAS = new Email("lucas@aluno.edu");
	private static final Email DESCONHECIDO = new Email("fulano@aluno.edu");

	private record Evento(List<Email> getDestinatarios, boolean isExigeAceite) implements IEventoComEmail {
		@Override
		public String getAssunto() {
			return "Comunicado publicado";
		}

		@Override
		public String getTexto() {
			return "Há um novo comunicado na sala.";
		}

		@Override
		public String getLink() {
			return "/sala/postagem/3/visualizacao";
		}
	}

	private final List<Notificacao> enviados = new ArrayList<>();
	private final IAceiteNotificacaoRepositorio aceites = mock(IAceiteNotificacaoRepositorio.class);
	private final IUsuarioRepositorio usuarios = mock(IUsuarioRepositorio.class);
	private OuvinteEventoEmail ouvinte;

	@BeforeEach
	void preparar() {
		// Ana: ativa e aceitou. Bruno: ativo, sem aceite. Lucas: aceitou, mas foi removido.
		usuario(ANA, SituacaoUsuario.ATIVO, true);
		usuario(BRUNO, SituacaoUsuario.ATIVO, false);
		usuario(LUCAS, SituacaoUsuario.REMOVIDO, true);
		when(usuarios.existePorIdentificador(DESCONHECIDO)).thenReturn(false);
		when(aceites.buscarAceite(DESCONHECIDO)).thenReturn(Optional.empty());
		ouvinte = new OuvinteEventoEmail(enviados::add, aceites, usuarios);
	}

	private void usuario(Email email, SituacaoUsuario situacao, boolean aceitou) {
		var usuario = mock(Usuario.class);
		when(usuario.getSituacao()).thenReturn(situacao);
		when(usuarios.existePorIdentificador(email)).thenReturn(true);
		when(usuarios.buscarPorIdentificador(email)).thenReturn(usuario);
		when(aceites.buscarAceite(email))
				.thenReturn(aceitou ? Optional.of(LocalDateTime.of(2026, 3, 1, 8, 0)) : Optional.empty());
	}

	@Test
	void enviaSoParaUsuariosAtivosQueAceitaram() {
		ouvinte.receber(new Evento(List.of(ANA, BRUNO, LUCAS, DESCONHECIDO), true));

		assertEquals(1, enviados.size());
		var email = enviados.getFirst();
		assertEquals(ANA, email.getDestinatario());
		assertEquals("Comunicado publicado", email.getAssunto());
		assertEquals("/sala/postagem/3/visualizacao", email.getLink());
	}

	@Test
	void conviteVaiMesmoSemAceite() {
		ouvinte.receber(new Evento(List.of(BRUNO, DESCONHECIDO), false));

		assertEquals(List.of(BRUNO, DESCONHECIDO), enviados.stream().map(Notificacao::getDestinatario).toList());
	}

	@Test
	void falhaNoEnvioNaoInterrompeOsOutrosDestinatarios() {
		var notificador = mock(INotificadorEmail.class);
		doThrow(new IllegalStateException("fora do ar")).when(notificador).enviar(any());
		var comFalha = new OuvinteEventoEmail(notificador, aceites, usuarios);

		comFalha.receber(new Evento(List.of(BRUNO, DESCONHECIDO), false));

		verify(notificador, times(2)).enviar(any());
	}
}
