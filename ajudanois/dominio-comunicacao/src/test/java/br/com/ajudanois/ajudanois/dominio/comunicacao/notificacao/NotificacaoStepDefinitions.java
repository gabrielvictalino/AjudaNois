package br.com.ajudanois.ajudanois.dominio.comunicacao.notificacao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.mockito.ArgumentCaptor;

import br.com.ajudanois.ajudanois.dominio.Email;
import br.com.ajudanois.ajudanois.dominio.administrativo.usuario.SituacaoUsuario;
import br.com.ajudanois.ajudanois.dominio.administrativo.usuario.Usuario;
import br.com.ajudanois.ajudanois.dominio.administrativo.usuario.spi.IUsuarioRepositorio;
import br.com.ajudanois.ajudanois.dominio.comunicacao.notificacao.spi.IAceiteNotificacaoRepositorio;
import br.com.ajudanois.ajudanois.dominio.comunicacao.notificacao.spi.INotificadorEmail;
import br.com.ajudanois.ajudanois.dominio.evento.IEventoComEmail;
import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;
import io.cucumber.java.pt.Dado;
import io.cucumber.java.pt.Quando;
import io.cucumber.java.pt.Entao;

public class NotificacaoStepDefinitions {
	private static final Email ANA = new Email("ana@aluno.edu");
	private final IAceiteNotificacaoRepositorio aceites = mock(IAceiteNotificacaoRepositorio.class);
	private final IUsuarioRepositorio usuarios = mock(IUsuarioRepositorio.class);
	private final ISegurancaServico seguranca = mock(ISegurancaServico.class);
	private final INotificadorEmail envio = mock(INotificadorEmail.class);
	private final AceiteNotificacaoServico servico = new AceiteNotificacaoServico(seguranca, aceites);
	private final OuvinteEventoEmail ouvinte = new OuvinteEventoEmail(envio, aceites, usuarios);
	private LocalDateTime dataRegistrada;
	private LocalDateTime primeiroAceite;
	private Notificacao mensagem;

	@Dado("que Ana ainda não aceitou receber notificações")
	public void semAceite() {
		when(seguranca.getUsuario()).thenReturn(ANA.toString());
		when(aceites.buscarAceite(ANA)).thenAnswer(inv -> Optional.ofNullable(dataRegistrada));
		doAnswer(inv -> {
			dataRegistrada = inv.getArgument(1);
			return null;
		}).when(aceites).registrarAceite(eq(ANA), any());
		assertTrue(servico.buscarAceite().isEmpty());
	}

	@Quando("Ana registra seu aceite duas vezes")
	public void aceitarDuasVezes() {
		primeiroAceite = servico.aceitar();
		assertEquals(primeiroAceite, servico.aceitar());
	}

	@Entao("a consulta de Ana mostra a data do primeiro aceite")
	public void consultar() {
		assertEquals(Optional.of(primeiroAceite), servico.buscarAceite());
	}

	@Entao("o aceite foi gravado uma única vez")
	public void conferirGravacao() {
		verify(aceites).registrarAceite(eq(ANA), any());
	}

	private void prepararUsuario(SituacaoUsuario situacao, boolean aceitou) {
		var usuario = mock(Usuario.class);
		when(usuario.getSituacao()).thenReturn(situacao);
		when(usuarios.existePorIdentificador(ANA)).thenReturn(true);
		when(usuarios.buscarPorIdentificador(ANA)).thenReturn(usuario);
		when(aceites.buscarAceite(ANA)).thenReturn(aceitou
				? Optional.of(LocalDateTime.of(2026, 8, 1, 9, 0)) : Optional.empty());
	}

	@Dado("que Ana está ativa e aceitou receber notificações")
	public void ativaComAceite() {
		prepararUsuario(SituacaoUsuario.ATIVO, true);
	}

	@Dado("que Ana está ativa e ainda não aceitou receber notificações")
	public void ativaSemAceite() {
		prepararUsuario(SituacaoUsuario.ATIVO, false);
	}

	@Dado("que Ana foi removida após aceitar as notificações")
	public void removida() {
		prepararUsuario(SituacaoUsuario.REMOVIDO, true);
	}

	private record Evento(String getAssunto, String getTexto, String getLink, boolean isExigeAceite)
			implements IEventoComEmail {
		@Override
		public List<Email> getDestinatarios() {
			return List.of(ANA);
		}
	}

	@Quando("chega um evento de comunicado publicado para Ana")
	public void comunicado() {
		ouvinte.receber(new Evento("Comunicado publicado", "A lista de revisão está disponível.",
				"/sala/postagem/3/visualizacao", true));
	}

	@Quando("chega um evento de convite de primeiro acesso para Ana")
	public void convite() {
		ouvinte.receber(new Evento("Convite de primeiro acesso", "Conclua seu cadastro.",
				"/primeiro-acesso?email=ana%40aluno.edu&codigo=convite", false));
	}

	@Entao("Ana recebe um único e-mail com o assunto {string}")
	public void conferirDestinatarioEAssunto(String assunto) {
		var captor = ArgumentCaptor.forClass(Notificacao.class);
		verify(envio).enviar(captor.capture());
		mensagem = captor.getValue();
		assertEquals(ANA, mensagem.getDestinatario());
		assertEquals(assunto, mensagem.getAssunto());
	}

	@Entao("o texto é {string} e o link é {string}")
	public void conferirConteudo(String texto, String link) {
		assertEquals(texto, mensagem.getTexto());
		assertEquals(link, mensagem.getLink());
	}

	@Entao("nenhum e-mail é enviado")
	public void conferirAusenciaDeEnvio() {
		verifyNoInteractions(envio);
	}
}
