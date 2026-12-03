package br.com.ajudanois.ajudanois.dominio.sala.chamada;

import java.util.Optional;
import java.util.function.Supplier;

/**
 * Strategy da forma de registro da chamada (RN003 e RN014): o que muda entre a chamada pelo link e a
 * manual fica nas implementações, sem {@code if} espalhado pela chamada.
 */
public interface IRegistroPresenca {
	/** O link de presença gerado ao abrir a chamada, se a forma tiver link. */
	Optional<CodigoPresenca> gerarCodigo(Supplier<CodigoPresenca> gerador);

	/** Confere se o link guardado combina com a forma: só a chamada pelo link tem link. */
	void validarCodigo(Optional<CodigoPresenca> codigo);

	/** Confere se o próprio aluno pode marcar a presença dele nesta forma de registro. */
	void validarPresencaDoAluno();

	/** Se o botão "Estou presente" aparece para o aluno. */
	boolean alunoMarcaPresenca();
}
