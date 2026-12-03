package br.com.ajudanois.ajudanois.dominio.comunicacao.mensagem;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Optional;
import java.util.Set;

import br.com.ajudanois.ajudanois.dominio.Email;
import br.com.ajudanois.ajudanois.dominio.comunicacao.MundoComunicacao;
import br.com.ajudanois.ajudanois.dominio.comunicacao.conversa.Conversa;
import br.com.ajudanois.ajudanois.dominio.comunicacao.conversa.ConversaIdentificador;
import br.com.ajudanois.ajudanois.dominio.evento.IEventoComEmail;
import dev.sauloaraujo.d5.framework.dominio.spi.NaoAutorizadoExcecao;
import io.cucumber.java.pt.Dado;
import io.cucumber.java.pt.Entao;
import io.cucumber.java.pt.Quando;

public final class MensagemStepDefinitions {
	private final MundoComunicacao mundo = new MundoComunicacao();
	private ConversaIdentificador individual;
	private ConversaIdentificador chat;
	private RuntimeException excecao;

	private void executar(Runnable acao) {
		excecao = null;
		try {
			acao.run();
		} catch (RuntimeException capturada) {
			excecao = capturada;
		}
	}

	private ConversaIdentificador gravar(Conversa conversa) {
		return mundo.conversaRepositorio.incluir(conversa).getIdentificador().orElseThrow();
	}

	@Dado("a sala {int}, ativa, da professora {string} com os alunos {string}")
	public void sala(int numero, String professora, String alunos) {
		mundo.criarSala(numero, Set.of(new Email(professora)), Set.of(), MundoComunicacao.emails(alunos));
	}

	@Dado("a conversa individual de {string} com {string}")
	public void conversaIndividual(String pessoa, String outra) {
		individual = gravar(Conversa.individual(new Email(pessoa), new Email(outra)));
	}

	@Dado("o chat da sala {int}")
	public void chatDaSala(int numero) {
		chat = gravar(Conversa.chatDaSala(mundo.sala(numero)));
	}

	@Dado("que {string} está escrevendo com o papel {string}")
	public void logar(String email, String papel) {
		mundo.logar(email, papel);
	}

	@Dado("que a sala {int} foi arquivada")
	public void arquivar(int numero) {
		mundo.arquivarSala(numero);
	}

	private void enviar(ConversaIdentificador conversa, Optional<String> texto, Optional<AnexoMensagem> anexo,
			Optional<MensagemIdentificador> respostaA) {
		executar(() -> mundo.mensagemServico.enviar(conversa, texto, anexo, respostaA));
	}

	@Quando("envio {string} na conversa individual")
	public void enviarIndividual(String texto) {
		enviar(individual, Optional.of(texto), Optional.empty(), Optional.empty());
	}

	@Quando("envio {string} no chat da sala")
	public void enviarChat(String texto) {
		enviar(chat, Optional.of(texto), Optional.empty(), Optional.empty());
	}

	@Quando("envio um texto com {int} caracteres na conversa individual")
	public void enviarLongo(int tamanho) {
		enviar(individual, Optional.of("a".repeat(tamanho)), Optional.empty(), Optional.empty());
	}

	@Quando("envio só o anexo {string} com {int} MB na conversa individual")
	public void enviarAnexo(String nome, int megas) {
		executar(() -> {
			var anexo = new AnexoMensagem(nome, "application/pdf", new byte[megas * 1024 * 1024]);
			mundo.mensagemServico.enviar(individual, Optional.empty(), Optional.of(anexo), Optional.empty());
		});
	}

	@Quando("respondo a última mensagem com {string}")
	public void responder(String texto) {
		var original = mundo.ultimaMensagem();
		enviar(original.getConversa(), Optional.of(texto), Optional.empty(), original.getIdentificador());
	}

	@Quando("edito a última mensagem para {string}")
	public void editar(String texto) {
		var identificador = mundo.ultimaMensagem().getIdentificador().orElseThrow();
		executar(() -> mundo.mensagemServico.editar(identificador, Optional.of(texto), Optional.empty()));
	}

	@Quando("excluo a última mensagem")
	public void excluir() {
		var identificador = mundo.ultimaMensagem().getIdentificador().orElseThrow();
		executar(() -> mundo.mensagemServico.excluir(identificador));
	}

	@Quando("oculto a última mensagem")
	public void ocultar() {
		var identificador = mundo.ultimaMensagem().getIdentificador().orElseThrow();
		executar(() -> mundo.mensagemServico.ocultar(identificador));
	}

	@Quando("marco a conversa individual como lida")
	public void marcarComoLida() {
		executar(() -> mundo.mensagemServico.marcarConversaComoLida(individual));
	}

	@Entao("a última mensagem tem o texto {string}")
	public void conferirTexto(String texto) {
		assertEquals(null, excecao);
		assertEquals(Optional.of(texto), mundo.ultimaMensagem().getTexto());
	}

	@Entao("a última mensagem tem o anexo {string}")
	public void conferirAnexo(String nome) {
		assertEquals(null, excecao);
		assertEquals(nome, mundo.ultimaMensagem().getAnexo().orElseThrow().getNome());
		assertTrue(mundo.ultimaMensagem().getTexto().isEmpty());
	}

	@Entao("a última mensagem responde a mensagem anterior")
	public void conferirResposta() {
		var mensagens = mundo.mensagens.values().stream().toList();
		var anterior = mensagens.get(mensagens.size() - 2);
		assertEquals(anterior.getIdentificador(), mundo.ultimaMensagem().getRespostaA());
	}

	@Entao("{string} recebe um e-mail com o link da conversa")
	public void conferirEmail(String email) {
		assertEquals(1, mundo.eventos.size());
		var evento = (IEventoComEmail) mundo.eventos.getFirst();
		assertEquals(java.util.List.of(new Email(email)), evento.getDestinatarios());
		assertEquals(MensagemServico.linkConversa(mundo.ultimaMensagem().getConversa()), evento.getLink());
	}

	@Entao("ninguém recebe e-mail da mensagem")
	public void semEmail() {
		assertTrue(mundo.eventos.isEmpty());
	}

	@Entao("a última mensagem tem o texto {string} e aparece como editada")
	public void conferirEdicao(String texto) {
		conferirTexto(texto);
		assertTrue(mundo.ultimaMensagem().getEditadaEm().isPresent());
	}

	@Entao("a última mensagem não foi lida por {string}")
	public void naoLida(String email) {
		assertFalse(mundo.ultimaMensagem().lidaPor(new Email(email)));
	}

	@Entao("a última mensagem está {string} e sem texto")
	public void conferirSituacao(String situacao) {
		assertEquals(null, excecao);
		var mensagem = mundo.ultimaMensagem();
		assertEquals(SituacaoMensagem.valueOf(situacao), mensagem.getSituacao());
		assertTrue(mensagem.getTexto().isEmpty() && mensagem.getAnexo().isEmpty());
	}

	@Entao("as {int} mensagens foram lidas por {string}")
	public void lidas(int quantidade, String email) {
		var leitor = new Email(email);
		assertEquals(quantidade, mundo.mensagens.values().stream().filter(mensagem -> mensagem.lidaPor(leitor)).count());
	}

	@Entao("a mensagem é recusada com a mensagem {string}")
	public void recusada(String mensagem) {
		assertNotNull(excecao, "Era esperada a mensagem: " + mensagem);
		assertEquals(mensagem, excecao.getMessage());
	}

	@Entao("a mensagem é recusada por falta de autorização")
	public void naoAutorizada() {
		assertInstanceOf(NaoAutorizadoExcecao.class, excecao);
	}
}
