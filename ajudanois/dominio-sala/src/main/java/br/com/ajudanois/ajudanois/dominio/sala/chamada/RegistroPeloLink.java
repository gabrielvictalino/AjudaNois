package br.com.ajudanois.ajudanois.dominio.sala.chamada;

import java.util.Objects;
import java.util.Optional;
import java.util.function.Supplier;

import org.apache.commons.lang3.Validate;

/** Chamada pelo link (RN003 e RN005): gera o link e o aluno marca a própria presença. */
public final class RegistroPeloLink implements IRegistroPresenca {
	public static final String SEM_LINK = "A chamada pelo link precisa ter o link de presença";

	@Override
	public Optional<CodigoPresenca> gerarCodigo(Supplier<CodigoPresenca> gerador) {
		return Optional.of(Objects.requireNonNull(gerador.get()));
	}

	@Override
	public void validarCodigo(Optional<CodigoPresenca> codigo) {
		Validate.isTrue(codigo.isPresent(), SEM_LINK);
	}

	@Override
	public void validarPresencaDoAluno() {
		// O aluno marca a própria presença pelo link.
	}

	@Override
	public boolean alunoMarcaPresenca() {
		return true;
	}
}
