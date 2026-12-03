package br.com.ajudanois.ajudanois.dominio.sala.entrega.spi;

import java.util.List;
import java.util.Optional;

import br.com.ajudanois.ajudanois.dominio.Email;
import br.com.ajudanois.ajudanois.dominio.sala.atividade.AtividadeIdentificador;
import br.com.ajudanois.ajudanois.dominio.sala.entrega.Entrega;
import br.com.ajudanois.ajudanois.dominio.sala.entrega.EntregaIdentificador;
import dev.sauloaraujo.d5.framework.dominio.spi.IAgregadoRepositorio;

public interface IEntregaRepositorio extends IAgregadoRepositorio<EntregaIdentificador, Entrega> {
	/** RN004: a entrega única do aluno na atividade, se houver. */
	Optional<Entrega> buscarPorAtividadeEAluno(AtividadeIdentificador atividade, Email aluno);

	/** Entregas da atividade, na ordem em que chegaram (RN012). */
	List<Entrega> listarPorAtividade(AtividadeIdentificador atividade);
}
