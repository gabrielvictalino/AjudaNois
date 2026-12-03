package br.com.ajudanois.ajudanois.dominio.selecao.processoseletivo;

import java.util.List;
import java.util.Objects;

import br.com.ajudanois.ajudanois.dominio.Email;
import br.com.ajudanois.ajudanois.dominio.administrativo.materia.MateriaIdentificador;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.SalaIdentificador;
import br.com.ajudanois.ajudanois.dominio.evento.IEventoDominio;
import br.com.ajudanois.ajudanois.dominio.selecao.historico.Semestre;

/**
 * RN011: o aluno aprovado passa a ser monitor da matéria no semestre do processo. Fica publicado para
 * quem precisar dele, como os certificados (F08).
 */
public record MonitorAprovado(Email aluno, MateriaIdentificador materia, Semestre semestre,
		List<SalaIdentificador> salas) implements IEventoDominio {
	public MonitorAprovado {
		Objects.requireNonNull(aluno);
		Objects.requireNonNull(materia);
		Objects.requireNonNull(semestre);
		salas = List.copyOf(salas);
	}
}
