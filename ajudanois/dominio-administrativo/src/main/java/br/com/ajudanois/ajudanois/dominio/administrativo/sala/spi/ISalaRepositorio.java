package br.com.ajudanois.ajudanois.dominio.administrativo.sala.spi;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import br.com.ajudanois.ajudanois.dominio.Email;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.CodigoConvite;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.Sala;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.SalaIdentificador;
import dev.sauloaraujo.d5.framework.dominio.spi.IAgregadoRepositorio;

public interface ISalaRepositorio extends IAgregadoRepositorio<SalaIdentificador, Sala> {
	/** RN006: o código é único entre os códigos atuais e os já substituídos de todas as salas. */
	boolean existeCodigo(CodigoConvite codigo);

	/** RN007: a sala cujo código atual é este. */
	Optional<Sala> buscarPorCodigo(CodigoConvite codigo);

	/** RN007: se o código já foi de alguma sala e foi substituído por um novo. */
	boolean existeCodigoAnterior(CodigoConvite codigo);

	/** RN008: só alunos cadastrados e ativos (F09) podem ser convidados. */
	boolean existeAlunoAtivo(Email email);

	/** RN003: a sala vinculada a um processo seletivo (F02) não muda mais de matéria. */
	boolean vinculadaAProcessoSeletivo(SalaIdentificador identificador);

	/** RN013: processo seletivo (F02) com inscrições abertas ou em avaliação. */
	boolean vinculadaAProcessoSeletivoEmAndamento(SalaIdentificador identificador);

	/** Quantidade de salas cadastradas, em qualquer situação. */
	long contar();

	/** RN012: salas excluídas antes da data, que já podem ser apagadas de vez. */
	List<SalaIdentificador> excluidasAntesDe(LocalDate data);

	/** F09 (RN006): salas em que a pessoa participa como professora, monitora ou aluna. */
	List<Sala> participadasPor(Email pessoa);
}
