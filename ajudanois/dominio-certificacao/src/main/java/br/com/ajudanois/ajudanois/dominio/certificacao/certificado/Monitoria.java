package br.com.ajudanois.ajudanois.dominio.certificacao.certificado;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

import org.apache.commons.lang3.Validate;

import br.com.ajudanois.ajudanois.dominio.Email;
import br.com.ajudanois.ajudanois.dominio.administrativo.materia.MateriaIdentificador;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.SalaIdentificador;
import br.com.ajudanois.ajudanois.dominio.selecao.historico.Semestre;

/**
 * Uma monitoria concluída (RN006): o aluno aprovado num processo seletivo (F02) da matéria e do
 * semestre, com as salas em que foi alocado e as horas que a monitoria valia na inscrição dele (RN004).
 */
public record Monitoria(Email aluno, MateriaIdentificador materia, Semestre semestre,
		List<SalaIdentificador> salas, Optional<Integer> horasNaInscricao) {
	public static final String SEM_SALAS = "A monitoria tem pelo menos uma sala";

	public Monitoria {
		Objects.requireNonNull(aluno);
		Objects.requireNonNull(materia);
		Objects.requireNonNull(semestre);
		Objects.requireNonNull(horasNaInscricao);
		salas = List.copyOf(salas);
		Validate.isTrue(!salas.isEmpty(), SEM_SALAS);
	}
}
