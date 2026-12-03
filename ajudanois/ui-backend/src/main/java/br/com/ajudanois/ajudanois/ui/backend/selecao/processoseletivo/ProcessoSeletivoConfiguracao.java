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
import br.com.ajudanois.ajudanois.dominio.selecao.historico.Semestre;
import br.com.ajudanois.ajudanois.dominio.selecao.inscricao.Inscricao;
import br.com.ajudanois.ajudanois.dominio.selecao.inscricao.RespostaFormulario;
import br.com.ajudanois.ajudanois.dominio.selecao.inscricao.SituacaoInscricao;
import br.com.ajudanois.ajudanois.dominio.selecao.inscricao.spi.IInscricaoRepositorio;
import br.com.ajudanois.ajudanois.dominio.selecao.processoseletivo.Formulario;
import br.com.ajudanois.ajudanois.dominio.selecao.processoseletivo.PeriodoInscricao;
import br.com.ajudanois.ajudanois.dominio.selecao.processoseletivo.Pergunta;
import br.com.ajudanois.ajudanois.dominio.selecao.processoseletivo.ProcessoSeletivo;
import br.com.ajudanois.ajudanois.dominio.selecao.processoseletivo.TipoPergunta;
import br.com.ajudanois.ajudanois.dominio.selecao.processoseletivo.spi.IProcessoSeletivoRepositorio;

/**
 * Provisório até a F03: se ainda não há processo nenhum, cadastra o processo "Seleção de monitores ·
 * exemplo", já em avaliação, na sala de exemplo da F04, com duas inscrições (lucas e ana) para a
 * avaliação poder ser testada. Roda quando a aplicação fica pronta, depois da carga das salas.
 */
@Configuration
public class ProcessoSeletivoConfiguracao {
	private static final Email PROFESSORA = new Email("helena@ajudanois.edu");

	private final IProcessoSeletivoRepositorio repositorio;
	private final IProcessoSeletivoAplicacaoRepositorio aplicacaoRepositorio;
	private final IInscricaoRepositorio inscricaoRepositorio;

	public ProcessoSeletivoConfiguracao(IProcessoSeletivoRepositorio repositorio,
			IProcessoSeletivoAplicacaoRepositorio aplicacaoRepositorio, IInscricaoRepositorio inscricaoRepositorio) {
		this.repositorio = repositorio;
		this.aplicacaoRepositorio = aplicacaoRepositorio;
		this.inscricaoRepositorio = inscricaoRepositorio;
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
		inscricaoRepositorio.incluir(new Inscricao(Optional.empty(), identificador, new Email("lucas@aluno.edu"),
				formulario.getVersao(),
				List.of(new RespostaFormulario(1, List.of("Gosto de explicar algoritmos para os colegas.")),
						new RespostaFormulario(2, List.of("Manhã", "Tarde")),
						new RespostaFormulario(3, List.of("Não"))),
				hoje.minusDays(10).atTime(14, 30), SituacaoInscricao.INSCRITA, List.of()));
		inscricaoRepositorio.incluir(new Inscricao(Optional.empty(), identificador, new Email("ana@aluno.edu"),
				formulario.getVersao(),
				List.of(new RespostaFormulario(1, List.of("Quero reforçar o que aprendi e ajudar a turma.")),
						new RespostaFormulario(2, List.of("Noite"))),
				hoje.minusDays(8).atTime(9, 15), SituacaoInscricao.INSCRITA, List.of()));
	}
}
