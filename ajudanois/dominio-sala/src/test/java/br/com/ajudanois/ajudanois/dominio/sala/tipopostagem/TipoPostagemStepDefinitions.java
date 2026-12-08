package br.com.ajudanois.ajudanois.dominio.sala.tipopostagem;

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

import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import org.jspecify.annotations.Nullable;

import br.com.ajudanois.ajudanois.dominio.Autorizacao;
import br.com.ajudanois.ajudanois.dominio.sala.tipopostagem.spi.ITipoPostagemRepositorio;

import dev.sauloaraujo.d5.framework.dominio.AgregadoInexistenteExcecao;
import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;
import dev.sauloaraujo.d5.framework.dominio.spi.NaoAutorizadoExcecao;
import io.cucumber.java.pt.Dado;
import io.cucumber.java.pt.Entao;
import io.cucumber.java.pt.Quando;

public final class TipoPostagemStepDefinitions {
	/** Tipos guardados, por identificador. */
	private final Map<String, TipoPostagem> tipos = new LinkedHashMap<>();
	/** Nomes normalizados dos tipos excluídos, que continuam reservados (RN006). */
	private final Set<String> nomesExcluidos = new HashSet<>();
	private int proximoIdentificador = 1;

	private final ISegurancaServico segurancaServico = mock(ISegurancaServico.class);
	private final ITipoPostagemRepositorio repositorio = mock(ITipoPostagemRepositorio.class);
	private final TipoPostagemServico servico = new TipoPostagemServico(segurancaServico, repositorio);

	private @Nullable TipoPostagem resultadoBusca;
	private @Nullable Long quantidadePostagens;
	private @Nullable RuntimeException excecaoCapturada;

	public TipoPostagemStepDefinitions() {
		when(repositorio.existePorIdentificador(any()))
				.thenAnswer(chamada -> tipos.containsKey(chamada.getArgument(0).toString()));
		when(repositorio.buscarPorIdentificador(any())).thenAnswer(chamada -> {
			TipoPostagemIdentificador identificador = chamada.getArgument(0);
			var tipo = tipos.get(identificador.toString());
			if (tipo == null) {
				throw new AgregadoInexistenteExcecao(
						TipoPostagemServico.IDENTIFICADOR_INEXISTENTE_MODELO.formatted(identificador));
			}
			return tipo;
		});
		when(repositorio.existePorNome(anyString(), any())).thenAnswer(chamada -> {
			String nomeNormalizado = chamada.getArgument(0);
			Optional<TipoPostagemIdentificador> ignorado = chamada.getArgument(1);
			return nomesExcluidos.contains(nomeNormalizado) || tipos.values().stream()
					.anyMatch(tipo -> TipoPostagem.normalizarNome(tipo.getNome()).equals(nomeNormalizado)
							&& !(ignorado.isPresent() && tipo.getIdentificador().equals(ignorado)));
		});
		when(repositorio.existePorCor(any(), any())).thenAnswer(chamada -> {
			Optional<TipoPostagemIdentificador> ignorado = chamada.getArgument(1);
			return tipos.values().stream().anyMatch(tipo -> tipo.getCor().equals(chamada.getArgument(0))
					&& !(ignorado.isPresent() && tipo.getIdentificador().equals(ignorado)));
		});
		when(repositorio.existePorSistema(any())).thenAnswer(chamada -> tipos.values().stream()
				.anyMatch(tipo -> tipo.getSistema().equals(Optional.of(chamada.getArgument(0)))));
		when(repositorio.contarPostagens(any())).thenReturn(0L);
		when(repositorio.incluir(any())).thenAnswer(chamada -> {
			TipoPostagem tipo = chamada.getArgument(0);
			var identificador = new TipoPostagemIdentificador(String.valueOf(proximoIdentificador++));
			var incluido = new TipoPostagem(Optional.of(identificador), tipo.getNome(), tipo.getCor(),
					tipo.getDescricao(), Optional.of(tipo.isAtivo()), tipo.getSistema());
			tipos.put(identificador.toString(), incluido);
			return incluido;
		});
		doAnswer(chamada -> {
			TipoPostagem tipo = chamada.getArgument(0);
			tipos.put(tipo.getIdentificador().orElseThrow().toString(), tipo);
			return null;
		}).when(repositorio).alterar(any());
		doAnswer(chamada -> {
			TipoPostagemIdentificador identificador = chamada.getArgument(0);
			var excluido = tipos.remove(identificador.toString());
			nomesExcluidos.add(TipoPostagem.normalizarNome(excluido.getNome()));
			return null;
		}).when(repositorio).excluir(any());
	}

	private TipoPostagem tipoPorNome(String nome) {
		return tipos.values().stream().filter(tipo -> tipo.getNome().equals(nome)).findFirst().orElseThrow();
	}

	private TipoPostagemIdentificador identificador(String nome) {
		return tipoPorNome(nome).getIdentificador().orElseThrow();
	}

	private static TipoPostagem novo(String nome, String cor) {
		return new TipoPostagem(Optional.empty(), nome, new Cor(cor), Optional.empty(), Optional.empty(),
				Optional.empty());
	}

	private void executar(Runnable acao) {
		try {
			acao.run();
		} catch (RuntimeException excecao) {
			excecaoCapturada = excecao;
		}
	}

	private void definirPapel(Autorizacao papel) {
		when(segurancaServico.possuiAutorizacao(anyString()))
				.thenAnswer(chamada -> papel.name().equals(chamada.getArgument(0)));
	}

	@Dado("que não existe nenhum tipo de postagem cadastrado")
	public void que_nao_existe_nenhum_tipo() {
		tipos.clear();
		nomesExcluidos.clear();
	}

	@Dado("que sou coordenador")
	public void que_sou_coordenador() {
		definirPapel(Autorizacao.COORDENADOR);
	}

	@Dado("que sou professor")
	public void que_sou_professor() {
		definirPapel(Autorizacao.PROFESSOR);
	}

	@Dado("que os tipos do sistema foram criados")
	public void que_os_tipos_do_sistema_foram_criados() {
		servico.criarTiposDoSistema();
	}

	@Quando("os tipos do sistema são criados")
	public void os_tipos_do_sistema_sao_criados() {
		servico.criarTiposDoSistema();
	}

	@Dado("que existe o tipo de postagem {string} com a cor {string}")
	public void que_existe_o_tipo(String nome, String cor) {
		repositorio.incluir(novo(nome, cor));
	}

	@Dado("que o tipo de postagem {string} foi excluído")
	public void que_o_tipo_foi_excluido(String nome) {
		repositorio.excluir(identificador(nome));
	}

	@Dado("que o tipo de postagem {string} foi desativado")
	public void que_o_tipo_foi_desativado(String nome) {
		repositorio.alterar(tipoPorNome(nome).desativar());
	}

	@Quando("eu crio o tipo de postagem {string} com a cor {string}")
	public void eu_crio_o_tipo(String nome, String cor) {
		executar(() -> servico.incluir(novo(nome, cor)));
	}

	@Quando("eu crio um tipo de postagem do sistema {string} com a cor {string}")
	public void eu_crio_um_tipo_do_sistema(String nome, String cor) {
		executar(() -> servico.incluir(new TipoPostagem(Optional.empty(), nome, new Cor(cor), Optional.empty(),
				Optional.empty(), Optional.of(TipoPostagemSistema.AULA))));
	}

	@Quando("eu busco o tipo de postagem {string}")
	public void eu_busco_o_tipo(String nome) {
		executar(() -> resultadoBusca = servico.buscar(identificador(nome)));
	}

	@Quando("eu altero o tipo de postagem {string} para o nome {string} e a cor {string}")
	public void eu_altero_o_tipo(String nome, String novoNome, String cor) {
		var atual = tipoPorNome(nome);
		executar(() -> servico.alterar(new TipoPostagem(atual.getIdentificador(), novoNome, new Cor(cor),
				atual.getDescricao(), Optional.of(atual.isAtivo()), atual.getSistema())));
	}

	@Quando("eu altero o tipo de postagem {string} para inativo")
	public void eu_altero_o_tipo_para_inativo(String nome) {
		var atual = tipoPorNome(nome);
		executar(() -> servico.alterar(new TipoPostagem(atual.getIdentificador(), atual.getNome(), atual.getCor(),
				atual.getDescricao(), Optional.of(false), atual.getSistema())));
	}

	@Quando("eu desativo o tipo de postagem {string}")
	public void eu_desativo_o_tipo(String nome) {
		executar(() -> servico.desativar(identificador(nome)));
	}

	@Quando("eu reativo o tipo de postagem {string}")
	public void eu_reativo_o_tipo(String nome) {
		executar(() -> servico.reativar(identificador(nome)));
	}

	@Quando("eu excluo o tipo de postagem {string}")
	public void eu_excluo_o_tipo(String nome) {
		executar(() -> servico.excluir(identificador(nome)));
	}

	@Quando("eu peço a quantidade de postagens do tipo {string}")
	public void eu_peco_a_quantidade_de_postagens(String nome) {
		executar(() -> quantidadePostagens = servico.contarPostagens(identificador(nome)));
	}

	@Entao("a operação é concluída com sucesso")
	public void a_operacao_e_concluida_com_sucesso() {
		assertNull(excecaoCapturada);
	}

	@Entao("a operação é rejeitada por falta de autorização")
	public void a_operacao_e_rejeitada_por_falta_de_autorizacao() {
		assertInstanceOf(NaoAutorizadoExcecao.class, excecaoCapturada);
	}

	@Entao("a operação é rejeitada com a mensagem {string}")
	public void a_operacao_e_rejeitada_com_a_mensagem(String mensagem) {
		assertNotNull(excecaoCapturada);
		assertEquals(mensagem, excecaoCapturada.getMessage());
	}

	@Entao("existem {int} tipos de postagem")
	public void existem_tipos(int quantidade) {
		assertEquals(quantidade, tipos.size());
	}

	@Entao("o tipo de postagem {string} é do sistema, com a cor {string}")
	public void o_tipo_e_do_sistema(String nome, String cor) {
		var tipo = tipoPorNome(nome);
		assertTrue(tipo.doSistema());
		assertEquals(cor, tipo.getCor().toString());
	}

	@Entao("o tipo de postagem {string} existe, ativo, com a cor {string}")
	public void o_tipo_existe_ativo(String nome, String cor) {
		var tipo = tipoPorNome(nome);
		assertTrue(tipo.isAtivo());
		assertFalse(tipo.doSistema());
		assertEquals(cor, tipo.getCor().toString());
	}

	@Entao("o tipo de postagem {string} está inativo")
	public void o_tipo_esta_inativo(String nome) {
		assertNull(excecaoCapturada);
		assertFalse(tipoPorNome(nome).isAtivo());
	}

	@Entao("o tipo de postagem {string} não existe mais")
	public void o_tipo_nao_existe_mais(String nome) {
		assertTrue(tipos.values().stream().noneMatch(tipo -> tipo.getNome().equals(nome)));
	}

	@Entao("o tipo encontrado tem o nome {string}")
	public void o_tipo_encontrado_tem_o_nome(String nome) {
		assertNull(excecaoCapturada);
		assertNotNull(resultadoBusca);
		assertEquals(nome, resultadoBusca.getNome());
	}

	@Entao("a quantidade de postagens informada é {long}")
	public void a_quantidade_de_postagens_informada(long quantidade) {
		assertEquals(quantidade, quantidadePostagens);
	}

	@Entao("sobre a cor {string} o texto fica {string}")
	public void sobre_a_cor_o_texto_fica(String fundo, String texto) {
		assertEquals(texto, new Cor(fundo).corDoTexto());
	}
}
