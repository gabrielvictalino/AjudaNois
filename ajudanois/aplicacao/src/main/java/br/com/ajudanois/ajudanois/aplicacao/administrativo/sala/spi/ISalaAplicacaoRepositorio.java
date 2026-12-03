package br.com.ajudanois.ajudanois.aplicacao.administrativo.sala.spi;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Map;

import br.com.ajudanois.ajudanois.aplicacao.administrativo.sala.ConvitePendente;
import br.com.ajudanois.ajudanois.aplicacao.administrativo.sala.SalaConsulta;
import br.com.ajudanois.ajudanois.aplicacao.administrativo.sala.SalaProjecao;
import br.com.ajudanois.ajudanois.dominio.administrativo.materia.Materia;
import dev.sauloaraujo.d5.framework.aplicacao.spi.IAgregadoAplicacaoRepositorio;

public interface ISalaAplicacaoRepositorio extends IAgregadoAplicacaoRepositorio<SalaProjecao, SalaConsulta> {
	/** Nome de cada usuário (F09) que já tem nome, pelo e-mail. */
	Map<String, String> nomes(Collection<String> emails);

	/** Convites ainda pendentes do aluno nas salas ativas, enviados a partir da data. */
	List<ConvitePendente> convitesPendentes(String aluno, LocalDate enviadosDesde);

	/** Matérias ativas (F10), em ordem de código, para a escolha da matéria da sala (RN003). */
	List<Materia> materiasAtivas();
}
