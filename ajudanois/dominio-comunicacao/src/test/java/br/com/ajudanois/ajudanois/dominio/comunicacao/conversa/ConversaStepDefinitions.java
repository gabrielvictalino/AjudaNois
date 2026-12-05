package br.com.ajudanois.ajudanois.dominio.comunicacao.conversa;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.function.Supplier;

import br.com.ajudanois.ajudanois.dominio.Email;
import br.com.ajudanois.ajudanois.dominio.comunicacao.MundoComunicacao;
import dev.sauloaraujo.d5.framework.dominio.spi.NaoAutorizadoExcecao;
import io.cucumber.java.pt.Dado;
import io.cucumber.java.pt.Entao;
import io.cucumber.java.pt.Quando;

public final class ConversaStepDefinitions {
	private final MundoComunicacao mundo = new MundoComunicacao();
	private final List<Conversa> abertas = new ArrayList<>();
	private RuntimeException excecao;

	private void executar(Supplier<Conversa> acao) {
		excecao = null;
		try {
			abertas.add(acao.get());
		} catch (RuntimeException capturada) {
			excecao = capturada;
		}
	}

	private Conversa ultima() {
		return abertas.getLast();
	}

	@Dado("a sala ativa {int} com a professora {string}, o monitor {string} e os alunos {string}")
	public void sala_com_monitor(int numero, String professora, String monitor, String alunos) {
		mundo.criarSala(numero, Set.of(new Email(professora)), Set.of(new Email(monitor)), MundoComunicacao.emails(alunos));
	}

	@Dado("a sala ativa {int} com a professora {string} e os alunos {string}")
	public void sala(int numero, String professora, String alunos) {
		mundo.criarSala(numero, Set.of(new Email(professora)), Set.of(), MundoComunicacao.emails(alunos));
	}

	@Dado("a sala {int} tem a postagem {string}")
	public void postagem(int numero, String postagem) {
		mundo.postagens.put(new PostagemReferencia(postagem), new PostagemDoMural(mundo.sala(numero), Set.of()));
	}

	@Dado("a sala {int} tem o comunicado {string} para os alunos {string}")
	public void comunicado(int numero, String postagem, String alunos) {
		mundo.postagens.put(new PostagemReferencia(postagem),
				new PostagemDoMural(mundo.sala(numero), MundoComunicacao.emails(alunos)));
	}

	@Dado("que {string} usa o sistema com o papel {string}")
	public void logar(String email, String papel) {
		mundo.logar(email, papel);
	}

	@Quando("inicio a conversa individual com {string}")
	public void iniciar(String email) {
		executar(() -> mundo.conversaServico.iniciarIndividual(new Email(email)));
	}

	@Quando("abro o chat da sala {int}")
	public void abrirChat(int numero) {
		executar(() -> mundo.conversaServico.abrirChatDaSala(mundo.sala(numero)));
	}

	@Quando("abro os comentários da postagem {string} da sala {int}")
	public void abrirComentarios(String postagem, int numero) {
		executar(() -> mundo.conversaServico.abrirComentarios(mundo.sala(numero), new PostagemReferencia(postagem)));
	}

	@Quando("abro a última conversa")
	public void abrirUltima() {
		var identificador = ultima().getIdentificador().orElseThrow();
		executar(() -> mundo.conversaServico.buscar(identificador));
	}

	@Quando("a sala {int} é arquivada")
	public void arquivar(int numero) {
		mundo.arquivarSala(numero);
	}

	@Quando("a sala {int} é excluída")
	public void excluir(int numero) {
		mundo.excluirSala(numero);
	}

	@Quando("{string} sai da sala {int}")
	public void sair(String email, int numero) {
		mundo.sairDaSala(numero, new Email(email));
	}

	@Entao("existe {int} conversa individual entre {string} e {string}")
	public void conferirIndividual(int quantidade, String pessoa, String outra) {
		var total = mundo.conversas.values().stream().filter(conversa -> conversa.individual()
				&& conversa.envolve(new Email(pessoa)) && conversa.envolve(new Email(outra))).count();
		assertEquals(quantidade, total);
	}

	@Entao("as duas pessoas caíram na mesma conversa")
	public void mesmaConversa() {
		assertEquals(abertas.get(0).getIdentificador(), abertas.get(1).getIdentificador());
	}

	@Entao("existe {int} chat da sala {int}")
	public void conferirChat(int quantidade, int numero) {
		var total = mundo.conversas.values().stream().filter(conversa -> conversa.getTipo() == TipoConversa.CHAT_DA_SALA
				&& conversa.getSala().equals(Optional.of(mundo.sala(numero)))).count();
		assertEquals(quantidade, total);
	}

	@Entao("existem {int} conversas de comentários da postagem {string}")
	public void conferirComentarios(int quantidade, String postagem) {
		var total = mundo.conversas.values().stream()
				.filter(conversa -> conversa.getPostagem().equals(Optional.of(new PostagemReferencia(postagem)))).count();
		assertEquals(quantidade, total);
	}

	private ConversaAutorizacoes autorizacoes() {
		assertNotNull(ultima(), "Nenhuma conversa aberta");
		return mundo.conversaServico.criarAutorizacoes(ultima().getIdentificador());
	}

	@Entao("posso escrever e moderar na última conversa")
	public void escreverModerar() {
		var autorizacoes = autorizacoes();
		assertTrue(autorizacoes.getBuscar() && autorizacoes.getEnviar() && autorizacoes.getModerar());
	}

	@Entao("posso ler e moderar a última conversa, mas não escrever")
	public void lerModerar() {
		var autorizacoes = autorizacoes();
		assertTrue(autorizacoes.getBuscar() && autorizacoes.getModerar());
		assertFalse(autorizacoes.getEnviar());
	}

	@Entao("posso escrever na última conversa, mas não moderar")
	public void escreverSemModerar() {
		var autorizacoes = autorizacoes();
		assertTrue(autorizacoes.getBuscar() && autorizacoes.getEnviar());
		assertFalse(autorizacoes.getModerar());
	}

	@Entao("posso ler a última conversa, mas não escrever")
	public void somenteLeitura() {
		var autorizacoes = autorizacoes();
		assertTrue(autorizacoes.getBuscar());
		assertFalse(autorizacoes.getEnviar());
	}

	@Entao("a conversa é recusada com a mensagem {string}")
	public void recusada(String mensagem) {
		assertNotNull(excecao, "Era esperada a mensagem: " + mensagem);
		assertEquals(mensagem, excecao.getMessage());
	}

	@Entao("a conversa é recusada por falta de autorização")
	public void naoAutorizada() {
		assertInstanceOf(NaoAutorizadoExcecao.class, excecao);
	}
}
