package br.com.ajudanois.ajudanois.dominio.sala.atividade.spi;

import java.util.List;

import br.com.ajudanois.ajudanois.dominio.Email;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.SalaIdentificador;
import br.com.ajudanois.ajudanois.dominio.sala.atividade.Atividade;
import br.com.ajudanois.ajudanois.dominio.sala.atividade.AtividadeIdentificador;
import dev.sauloaraujo.d5.framework.dominio.spi.IAgregadoRepositorio;

public interface IAtividadeRepositorio extends IAgregadoRepositorio<AtividadeIdentificador, Atividade> {
	/** RN009 e RN011: se algum aluno já entregou a atividade. */
	boolean possuiEntrega(AtividadeIdentificador atividade);

	/** RN017: se há entrega feita depois do prazo atual da atividade. */
	boolean possuiEntregaAtrasada(AtividadeIdentificador atividade);

	/** RN004: se o aluno já entregou a atividade. */
	boolean possuiEntregaDe(AtividadeIdentificador atividade, Email aluno);

	/** Atividades da sala, da de prazo mais recente para a mais antiga (RN012 e RN014). */
	List<Atividade> listarPorSala(SalaIdentificador sala);
}
