package br.com.ajudanois.ajudanois.dominio.sala.chamada.spi;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import br.com.ajudanois.ajudanois.dominio.Email;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.SalaIdentificador;
import br.com.ajudanois.ajudanois.dominio.sala.chamada.Chamada;
import br.com.ajudanois.ajudanois.dominio.sala.chamada.ChamadaIdentificador;
import br.com.ajudanois.ajudanois.dominio.sala.chamada.CodigoPresenca;
import dev.sauloaraujo.d5.framework.dominio.spi.IAgregadoRepositorio;

public interface IChamadaRepositorio extends IAgregadoRepositorio<ChamadaIdentificador, Chamada> {
	/** RN002: se a sala já tem, no dia, uma chamada que não foi cancelada. */
	boolean existeNaoCanceladaNoDia(SalaIdentificador sala, LocalDate dia);

	/** RN003: o link de presença é único entre todas as chamadas. */
	boolean existeCodigo(CodigoPresenca codigo);

	/** RN004: a chamada do link de presença. */
	Optional<Chamada> buscarPorCodigo(CodigoPresenca codigo);

	/** Chamadas da sala, da mais recente para a mais antiga (RN009 e RN011). */
	List<Chamada> listarPorSala(SalaIdentificador sala);

	/** Chamadas de que o aluno faz parte, em todas as salas (RN009, RN010 e RN012). */
	List<Chamada> listarPorAluno(Email aluno);
}
