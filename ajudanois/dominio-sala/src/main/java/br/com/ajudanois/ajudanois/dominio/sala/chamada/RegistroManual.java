package br.com.ajudanois.ajudanois.dominio.sala.chamada;

import java.util.Objects;
import java.util.Optional;
import java.util.function.Supplier;

import org.apache.commons.lang3.Validate;

/** Chamada manual (RN014): sem link, e só quem gerencia a chamada marca as presenças. */
public final class RegistroManual implements IRegistroPresenca {
	public static final String COM_LINK = "A chamada manual não tem link de presença";
	public static final String SOMENTE_MANUAL = "Nesta chamada a presença é marcada pelo monitor ou pelo professor";

	@Override
	public Optional<CodigoPresenca> gerarCodigo(Supplier<CodigoPresenca> gerador) {
		Objects.requireNonNull(gerador);
		return Optional.empty();
	}

	@Override
	public void validarCodigo(Optional<CodigoPresenca> codigo) {
		Validate.isTrue(codigo.isEmpty(), COM_LINK);
	}

	@Override
	public void validarPresencaDoAluno() {
		throw new IllegalStateException(SOMENTE_MANUAL);
	}

	@Override
	public boolean alunoMarcaPresenca() {
		return false;
	}
}
