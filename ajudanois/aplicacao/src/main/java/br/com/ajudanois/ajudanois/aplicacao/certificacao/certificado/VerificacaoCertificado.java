package br.com.ajudanois.ajudanois.aplicacao.certificacao.certificado;

import java.time.LocalDate;
import java.util.Optional;

/**
 * RN015: o resultado da verificação pública. Só o certificado válido mostra os dados; o cancelado e o
 * inexistente dizem apenas o resultado.
 */
public record VerificacaoCertificado(String codigo, Resultado resultado, Optional<String> monitor,
		Optional<String> materia, Optional<String> semestre, Optional<Integer> horas, Optional<LocalDate> emitidoEm) {
	public enum Resultado {
		VALIDO, CANCELADO, INEXISTENTE
	}

	static VerificacaoCertificado sem(String codigo, Resultado resultado) {
		return new VerificacaoCertificado(codigo, resultado, Optional.empty(), Optional.empty(), Optional.empty(),
				Optional.empty(), Optional.empty());
	}
}
