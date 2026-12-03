package br.com.ajudanois.ajudanois.aplicacao.selecao.processoseletivo.spi;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Map;

import br.com.ajudanois.ajudanois.aplicacao.selecao.processoseletivo.ProcessoSeletivoConsulta;
import br.com.ajudanois.ajudanois.aplicacao.selecao.processoseletivo.ProcessoSeletivoProjecao;
import br.com.ajudanois.ajudanois.dominio.administrativo.materia.Materia;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.Sala;
import dev.sauloaraujo.d5.framework.aplicacao.spi.IAgregadoAplicacaoRepositorio;

public interface IProcessoSeletivoAplicacaoRepositorio
		extends IAgregadoAplicacaoRepositorio<ProcessoSeletivoProjecao, ProcessoSeletivoConsulta> {
	/** Nome de cada usuário (F09) que já tem nome, pelo e-mail. */
	Map<String, String> nomes(Collection<String> emails);

	/** F03, RN007: processos com inscrições abertas no dia, em ordem de fim das inscrições. */
	List<ProcessoSeletivoProjecao> abertos(LocalDate hoje);

	/** Matérias ativas (F10), em ordem de código, para a escolha da matéria (RN001). */
	List<Materia> materiasAtivas();

	/** Salas ativas (F04), em ordem de nome, para a escolha das salas (RN006). */
	List<Sala> salasAtivas();
}
