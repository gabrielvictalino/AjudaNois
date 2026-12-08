package br.com.ajudanois.ajudanois.dominio.certificacao.certificado;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import org.jspecify.annotations.Nullable;

import br.com.ajudanois.ajudanois.dominio.Autorizacao;
import br.com.ajudanois.ajudanois.dominio.Email;
import br.com.ajudanois.ajudanois.dominio.administrativo.materia.Materia;
import br.com.ajudanois.ajudanois.dominio.administrativo.materia.MateriaCodigo;
import br.com.ajudanois.ajudanois.dominio.administrativo.materia.MateriaIdentificador;
import br.com.ajudanois.ajudanois.dominio.administrativo.materia.spi.IMateriaRepositorio;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.SalaIdentificador;
import br.com.ajudanois.ajudanois.dominio.certificacao.assinatura.Assinatura;
import br.com.ajudanois.ajudanois.dominio.certificacao.assinatura.spi.IAssinaturaRepositorio;
import br.com.ajudanois.ajudanois.dominio.certificacao.certificado.spi.ICertificadoRepositorio;
import br.com.ajudanois.ajudanois.dominio.certificacao.certificado.spi.IMonitorias;
import br.com.ajudanois.ajudanois.dominio.certificacao.configuracaohoras.ConfiguracaoHoras;
import br.com.ajudanois.ajudanois.dominio.certificacao.configuracaohoras.spi.IConfiguracaoHorasRepositorio;
import br.com.ajudanois.ajudanois.dominio.evento.IEventoComEmail;
import br.com.ajudanois.ajudanois.dominio.evento.IPublicadorEventos;
import br.com.ajudanois.ajudanois.dominio.selecao.historico.Semestre;
import dev.sauloaraujo.d5.framework.dominio.AgregadoInexistenteExcecao;
import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;
import dev.sauloaraujo.d5.framework.dominio.spi.NaoAutorizadoExcecao;
import io.cucumber.java.pt.Dado;
import io.cucumber.java.pt.Entao;
import io.cucumber.java.pt.Quando;

public final class CertificadoStepDefinitions {
	private static final LocalDateTime GERADO_EM = LocalDateTime.of(2025, 12, 31, 23, 0);

	/** Matérias guardadas, por nome. */
	private final Map<String, Materia> materias = new LinkedHashMap<>();
	/** Certificados guardados, por identificador. */
	private final Map<String, Certificado> certificados = new LinkedHashMap<>();
	private final List<Monitoria> aprovacoes = new ArrayList<>();
	private final List<IEventoComEmail> emails = new ArrayList<>();
	private int proximoIdentificador = 1;
	private Optional<ConfiguracaoHoras> configuracao = Optional.empty();
	private Optional<Assinatura> assinatura = Optional.empty();

	private final ISegurancaServico segurancaServico = mock(ISegurancaServico.class);
	private final ICertificadoRepositorio repositorio = mock(ICertificadoRepositorio.class);
	private final IMonitorias monitorias = mock(IMonitorias.class);
	private final IAssinaturaRepositorio assinaturaRepositorio = mock(IAssinaturaRepositorio.class);
	private final IConfiguracaoHorasRepositorio configuracaoRepositorio = mock(IConfiguracaoHorasRepositorio.class);
	private final IMateriaRepositorio materiaRepositorio = mock(IMateriaRepositorio.class);
	private final IPublicadorEventos publicador = mock(IPublicadorEventos.class);
	private final CertificadoServico servico = new CertificadoServico(segurancaServico, repositorio, monitorias,
			assinaturaRepositorio, configuracaoRepositorio, materiaRepositorio, publicador);

	private @Nullable RuntimeException excecaoCapturada;

	public CertificadoStepDefinitions() {
		when(materiaRepositorio.existePorIdentificador(any())).thenAnswer(
				chamada -> materias.values().stream().anyMatch(m -> m.getIdentificador().orElseThrow()
						.equals(chamada.getArgument(0))));
		when(materiaRepositorio.buscarPorIdentificador(any())).thenAnswer(chamada -> materias.values().stream()
				.filter(m -> m.getIdentificador().orElseThrow().equals(chamada.getArgument(0))).findFirst()
				.orElseThrow());
		when(configuracaoRepositorio.atual()).thenAnswer(chamada -> configuracao);
		when(assinaturaRepositorio.atual()).thenAnswer(chamada -> assinatura);
		when(monitorias.doSemestre(any())).thenAnswer(chamada -> aprovacoes.stream()
				.filter(monitoria -> monitoria.semestre().equals(chamada.getArgument(0))).toList());
		when(monitorias.ehMonitor(any()))
				.thenAnswer(chamada -> aprovacoes.stream().anyMatch(m -> m.aluno().equals(chamada.getArgument(0))));

		when(repositorio.existePorIdentificador(any()))
				.thenAnswer(chamada -> certificados.containsKey(chamada.getArgument(0).toString()));
		when(repositorio.buscarPorIdentificador(any())).thenAnswer(chamada -> {
			CertificadoIdentificador identificador = chamada.getArgument(0);
			var certificado = certificados.get(identificador.toString());
			if (certificado == null) {
				throw new AgregadoInexistenteExcecao(
						CertificadoServico.IDENTIFICADOR_INEXISTENTE_MODELO.formatted(identificador));
			}
			return certificado;
		});
		when(repositorio.existePara(any(), any(), any())).thenAnswer(chamada -> certificados.values().stream()
				.anyMatch(c -> c.getMonitor().equals(chamada.getArgument(0))
						&& c.getMateria().equals(chamada.getArgument(1))
						&& c.getSemestre().equals(chamada.getArgument(2))));
		when(repositorio.existeAtivo(any(), any(), any())).thenAnswer(chamada -> certificados.values().stream()
				.anyMatch(c -> c.getMonitor().equals(chamada.getArgument(0))
						&& c.getMateria().equals(chamada.getArgument(1))
						&& c.getSemestre().equals(chamada.getArgument(2))
						&& (c.getSituacao() == SituacaoCertificado.AGUARDANDO_AVAL
								|| c.getSituacao() == SituacaoCertificado.DISPONIVEL)));
		when(repositorio.contarComHoras(any())).thenAnswer(chamada -> (int) certificados.values().stream()
				.filter(c -> c.getMonitor().equals(chamada.getArgument(0)) && c.ocupaVagaComHoras()).count());
		when(repositorio.somarHoras(any())).thenAnswer(chamada -> certificados.values().stream()
				.filter(c -> c.getMonitor().equals(chamada.getArgument(0)) && c.valido())
				.mapToInt(c -> c.getHoras().orElse(0)).sum());
		when(repositorio.contarCodigosDoAno(anyInt())).thenAnswer(chamada -> certificados.values().stream()
				.filter(c -> c.getCodigo().map(Object::toString)
						.filter(codigo -> codigo.startsWith("AN-" + chamada.getArgument(0) + "-")).isPresent())
				.count());
		when(repositorio.buscarPorCodigo(any())).thenAnswer(chamada -> certificados.values().stream()
				.filter(c -> c.getCodigo().filter(chamada.getArgument(0)::equals).isPresent()).findFirst());
		when(repositorio.existePorMonitor(any())).thenAnswer(
				chamada -> certificados.values().stream().anyMatch(c -> c.getMonitor().equals(chamada.getArgument(0))));
		when(repositorio.incluir(any())).thenAnswer(chamada -> guardar(chamada.getArgument(0)));
		doAnswer(chamada -> {
			Certificado certificado = chamada.getArgument(0);
			certificados.put(certificado.getIdentificador().orElseThrow().toString(), certificado);
			return null;
		}).when(repositorio).alterar(any());
		doAnswer(chamada -> {
			if (chamada.getArgument(0) instanceof IEventoComEmail email) {
				emails.add(email);
			}
			return null;
		}).when(publicador).publicar(any());
	}

	private Certificado guardar(Certificado certificado) {
		var identificador = new CertificadoIdentificador(String.valueOf(proximoIdentificador++));
		var guardado = new Certificado(Optional.of(identificador), certificado.getCodigo(), certificado.getMonitor(),
				certificado.getMateria(), certificado.getSemestre(), certificado.getSalas(),
				certificado.getHorasNaInscricao(), certificado.getSituacao(),
				certificado.getHoras(), certificado.getEmitidoEm(), certificado.getAssinatura(),
				certificado.getAprovadoPor(), certificado.getObservacao(), certificado.getJustificativaRecusa(),
				certificado.getVersao(), certificado.getHistorico());
		certificados.put(identificador.toString(), guardado);
		return guardado;
	}

	private MateriaIdentificador materia(String nome) {
		return materias.get(nome).getIdentificador().orElseThrow();
	}

	/** O aluno se inscreveu com a configuração de horas que vale neste ponto do cenário. */
	private Monitoria monitoria(String aluno, String materia, String semestre) {
		return new Monitoria(new Email(aluno), materia(materia), Semestre.ler(semestre),
				List.of(new SalaIdentificador(materia(materia) + "0")),
				configuracao.map(ConfiguracaoHoras::getHorasPorMonitoria));
	}

	/** A versão mais recente do certificado do aluno na matéria. */
	private Certificado certificado(String aluno, String materia) {
		return versoes(aluno, materia).getLast();
	}

	private List<Certificado> versoes(String aluno, String materia) {
		return certificados.values().stream()
				.filter(c -> c.getMonitor().equals(new Email(aluno)) && c.getMateria().equals(materia(materia)))
				.sorted(Comparator.comparing(Certificado::getVersao)).toList();
	}

	private CertificadoIdentificador identificador(String aluno, String materia) {
		return certificado(aluno, materia).getIdentificador().orElseThrow();
	}

	private void executar(Runnable acao) {
		excecaoCapturada = null;
		try {
			acao.run();
		} catch (RuntimeException excecao) {
			excecaoCapturada = excecao;
		}
	}

	private void logar(String usuario, Autorizacao papel) {
		when(segurancaServico.getUsuario()).thenReturn(usuario);
		when(segurancaServico.possuiAutorizacao(anyString()))
				.thenAnswer(chamada -> papel.name().equals(chamada.getArgument(0)));
	}

	@Dado("que a matéria {string} é lecionada por {string}")
	public void materiaLecionada(String nome, String professor) {
		var identificador = new MateriaIdentificador(String.valueOf(materias.size() + 1));
		materias.put(nome, new Materia(Optional.of(identificador), new MateriaCodigo("0000" + (materias.size() + 1)),
				nome, Optional.empty(), Set.of(new Email(professor)), Optional.of(false)));
	}

	@Dado("que a configuração dá {int} horas por monitoria a até {int} monitorias")
	public void configurar(int horas, int monitorias) {
		configuracao = Optional.of(new ConfiguracaoHoras(Optional.empty(), horas, monitorias));
	}

	@Quando("a configuração passa a dar {int} horas por monitoria")
	public void alterarConfiguracao(int horas) {
		configuracao = Optional
				.of(new ConfiguracaoHoras(Optional.empty(), horas, configuracao.orElseThrow().getMonitoriasComHoras()));
	}

	@Dado("que a assinatura dos certificados é de {string}")
	public void assinar(String nome) {
		assinatura = Optional.of(new Assinatura(Optional.empty(), nome, Optional.empty()));
	}

	@Dado("que a assinatura dos certificados foi excluída")
	public void excluirAssinatura() {
		assinatura = Optional.empty();
	}

	@Dado("que {string} foi aprovado em {string} no semestre {string}")
	public void aprovado(String aluno, String materia, String semestre) {
		aprovacoes.add(monitoria(aluno, materia, semestre));
	}

	@Dado("que {string} foi aprovado em {string} no semestre atual")
	public void aprovadoNoSemestreAtual(String aluno, String materia) {
		aprovado(aluno, materia, Semestre.de(LocalDate.now()).toString());
	}

	@Dado("que {string} tem um certificado aguardando aval em {string} no semestre {string}")
	public void aguardando(String aluno, String materia, String semestre) {
		guardar(Certificado.gerar(monitoria(aluno, materia, semestre), GERADO_EM, EventoCertificado.SISTEMA));
	}

	@Dado("que {string} tem um certificado disponível com {int} horas em {string} no semestre {string}")
	public void disponivel(String aluno, int horas, String materia, String semestre) {
		var gerado = Certificado.gerar(monitoria(aluno, materia, semestre), GERADO_EM, EventoCertificado.SISTEMA);
		var numero = certificados.values().stream().filter(c -> c.getCodigo().isPresent()).count() + 1;
		guardar(gerado.aprovar(CodigoCertificado.de(2026, numero), horas, assinatura.orElseThrow().copiar(),
				new Email("coordenacao@ajudanois.edu"), Optional.empty(), GERADO_EM.plusDays(5)));
	}

	@Dado("que sou da coordenação")
	public void souCoordenacao() {
		logar("coordenacao@ajudanois.edu", Autorizacao.COORDENADOR);
	}

	@Dado("que sou o professor {string}")
	public void souProfessor(String email) {
		logar(email, Autorizacao.PROFESSOR);
	}

	@Dado("que sou o aluno {string}")
	public void souAluno(String email) {
		logar(email, Autorizacao.ALUNO);
	}

	@Quando("eu gero agora os certificados do semestre atual")
	public void gerarAgora() {
		executar(servico::gerarAgora);
	}

	@Quando("o sistema roda a geração automática em {string}")
	public void gerarAutomaticamente(String dia) {
		executar(() -> servico.gerarAutomaticamente(LocalDate.parse(dia)));
	}

	@Quando("eu aprovo o certificado de {string} em {string} com a observação {string}")
	public void aprovar(String aluno, String materia, String observacao) {
		executar(() -> servico.aprovar(identificador(aluno, materia), Optional.of(observacao)));
	}

	@Quando("eu recuso o certificado de {string} em {string} com a justificativa {string}")
	public void recusar(String aluno, String materia, String justificativa) {
		executar(() -> servico.recusar(identificador(aluno, materia), justificativa));
	}

	@Quando("eu reabro o certificado de {string} em {string}")
	public void reabrir(String aluno, String materia) {
		executar(() -> servico.reabrir(identificador(aluno, materia)));
	}

	@Quando("eu reemito o certificado de {string} em {string}")
	public void reemitir(String aluno, String materia) {
		executar(() -> servico.reemitir(identificador(aluno, materia)));
	}

	@Quando("eu cancelo o certificado de {string} em {string}")
	public void cancelar(String aluno, String materia) {
		executar(() -> servico.cancelar(identificador(aluno, materia)));
	}

	@Entao("a ação no certificado é concluída")
	public void concluida() {
		assertNull(excecaoCapturada, () -> "Exceção inesperada: " + excecaoCapturada);
	}

	@Entao("a ação no certificado é recusada com a mensagem {string}")
	public void recusadaComMensagem(String mensagem) {
		assertNotNull(excecaoCapturada);
		assertEquals(mensagem, excecaoCapturada.getMessage());
	}

	@Entao("a ação no certificado é recusada por falta de autorização")
	public void naoAutorizada() {
		assertInstanceOf(NaoAutorizadoExcecao.class, excecaoCapturada);
	}

	@Entao("o certificado de {string} em {string} está {string} na versão {int}")
	public void situacao(String aluno, String materia, String situacao, int versao) {
		var certificado = certificado(aluno, materia);
		assertEquals(SituacaoCertificado.valueOf(situacao), certificado.getSituacao());
		assertEquals(versao, certificado.getVersao());
	}

	@Entao("a versão {int} do certificado de {string} em {string} está {string}")
	public void situacaoDaVersao(int versao, String aluno, String materia, String situacao) {
		var certificado = versoes(aluno, materia).stream().filter(c -> c.getVersao() == versao).findFirst()
				.orElseThrow();
		assertEquals(SituacaoCertificado.valueOf(situacao), certificado.getSituacao());
	}

	@Entao("o histórico do certificado de {string} em {string} é {string}")
	public void historico(String aluno, String materia, String tipos) {
		assertEquals(tipos, certificado(aluno, materia).getHistorico().stream().map(e -> e.tipo().name())
				.collect(Collectors.joining(", ")));
	}

	@Entao("o último responsável no histórico do certificado de {string} em {string} é {string}")
	public void ultimoResponsavel(String aluno, String materia, String responsavel) {
		assertEquals(responsavel, certificado(aluno, materia).getHistorico().getLast().responsavel());
	}

	@Entao("{string} tem {int} certificado(s)")
	public void quantidade(String aluno, int quantidade) {
		assertEquals(quantidade,
				certificados.values().stream().filter(c -> c.getMonitor().equals(new Email(aluno))).count());
	}

	@Entao("a prévia do aval do certificado de {string} em {string} é de {int} horas, com {int} de {int} monitorias usadas")
	public void previa(String aluno, String materia, int horas, int usadas, int limite) {
		assertEquals(new PreviaAval(horas, usadas, limite), servico.previaAval(identificador(aluno, materia)));
	}

	@Entao("o certificado de {string} em {string} tem {int} horas, o código número {int} do ano e a assinatura de {string}")
	public void emissao(String aluno, String materia, int horas, int numero, String assinante) {
		var certificado = certificado(aluno, materia);
		assertEquals(Optional.of(horas), certificado.getHoras());
		assertEquals(CodigoCertificado.de(LocalDate.now().getYear(), numero), certificado.getCodigo().orElseThrow());
		assertEquals(assinante, certificado.getAssinatura().orElseThrow().nome());
		assertEquals(Optional.of(LocalDate.now()), certificado.getEmitidoEm());
	}

	@Entao("o certificado de {string} em {string} tem {int} horas")
	public void horas(String aluno, String materia, int horas) {
		assertEquals(Optional.of(horas), certificado(aluno, materia).getHoras());
	}

	@Entao("o certificado de {string} em {string} foi aprovado por {string}")
	public void aprovadoPor(String aluno, String materia, String responsavel) {
		assertEquals(Optional.of(new Email(responsavel)), certificado(aluno, materia).getAprovadoPor());
	}

	@Entao("{string} é avisado por e-mail com o assunto {string}")
	public void avisado(String aluno, String assunto) {
		assertTrue(emails.stream().anyMatch(
				e -> e.getAssunto().equals(assunto) && e.getDestinatarios().equals(List.of(new Email(aluno)))));
	}

	@Entao("{string} usou {int} monitoria(s) com horas")
	public void usadas(String aluno, int quantidade) {
		assertEquals(quantidade, repositorio.contarComHoras(new Email(aluno)));
	}

	@Entao("o certificado de {string} em {string} não pode ser baixado")
	public void naoBaixa(String aluno, String materia) {
		assertFalse(servico.criarAutorizacoes(Optional.of(versoes(aluno, materia).getFirst().getIdentificador()
				.orElseThrow())).getBaixar());
	}

	@Entao("eu vejo e baixo o certificado de {string} em {string}, sem o histórico")
	public void vejoEBaixo(String aluno, String materia) {
		var autorizacoes = servico.criarAutorizacoes(Optional.of(identificador(aluno, materia)));
		assertTrue(autorizacoes.getBuscar());
		assertTrue(autorizacoes.getBaixar());
		assertFalse(autorizacoes.getVerHistorico());
		assertFalse(autorizacoes.getAprovar());
		assertFalse(autorizacoes.getReemitir());
	}

	@Entao("eu vejo o certificado de {string} em {string} e o histórico, sem dar o aval")
	public void acompanho(String aluno, String materia) {
		var autorizacoes = servico.criarAutorizacoes(Optional.of(identificador(aluno, materia)));
		assertTrue(autorizacoes.getBuscar());
		assertTrue(autorizacoes.getVerHistorico());
		assertFalse(autorizacoes.getAprovar());
		assertFalse(autorizacoes.getRecusar());
		assertFalse(autorizacoes.getReabrir());
	}

	@Entao("eu não vejo o certificado de {string} em {string}")
	public void naoVejo(String aluno, String materia) {
		assertFalse(servico.criarAutorizacoes(Optional.of(identificador(aluno, materia))).getBuscar());
	}

	@Entao("o meu resumo é de {int} de {int} monitorias com horas e {int} horas no total")
	public void resumo(int usadas, int limite, int total) {
		assertEquals(new ResumoHoras(usadas, limite, total), servico.resumo());
	}

	@Entao("eu não tenho a página de certificados")
	public void semPagina() {
		var autorizacoes = servico.criarAutorizacoes(Optional.empty());
		assertFalse(autorizacoes.getBuscar());
		assertFalse(autorizacoes.getGerar());
	}

	@Entao("o código do certificado de {string} em {string} é válido")
	public void valido(String aluno, String materia) {
		var codigo = certificado(aluno, materia).getCodigo().orElseThrow();
		assertTrue(servico.verificar(new CodigoCertificado(codigo.toString().toLowerCase())).orElseThrow().valido());
	}

	@Entao("o código do certificado de {string} em {string} aparece como cancelado")
	public void cancelado(String aluno, String materia) {
		var codigo = versoes(aluno, materia).getFirst().getCodigo().orElseThrow();
		var verificado = servico.verificar(codigo).orElseThrow();
		assertFalse(verificado.valido());
		assertEquals(SituacaoCertificado.CANCELADO, verificado.getSituacao());
	}

	@Entao("o código {string} não existe")
	public void inexistente(String codigo) {
		assertTrue(servico.verificar(new CodigoCertificado(codigo)).isEmpty());
	}
}
