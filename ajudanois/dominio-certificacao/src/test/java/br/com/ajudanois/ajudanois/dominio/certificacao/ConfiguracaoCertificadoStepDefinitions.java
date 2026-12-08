package br.com.ajudanois.ajudanois.dominio.certificacao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.jspecify.annotations.Nullable;

import br.com.ajudanois.ajudanois.dominio.certificacao.assinatura.Assinatura;
import br.com.ajudanois.ajudanois.dominio.certificacao.assinatura.AssinaturaIdentificador;
import br.com.ajudanois.ajudanois.dominio.certificacao.assinatura.AssinaturaServico;
import br.com.ajudanois.ajudanois.dominio.certificacao.assinatura.CopiaAssinatura;
import br.com.ajudanois.ajudanois.dominio.certificacao.assinatura.ImagemAssinatura;
import br.com.ajudanois.ajudanois.dominio.certificacao.assinatura.spi.IAssinaturaRepositorio;
import br.com.ajudanois.ajudanois.dominio.certificacao.configuracaohoras.ConfiguracaoHoras;
import br.com.ajudanois.ajudanois.dominio.certificacao.configuracaohoras.ConfiguracaoHorasIdentificador;
import br.com.ajudanois.ajudanois.dominio.certificacao.configuracaohoras.ConfiguracaoHorasServico;
import br.com.ajudanois.ajudanois.dominio.certificacao.configuracaohoras.spi.IConfiguracaoHorasRepositorio;
import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;
import dev.sauloaraujo.d5.framework.dominio.spi.NaoAutorizadoExcecao;
import io.cucumber.java.pt.Dado;
import io.cucumber.java.pt.Entao;
import io.cucumber.java.pt.Quando;

public final class ConfiguracaoCertificadoStepDefinitions {
	private static final ConfiguracaoHorasIdentificador CONFIGURACAO = new ConfiguracaoHorasIdentificador("1");
	private static final AssinaturaIdentificador ASSINATURA = new AssinaturaIdentificador("1");

	private Optional<ConfiguracaoHoras> configuracao = Optional.empty();
	private Optional<Assinatura> assinatura = Optional.empty();
	private Optional<CopiaAssinatura> copiaNoCertificado = Optional.empty();

	private final ISegurancaServico segurancaServico = mock(ISegurancaServico.class);
	private final IConfiguracaoHorasRepositorio configuracaoRepositorio = mock(IConfiguracaoHorasRepositorio.class);
	private final IAssinaturaRepositorio assinaturaRepositorio = mock(IAssinaturaRepositorio.class);
	private final ConfiguracaoHorasServico configuracaoServico = new ConfiguracaoHorasServico(segurancaServico,
			configuracaoRepositorio);
	private final AssinaturaServico assinaturaServico = new AssinaturaServico(segurancaServico,
			assinaturaRepositorio);

	private @Nullable RuntimeException excecaoCapturada;

	public ConfiguracaoCertificadoStepDefinitions() {
		when(configuracaoRepositorio.atual()).thenAnswer(chamada -> configuracao);
		when(configuracaoRepositorio.existePorIdentificador(any())).thenAnswer(chamada -> configuracao.isPresent());
		when(configuracaoRepositorio.buscarPorIdentificador(any())).thenAnswer(chamada -> configuracao.orElseThrow());
		doAnswer(chamada -> {
			configuracao = Optional.of(chamada.getArgument(0));
			return null;
		}).when(configuracaoRepositorio).alterar(any());

		when(assinaturaRepositorio.atual()).thenAnswer(chamada -> assinatura);
		when(assinaturaRepositorio.existePorIdentificador(any())).thenAnswer(chamada -> assinatura.isPresent());
		when(assinaturaRepositorio.buscarPorIdentificador(any())).thenAnswer(chamada -> assinatura.orElseThrow());
		when(assinaturaRepositorio.incluir(any())).thenAnswer(chamada -> {
			Assinatura nova = chamada.getArgument(0);
			assinatura = Optional.of(new Assinatura(Optional.of(ASSINATURA), nova.getNome(), nova.getImagem()));
			return assinatura.get();
		});
		doAnswer(chamada -> {
			assinatura = Optional.of(chamada.getArgument(0));
			return null;
		}).when(assinaturaRepositorio).alterar(any());
		doAnswer(chamada -> {
			assinatura = Optional.empty();
			return null;
		}).when(assinaturaRepositorio).excluir(any());
	}

	private void executar(Runnable acao) {
		excecaoCapturada = null;
		try {
			acao.run();
		} catch (RuntimeException excecao) {
			excecaoCapturada = excecao;
		}
	}

	/** Um arquivo do tipo, do tamanho pedido, que começa como o tipo começa. */
	private static byte[] arquivo(String tipo, int kb) {
		var conteudo = new byte[kb * 1024];
		var inicio = switch (tipo) {
		case "PNG" -> new byte[] { (byte) 0x89, 'P', 'N', 'G' };
		case "JPG" -> new byte[] { (byte) 0xFF, (byte) 0xD8, (byte) 0xFF };
		default -> new byte[] { 'G', 'I', 'F', '8' };
		};
		System.arraycopy(inicio, 0, conteudo, 0, inicio.length);
		return conteudo;
	}

	private static String mime(String tipo) {
		return switch (tipo) {
		case "PNG" -> ImagemAssinatura.PNG;
		case "JPG" -> ImagemAssinatura.JPG;
		default -> "image/gif";
		};
	}

	@Dado("que a configuração atual é de {int} horas a até {int} monitorias")
	public void configuracaoAtual(int horas, int monitorias) {
		configuracao = Optional.of(new ConfiguracaoHoras(Optional.of(CONFIGURACAO), horas, monitorias));
	}

	@Dado("que estou logado como {string} com o papel {string}")
	public void logado(String usuario, String papel) {
		when(segurancaServico.getUsuario()).thenReturn(usuario);
		when(segurancaServico.possuiAutorizacao(anyString())).thenAnswer(chamada -> papel.equals(chamada.getArgument(0)));
	}

	@Dado("que a assinatura de {string} está cadastrada com imagem")
	public void assinaturaCadastrada(String nome) {
		assinatura = Optional.of(new Assinatura(Optional.of(ASSINATURA), nome,
				Optional.of(new ImagemAssinatura(ImagemAssinatura.PNG, arquivo("PNG", 10)))));
	}

	@Dado("que um certificado guardou a cópia da assinatura atual")
	public void copiaGuardada() {
		copiaNoCertificado = Optional.of(assinatura.orElseThrow().copiar());
	}

	@Quando("eu altero a configuração para {int} horas a até {int} monitorias")
	public void alterarConfiguracao(int horas, int monitorias) {
		executar(() -> configuracaoServico.alterar(new ConfiguracaoHoras(Optional.of(CONFIGURACAO), horas, monitorias)));
	}

	@Quando("eu cadastro a assinatura de {string} com uma imagem {word} de {int} KB")
	public void cadastrarComImagem(String nome, String tipo, int kb) {
		executar(() -> assinaturaServico.incluir(new Assinatura(Optional.empty(), nome,
				Optional.of(new ImagemAssinatura(mime(tipo), arquivo(tipo, kb))))));
	}

	@Quando("eu cadastro a assinatura de {string} sem imagem")
	public void cadastrarSemImagem(String nome) {
		executar(() -> assinaturaServico.incluir(new Assinatura(Optional.empty(), nome, Optional.empty())));
	}

	@Quando("eu removo a imagem da assinatura")
	public void removerImagem() {
		executar(() -> assinaturaServico.removerImagem(ASSINATURA));
	}

	@Quando("eu excluo a assinatura")
	public void excluirAssinatura() {
		executar(() -> assinaturaServico.excluir(ASSINATURA));
	}

	@Entao("a alteração das configurações é concluída")
	public void concluida() {
		assertNull(excecaoCapturada, () -> "Exceção inesperada: " + excecaoCapturada);
	}

	@Entao("a alteração das configurações é recusada com a mensagem {string}")
	public void recusada(String mensagem) {
		assertNotNull(excecaoCapturada);
		assertEquals(mensagem, excecaoCapturada.getMessage());
	}

	@Entao("a alteração das configurações é recusada por falta de autorização")
	public void naoAutorizada() {
		assertInstanceOf(NaoAutorizadoExcecao.class, excecaoCapturada);
	}

	@Entao("a configuração atual é de {int} horas a até {int} monitorias")
	public void conferirConfiguracao(int horas, int monitorias) {
		var atual = configuracaoServico.atual().orElseThrow();
		assertEquals(horas, atual.getHorasPorMonitoria());
		assertEquals(monitorias, atual.getMonitoriasComHoras());
	}

	@Entao("a assinatura atual é de {string} com imagem")
	public void comImagem(String nome) {
		var atual = assinaturaServico.atual().orElseThrow();
		assertEquals(nome, atual.getNome());
		assertTrue(atual.getImagem().isPresent());
	}

	@Entao("o cargo da assinatura atual é {string}")
	public void cargo(String cargo) {
		var atual = assinaturaServico.atual().orElseThrow();
		assertEquals(cargo, atual.getCargo());
		assertEquals(cargo, atual.copiar().cargo());
	}

	@Entao("a assinatura atual é de {string} sem imagem")
	public void semImagem(String nome) {
		var atual = assinaturaServico.atual().orElseThrow();
		assertEquals(nome, atual.getNome());
		assertTrue(atual.getImagem().isEmpty());
	}

	@Entao("não há assinatura cadastrada")
	public void semAssinatura() {
		assertTrue(assinaturaServico.atual().isEmpty());
	}

	@Entao("a cópia guardada no certificado continua de {string} com imagem")
	public void copiaIntacta(String nome) {
		var copia = copiaNoCertificado.orElseThrow();
		assertEquals(nome, copia.nome());
		assertTrue(copia.imagem().isPresent());
	}
}
