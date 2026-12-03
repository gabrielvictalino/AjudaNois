package br.com.ajudanois.ajudanois.ui.backend.selecao.processoseletivo;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.event.EventListener;

import br.com.ajudanois.ajudanois.aplicacao.selecao.processoseletivo.spi.IProcessoSeletivoAplicacaoRepositorio;
import br.com.ajudanois.ajudanois.dominio.Email;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.SalaServico;
import br.com.ajudanois.ajudanois.dominio.selecao.historico.Semestre;
import br.com.ajudanois.ajudanois.dominio.selecao.inscricao.Inscricao;
import br.com.ajudanois.ajudanois.dominio.selecao.inscricao.RespostaFormulario;
import br.com.ajudanois.ajudanois.dominio.selecao.inscricao.spi.IInscricaoRepositorio;
import br.com.ajudanois.ajudanois.dominio.selecao.processoseletivo.Formulario;
import br.com.ajudanois.ajudanois.dominio.selecao.processoseletivo.PeriodoInscricao;
import br.com.ajudanois.ajudanois.dominio.selecao.processoseletivo.Pergunta;
import br.com.ajudanois.ajudanois.dominio.selecao.processoseletivo.ProcessoSeletivo;
import br.com.ajudanois.ajudanois.dominio.selecao.processoseletivo.TipoPergunta;
import br.com.ajudanois.ajudanois.dominio.selecao.processoseletivo.spi.IProcessoSeletivoRepositorio;

/**
 * Dados de exemplo: se ainda não há processo nenhum, cadastra o processo "Seleção de monitores ·
 * exemplo", já em avaliação, na sala de exemplo da F04, com duas inscrições (lucas e ana) para a
 * avaliação poder ser testada e o bruno já aprovado e alocado como monitor da sala, como faz a
 * aprovação (RN012). É ele o monitor que a F12 e a F13 usam. As inscrições são criadas pela fábrica da
 * F03, que confere as respostas com o formulário; os requisitos do aluno (histórico, período de
 * inscrição) não são conferidos, porque o processo já nasce em avaliação e os alunos de teste não têm
 * histórico enviado. Roda quando a aplicação fica pronta, depois da carga das salas.
 */
@Configuration
public class ProcessoSeletivoConfiguracao {
	private static final Email PROFESSORA = new Email("helena@ajudanois.edu");

	private final IProcessoSeletivoRepositorio repositorio;
	private final IProcessoSeletivoAplicacaoRepositorio aplicacaoRepositorio;
	private final IInscricaoRepositorio inscricaoRepositorio;
	private final SalaServico salaServico;

	public ProcessoSeletivoConfiguracao(IProcessoSeletivoRepositorio repositorio,
			IProcessoSeletivoAplicacaoRepositorio aplicacaoRepositorio, IInscricaoRepositorio inscricaoRepositorio,
			SalaServico salaServico) {
		this.repositorio = repositorio;
		this.aplicacaoRepositorio = aplicacaoRepositorio;
		this.inscricaoRepositorio = inscricaoRepositorio;
		this.salaServico = salaServico;
	}

	@EventListener(ApplicationReadyEvent.class)
	public void carregarProcessos() {
		if (repositorio.contar() > 0) {
			return;
		}
		var sala = aplicacaoRepositorio.salasAtivas().stream()
				.filter(candidata -> candidata.getNome().equals("Algoritmos · Turma A")).findFirst();
		if (sala.isEmpty()) {
			return;
		}
		var hoje = LocalDate.now();
		var formulario = Formulario.vazio().salvar(List.of(
				new Pergunta("Por que você quer ser monitor?", TipoPergunta.TEXTO_LONGO, true, List.of()),
				new Pergunta("Em quais turnos você pode atender?", TipoPergunta.CAIXAS_SELECAO, true,
						List.of("Manhã", "Tarde", "Noite")),
				new Pergunta("Já foi monitor antes?", TipoPergunta.MULTIPLA_ESCOLHA, false, List.of("Sim", "Não"))));
		var processo = repositorio.incluir(new ProcessoSeletivo(Optional.empty(), "Seleção de monitores · exemplo",
				sala.get().getMateria(), Semestre.de(hoje), 2, new PeriodoInscricao(hoje.minusDays(20), hoje.minusDays(2)),
				List.of(sala.get().getIdentificador().orElseThrow()), Optional.of(new BigDecimal("7.0")),
				Optional.of("Processo de exemplo para testar a avaliação dos candidatos"), formulario, PROFESSORA, false,
				false));
		var identificador = processo.getIdentificador().orElseThrow();
		// As respostas passam pela mesma conferência da inscrição real (F03, RN010).
		inscricaoRepositorio.incluir(Inscricao.nova(identificador, new Email("lucas@aluno.edu"), formulario,
				List.of(new RespostaFormulario(1, List.of("Gosto de explicar algoritmos para os colegas.")),
						new RespostaFormulario(2, List.of("Manhã", "Tarde")),
						new RespostaFormulario(3, List.of("Não"))),
				List.of(), hoje.minusDays(10).atTime(14, 30)));
		inscricaoRepositorio.incluir(Inscricao.nova(identificador, new Email("ana@aluno.edu"), formulario,
				List.of(new RespostaFormulario(1, List.of("Quero reforçar o que aprendi e ajudar a turma.")),
						new RespostaFormulario(2, List.of("Noite"))),
				List.of(), hoje.minusDays(8).atTime(9, 15)));
		var salaExemplo = sala.get().getIdentificador().orElseThrow();
		var bruno = Inscricao.nova(identificador, new Email("bruno@aluno.edu"), formulario,
				List.of(new RespostaFormulario(1, List.of("Já ajudo a turma nas listas de exercícios.")),
						new RespostaFormulario(2, List.of("Tarde"))),
				List.of(), hoje.minusDays(12).atTime(10, 0)).aprovar(List.of(salaExemplo));
		inscricaoRepositorio.incluir(bruno);
		salaServico.alocarMonitor(salaExemplo, bruno.getAluno());
	}
}
