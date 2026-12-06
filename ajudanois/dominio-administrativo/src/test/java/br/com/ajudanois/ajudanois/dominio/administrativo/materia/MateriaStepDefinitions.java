package br.com.ajudanois.ajudanois.dominio.administrativo.materia;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import br.com.ajudanois.ajudanois.dominio.Autorizacao;
import br.com.ajudanois.ajudanois.dominio.Email;
import br.com.ajudanois.ajudanois.dominio.administrativo.materia.spi.IMateriaRepositorio;
import br.com.ajudanois.ajudanois.dominio.evento.IEventoDominio;
import dev.sauloaraujo.d5.framework.dominio.AgregadoInexistenteExcecao;
import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;
import dev.sauloaraujo.d5.framework.dominio.spi.NaoAutorizadoExcecao;
import io.cucumber.java.pt.Dado;
import io.cucumber.java.pt.Entao;
import io.cucumber.java.pt.Quando;

public final class MateriaStepDefinitions {
	/** Matérias guardadas pelo identificador artificial. */
	private final Map<String, Materia> materias = new HashMap<>();
	private final Set<String> professoresAtivos = new HashSet<>();
	private final Set<String> emUso = new HashSet<>();
	/** Identificador da matéria → professor → salas ativas. */
	private final Map<String, Map<String, List<String>>> salasAtivas = new HashMap<>();
	private final ISegurancaServico segurancaServico = mock(ISegurancaServico.class);
	private final IMateriaRepositorio repositorio = mock(IMateriaRepositorio.class);
	private final List<IEventoDominio> eventos = new ArrayList<>();
	private final MateriaServico servico = new MateriaServico(segurancaServico, repositorio, eventos::add);
	private int proximoIdentificador = 1;
	private RuntimeException excecaoCapturada;

	public MateriaStepDefinitions() {
		when(segurancaServico.getUsuario()).thenReturn("coordenacao@ajudanois.edu");
		when(repositorio.existePorIdentificador(any()))
				.thenAnswer(chamada -> materias.containsKey(chamada.getArgument(0).toString()));
		when(repositorio.buscarPorIdentificador(any())).thenAnswer(chamada -> {
			var materia = materias.get(chamada.getArgument(0).toString());
			if (materia == null) {
				throw new AgregadoInexistenteExcecao("inexistente");
			}
			return materia;
		});
		when(repositorio.existePorCodigo(any(), any())).thenAnswer(chamada -> {
			MateriaCodigo codigo = chamada.getArgument(0);
			Optional<MateriaIdentificador> ignorado = chamada.getArgument(1);
			return materias.values().stream().anyMatch(
					materia -> materia.getCodigo().equals(codigo) && !materia.getIdentificador().equals(ignorado));
		});
		when(repositorio.estaEmUso(any())).thenAnswer(chamada -> emUso.contains(chamada.getArgument(0).toString()));
		when(repositorio.existeProfessorAtivo(any()))
				.thenAnswer(chamada -> professoresAtivos.contains(chamada.getArgument(0).toString()));
		when(repositorio.salasAtivasDoProfessor(any(), any())).thenAnswer(chamada -> salasAtivas
				.getOrDefault(chamada.getArgument(0).toString(), Map.of())
				.getOrDefault(chamada.getArgument(1).toString(), List.of()));
		when(repositorio.incluir(any())).thenAnswer(chamada -> {
			Materia materia = chamada.getArgument(0);
			var identificador = new MateriaIdentificador(String.valueOf(proximoIdentificador++));
			var salva = new Materia(Optional.of(identificador), materia.getCodigo(), materia.getNome(),
					materia.getDescricao(), materia.getProfessores(), Optional.of(materia.isArquivada()));
			materias.put(identificador.toString(), salva);
			return salva;
		});
		doAnswer(chamada -> {
			Materia materia = chamada.getArgument(0);
			materias.put(materia.getIdentificador().orElseThrow().toString(), materia);
			return null;
		}).when(repositorio).alterar(any());
		doAnswer(chamada -> {
			materias.remove(chamada.getArgument(0).toString());
			return null;
		}).when(repositorio).excluir(any());
	}

	private Materia porCodigo(String codigo) {
		return materias.values().stream().filter(materia -> materia.getCodigo().toString().equals(codigo))
				.findFirst().orElseThrow();
	}

	private MateriaIdentificador identificadorDe(String codigo) {
		return porCodigo(codigo).getIdentificador().orElseThrow();
	}

	private static Set<Email> emails(String... professores) {
		var conjunto = new HashSet<Email>();
		for (var professor : professores) {
			if (!professor.isBlank()) {
				conjunto.add(new Email(professor));
			}
		}
		return conjunto;
	}

	private void guardar(String codigo, String nome, boolean arquivada, String... professores) {
		var identificador = new MateriaIdentificador(String.valueOf(proximoIdentificador++));
		materias.put(identificador.toString(), new Materia(Optional.of(identificador), new MateriaCodigo(codigo),
				nome, Optional.empty(), emails(professores), Optional.of(arquivada)));
	}

	private void executar(Runnable acao) {
		try {
			acao.run();
		} catch (RuntimeException excecao) {
			excecaoCapturada = excecao;
		}
	}

	private void alterar(String codigo, String novoCodigo, String novoNome, Set<Email> professores) {
		var atual = porCodigo(codigo);
		executar(() -> servico.alterar(new Materia(atual.getIdentificador(), new MateriaCodigo(novoCodigo), novoNome,
				atual.getDescricao(), professores, Optional.of(atual.isArquivada()))));
	}

	@Dado("que não existe nenhuma matéria cadastrada")
	public void que_nao_existe_nenhuma_materia() {
		materias.clear();
	}

	@Dado("que {string} e {string} são professores ativos")
	public void que_sao_professores_ativos(String primeiro, String segundo) {
		professoresAtivos.add(primeiro);
		professoresAtivos.add(segundo);
	}

	@Dado("que sou coordenador")
	public void que_sou_coordenador() {
		when(segurancaServico.possuiAutorizacao(Autorizacao.COORDENADOR.name())).thenReturn(true);
	}

	@Dado("que sou professor")
	public void que_sou_professor() {
		when(segurancaServico.possuiAutorizacao(Autorizacao.COORDENADOR.name())).thenReturn(false);
	}

	@Dado("que existe a matéria {string} {string} com o professor {string}")
	public void que_existe_a_materia(String codigo, String nome, String professor) {
		guardar(codigo, nome, false, professor);
	}

	@Dado("que existe a matéria arquivada {string} {string} com o professor {string}")
	public void que_existe_a_materia_arquivada(String codigo, String nome, String professor) {
		guardar(codigo, nome, true, professor);
	}

	@Dado("que existe a matéria {string} {string} com os professores {string} e {string}")
	public void que_existe_a_materia_com_dois_professores(String codigo, String nome, String primeiro,
			String segundo) {
		guardar(codigo, nome, false, primeiro, segundo);
	}

	@Dado("que a matéria {string} é usada por uma sala")
	public void que_a_materia_e_usada(String codigo) {
		emUso.add(identificadorDe(codigo).toString());
	}

	@Dado("que {string} está na sala ativa {string} da matéria {string}")
	public void que_esta_na_sala_ativa(String professor, String sala, String codigo) {
		salasAtivas.computeIfAbsent(identificadorDe(codigo).toString(), chave -> new HashMap<>())
				.computeIfAbsent(professor, chave -> new ArrayList<>()).add(sala);
	}

	@Quando("eu cadastro a matéria {string} {string} com o professor {string}")
	public void eu_cadastro_a_materia(String codigo, String nome, String professor) {
		executar(() -> servico.incluir(new Materia(Optional.empty(), new MateriaCodigo(codigo), nome,
				Optional.empty(), emails(professor), Optional.empty())));
	}

	@Quando("eu altero o código da matéria {string} para {string}")
	public void eu_altero_o_codigo(String codigo, String novoCodigo) {
		var atual = porCodigo(codigo);
		alterar(codigo, novoCodigo, atual.getNome(), atual.getProfessores());
	}

	@Quando("eu altero o nome da matéria {string} para {string}")
	public void eu_altero_o_nome(String codigo, String novoNome) {
		alterar(codigo, codigo, novoNome, porCodigo(codigo).getProfessores());
	}

	@Quando("eu deixo só o professor {string} na matéria {string}")
	public void eu_deixo_so_o_professor(String professor, String codigo) {
		alterar(codigo, codigo, porCodigo(codigo).getNome(), emails(professor));
	}

	@Quando("eu arquivo a matéria {string}")
	public void eu_arquivo(String codigo) {
		executar(() -> servico.arquivar(identificadorDe(codigo)));
	}

	@Quando("eu desarquivo a matéria {string}")
	public void eu_desarquivo(String codigo) {
		executar(() -> servico.desarquivar(identificadorDe(codigo)));
	}

	@Quando("eu excluo a matéria {string}")
	public void eu_excluo(String codigo) {
		executar(() -> servico.excluir(identificadorDe(codigo)));
	}

	@Entao("a matéria {string} passa a existir ativa")
	public void a_materia_existe_ativa(String codigo) {
		assertNull(excecaoCapturada);
		assertFalse(porCodigo(codigo).isArquivada());
	}

	@Entao("a matéria {string} fica arquivada")
	public void a_materia_fica_arquivada(String codigo) {
		assertNull(excecaoCapturada);
		assertTrue(porCodigo(codigo).isArquivada());
	}

	@Entao("a matéria {string} passa a se chamar {string}")
	public void a_materia_passa_a_se_chamar(String codigo, String nome) {
		assertNull(excecaoCapturada);
		assertEquals(nome, porCodigo(codigo).getNome());
	}

	@Entao("a matéria {string} não existe mais")
	public void a_materia_nao_existe(String codigo) {
		assertNull(excecaoCapturada);
		assertTrue(materias.values().stream().noneMatch(materia -> materia.getCodigo().toString().equals(codigo)));
	}

	@Entao("a ação é recusada por falta de autorização")
	public void recusada_por_autorizacao() {
		assertInstanceOf(NaoAutorizadoExcecao.class, excecaoCapturada);
	}

	@Entao("a ação é recusada com a mensagem {string}")
	public void recusada_com_mensagem(String mensagem) {
		assertNotNull(excecaoCapturada);
		assertEquals(mensagem, excecaoCapturada.getMessage());
	}

	@Entao("é publicado o evento de alteração de professores da matéria {string} adicionando {string} e removendo {string}")
	public void eventoAlteracaoProfessores(String codigo, String adicionados, String removidos) {
		assertNull(excecaoCapturada);
		assertTrue(eventos.stream().anyMatch(evento -> evento instanceof ProfessoresMateriaAlterados alterado
				&& alterado.codigo().toString().equals(codigo)
				&& alterado.adicionados().equals(emails(adicionados))
				&& alterado.removidos().equals(emails(removidos))));
	}
}
