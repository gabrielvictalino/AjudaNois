package br.com.ajudanois.ajudanois.dominio.certificacao.certificado;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import br.com.ajudanois.ajudanois.dominio.certificacao.assinatura.ImagemAssinatura;

/** O que vai escrito no PDF do certificado (RN014), já com os nomes lidos das outras funcionalidades. */
public record ConteudoCertificado(String monitor, String materia, String semestre, List<String> salas, int horas,
		LocalDate emitidoEm, int versao, String assinaturaNome, String assinaturaCargo,
		Optional<ImagemAssinatura> assinaturaImagem, String codigo) {
	public static final String SEM_HORAS = "Sem horas complementares: limite de monitorias atingido";

	public ConteudoCertificado {
		Objects.requireNonNull(monitor);
		Objects.requireNonNull(materia);
		Objects.requireNonNull(semestre);
		salas = List.copyOf(salas);
		Objects.requireNonNull(emitidoEm);
		Objects.requireNonNull(assinaturaNome);
		Objects.requireNonNull(assinaturaCargo);
		Objects.requireNonNull(assinaturaImagem);
		Objects.requireNonNull(codigo);
	}

	/** RN005 e RN014: as horas, ou a indicação de que não há horas. */
	public String textoHoras() {
		return horas > 0 ? horas + " horas complementares" : SEM_HORAS;
	}
}
