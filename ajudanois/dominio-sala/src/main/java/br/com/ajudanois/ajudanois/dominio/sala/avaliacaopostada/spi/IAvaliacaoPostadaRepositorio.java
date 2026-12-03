package br.com.ajudanois.ajudanois.dominio.sala.avaliacaopostada.spi;

import java.util.List;

import br.com.ajudanois.ajudanois.dominio.Email;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.SalaIdentificador;
import br.com.ajudanois.ajudanois.dominio.sala.avaliacaopostada.AvaliacaoPostada;
import br.com.ajudanois.ajudanois.dominio.sala.avaliacaopostada.AvaliacaoPostadaIdentificador;
import dev.sauloaraujo.d5.framework.dominio.spi.IAgregadoRepositorio;

public interface IAvaliacaoPostadaRepositorio
		extends IAgregadoRepositorio<AvaliacaoPostadaIdentificador, AvaliacaoPostada> {
	/** RN004: uma única avaliação postada por sala. */
	boolean existePorSala(SalaIdentificador sala);

	/** A avaliação postada da sala; lança NoSuchElementException se a sala não tem uma. */
	AvaliacaoPostada buscarPorSala(SalaIdentificador sala);

	/** As salas que têm avaliação postada, para a leitura da coordenação (RN009). */
	List<SalaIdentificador> salasComAvaliacao();

	/** RN011: as avaliações postadas que o aluno respondeu. */
	List<AvaliacaoPostada> respondidasPor(Email aluno);
}
