package br.com.ajudanois.ajudanois.ui.backend.seguranca;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.function.Supplier;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

import br.com.ajudanois.ajudanois.dominio.Autorizacao;
import br.com.ajudanois.ajudanois.dominio.Email;
import br.com.ajudanois.ajudanois.dominio.administrativo.materia.MateriaIdentificador;
import br.com.ajudanois.ajudanois.dominio.administrativo.materia.spi.IMateriaRepositorio;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.SalaIdentificador;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.SalaServico;
import br.com.ajudanois.ajudanois.dominio.administrativo.usuario.UsuarioServico;
import br.com.ajudanois.ajudanois.dominio.administrativo.usuario.spi.IUsuarioRepositorio;
import br.com.ajudanois.ajudanois.dominio.certificacao.certificado.CertificadoServico;
import br.com.ajudanois.ajudanois.dominio.sala.atividade.AtividadeServico;
import br.com.ajudanois.ajudanois.dominio.sala.atividade.Questao;
import br.com.ajudanois.ajudanois.dominio.sala.atividade.RegraAtraso;
import br.com.ajudanois.ajudanois.dominio.sala.atividade.TipoQuestao;
import br.com.ajudanois.ajudanois.dominio.sala.avaliacaopostada.AvaliacaoPostadaServico;
import br.com.ajudanois.ajudanois.dominio.sala.chamada.ChamadaServico;
import br.com.ajudanois.ajudanois.dominio.sala.chamada.FormaRegistro;
import br.com.ajudanois.ajudanois.dominio.selecao.historico.Semestre;
import br.com.ajudanois.ajudanois.dominio.selecao.inscricao.Inscricao;
import br.com.ajudanois.ajudanois.dominio.selecao.inscricao.RespostaFormulario;
import br.com.ajudanois.ajudanois.dominio.selecao.inscricao.SituacaoInscricao;
import br.com.ajudanois.ajudanois.dominio.selecao.inscricao.spi.IHorasMonitoria;
import br.com.ajudanois.ajudanois.dominio.selecao.inscricao.spi.IInscricaoRepositorio;
import br.com.ajudanois.ajudanois.dominio.selecao.processoseletivo.Formulario;
import br.com.ajudanois.ajudanois.dominio.selecao.processoseletivo.PeriodoInscricao;
import br.com.ajudanois.ajudanois.dominio.selecao.processoseletivo.Pergunta;
import br.com.ajudanois.ajudanois.dominio.selecao.processoseletivo.ProcessoSeletivo;
import br.com.ajudanois.ajudanois.dominio.selecao.processoseletivo.ProcessoSeletivoServico;
import br.com.ajudanois.ajudanois.dominio.selecao.processoseletivo.TipoPergunta;
import br.com.ajudanois.ajudanois.dominio.selecao.processoseletivo.spi.IProcessoSeletivoRepositorio;

/**
 * Dados de teste, criados uma vez ao subir o backend com o banco vazio, para cada funcionalidade já
 * ter algo para testar: o monitor monitor@email.com, uma sala de Fundamentos de programação com o
 * aluno e o monitor, o processo seletivo finalizado que tornou ele monitor, um processo de
 * Algoritmos com inscrições abertas, uma atividade, uma chamada aberta, uma avaliação do monitor e
 * o certificado aguardando aval. Cada ação é feita como a pessoa que a faria no site, pelas regras
 * do domínio; só o processo finalizado é gravado direto, porque o período de inscrições dele já
 * passou. Desliga com {@code AJUDANOIS_DADOS_TESTE=false}.
 */
@Configuration
public class DadosTesteConfiguracao {
	private static final Logger LOG = LoggerFactory.getLogger(DadosTesteConfiguracao.class);

	public static final Email MONITOR = new Email("monitor@email.com");
	public static final String MATRICULA_MONITOR = "2024200051";
	private static final String FUNDAMENTOS_CODIGO = "00004";
	private static final String ALGORITMOS_CODIGO = "00008";

	private static final Email COORDENADOR = UsuarioServico.COORDENADOR_INICIAL;
	private static final Email PROFESSOR = UsuarioServico.PROFESSOR_INICIAL;
	private static final Email ALUNO = UsuarioServico.ALUNO_INICIAL;

	/** Roda depois dos usuários, matérias e tipos de postagem iniciais. */
	@Bean
	@Order(Ordered.LOWEST_PRECEDENCE)
	ApplicationRunner cadastrarDadosTeste(@Value("${AJUDANOIS_DADOS_TESTE:true}") boolean ligado,
			IUsuarioRepositorio usuarioRepositorio, IMateriaRepositorio materias, UsuarioServico usuarios, SalaServico salas,
			IProcessoSeletivoRepositorio processos, IInscricaoRepositorio inscricoes, IHorasMonitoria horas,
			ProcessoSeletivoServico processoServico, AtividadeServico atividades, ChamadaServico chamadas,
			AvaliacaoPostadaServico avaliacoes, CertificadoServico certificados) {
		return argumentos -> {
			if (!ligado || usuarioRepositorio.existePorIdentificador(MONITOR)) {
				return;
			}
			try {
				usuarios.cadastrarUsuarioTeste(MONITOR, Autorizacao.ALUNO, "Monitor", Optional.of(MATRICULA_MONITOR));
				var hoje = LocalDate.now();
				var fundamentos = materia(materias, FUNDAMENTOS_CODIGO);
				var algoritmos = materia(materias, ALGORITMOS_CODIGO);
				var semestre = Semestre.de(hoje);

				// F04: o professor cria as salas, e o aluno e o monitor entram pelo código.
				var salaFundamentos = como(PROFESSOR, Autorizacao.PROFESSOR,
						() -> salas.criar("Fundamentos de programação · Turma A", fundamentos,
								Optional.of("Sala de teste, com aluno, monitor e atividades."), Set.of(), 2));
				var idFundamentos = salaFundamentos.getIdentificador().orElseThrow();
				var codigo = salaFundamentos.getCodigoConvite().toString();
				como(ALUNO, Autorizacao.ALUNO, () -> salas.entrar(codigo));
				como(MONITOR, Autorizacao.ALUNO, () -> salas.entrar(codigo));
				var idAlgoritmos = como(PROFESSOR, Autorizacao.PROFESSOR,
						() -> salas.criar("Algoritmos e estrutura de dados · Turma A", algoritmos,
								Optional.of("Sala de teste do processo seletivo com inscrições abertas."), Set.of(), 2))
						.getIdentificador().orElseThrow();

				// F02: processo finalizado, em que o monitor foi aprovado e alocado na sala.
				var formulario = Formulario.vazio().salvar(List.of(
						new Pergunta("Por que você quer ser monitor?", TipoPergunta.TEXTO_LONGO, true, List.of())));
				var finalizado = processos.incluir(new ProcessoSeletivo(Optional.empty(),
						"Monitoria de Fundamentos de programação", fundamentos, semestre, 1,
						new PeriodoInscricao(hoje.minusDays(40), hoje.minusDays(20)), List.of(idFundamentos),
						Optional.empty(), Optional.of("Processo de teste já finalizado."), formulario, PROFESSOR, false,
						true));
				inscricoes.incluir(new Inscricao(Optional.empty(), finalizado.getIdentificador().orElseThrow(), MONITOR, 1,
						List.of(new RespostaFormulario(1, List.of("Gosto de ensinar programação."))),
						hoje.minusDays(30).atTime(10, 0), SituacaoInscricao.APROVADA, List.of(idFundamentos),
						horas.vigentes()));
				salas.alocarMonitor(idFundamentos, MONITOR);

				// F02 e F03: processo com inscrições abertas, para o aluno se inscrever.
				como(PROFESSOR, Autorizacao.PROFESSOR, () -> {
					var aberto = processoServico.criar("Monitoria de Algoritmos e estrutura de dados", algoritmos,
							semestre, 2, new PeriodoInscricao(hoje, hoje.plusDays(30)), List.of(idAlgoritmos),
							Optional.empty(), Optional.of("Processo de teste com inscrições abertas."));
					processoServico.salvarFormulario(aberto.getIdentificador().orElseThrow(), List.of(
							new Pergunta("Por que você quer ser monitor?", TipoPergunta.TEXTO_LONGO, true, List.of()),
							new Pergunta("Qual turno você prefere?", TipoPergunta.MULTIPLA_ESCOLHA, true,
									List.of("Manhã", "Tarde", "Noite"))));
					return aberto;
				});

				// F05: atividade publicada pelo professor.
				tentar("atividade", () -> como(PROFESSOR, Autorizacao.PROFESSOR,
						() -> atividades.publicar(idFundamentos, "Lista 1: variáveis e condicionais",
								Optional.of("Responda as duas questões."), LocalDateTime.now().plusDays(7).withNano(0),
								List.of(new Questao("Quanto vale 7 % 3 em Java?", TipoQuestao.MULTIPLA_ESCOLHA,
										new BigDecimal("5"), List.of("0", "1", "2"), Set.of(1)),
										new Questao("Explique a diferença entre if e switch.", TipoQuestao.TEXTO_LONGO,
												new BigDecimal("5"), List.of(), Set.of())),
								RegraAtraso.naoAceita())));
				// F11: chamada aberta pelo monitor.
				tentar("chamada", () -> como(MONITOR, Autorizacao.ALUNO, () -> chamadas.abrir(idFundamentos,
						"Monitoria de hoje", FormaRegistro.PELO_LINK, Optional.empty(), Optional.empty())));
				// F13: avaliação do monitor postada pelo professor.
				tentar("avaliação", () -> como(PROFESSOR, Autorizacao.PROFESSOR, () -> avaliacoes.postar(idFundamentos,
						"Avalie a monitoria", hoje.plusDays(7), Optional.of("Dê de 1 a 5 estrelas ao monitor."))));
				// F08: certificado do monitor gerado antes do fim do semestre.
				tentar("certificado", () -> como(COORDENADOR, Autorizacao.COORDENADOR, certificados::gerarAgora));
				LOG.info("Dados de teste cadastrados: monitor@email.com, salas, processos seletivos e atividades.");
			} catch (RuntimeException falha) {
				LOG.error("Dados de teste incompletos: {}", falha.getMessage(), falha);
			}
		};
	}

	/**
	 * A matéria inicial pelo código. O identificador da matéria é o número dela no banco, então as
	 * matérias são percorridas até achar o código.
	 */
	private static MateriaIdentificador materia(IMateriaRepositorio materias, String codigo) {
		for (var numero = 1; numero <= 1000; numero++) {
			var identificador = new MateriaIdentificador(String.valueOf(numero));
			if (materias.existePorIdentificador(identificador)
					&& materias.buscarPorIdentificador(identificador).getCodigo().toString().equals(codigo)) {
				return identificador;
			}
		}
		throw new IllegalStateException("Matéria inicial " + codigo + " não encontrada");
	}

	/** Uma parte opcional dos dados de teste que falhar não impede o resto nem o backend de subir. */
	private static void tentar(String parte, Runnable acao) {
		try {
			acao.run();
		} catch (RuntimeException falha) {
			LOG.warn("Dados de teste: não foi possível criar {}: {}", parte, falha.getMessage());
		}
	}

	/** Executa a ação como se a pessoa estivesse logada com o papel informado. */
	private static <T> T como(Email pessoa, Autorizacao papel, Supplier<T> acao) {
		var contexto = SecurityContextHolder.createEmptyContext();
		contexto.setAuthentication(UsernamePasswordAuthenticationToken.authenticated(pessoa.toString(), null,
				List.of(new SimpleGrantedAuthority(papel.name()))));
		SecurityContextHolder.setContext(contexto);
		try {
			return acao.get();
		} finally {
			SecurityContextHolder.clearContext();
		}
	}
}
