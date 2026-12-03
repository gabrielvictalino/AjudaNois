package br.com.ajudanois.ajudanois.aplicacao.selecao.processoseletivo;

import java.util.List;
import java.util.Objects;

import br.com.ajudanois.ajudanois.dominio.administrativo.materia.MateriaIdentificador;

/** Matéria que pode receber um processo, com as salas que quem está logado pode escolher (RN001, RN006). */
public record MateriaComSalas(MateriaIdentificador identificador, String codigo, String nome,
		List<SalaDoProcesso> salas) {
	public MateriaComSalas {
		Objects.requireNonNull(identificador);
		Objects.requireNonNull(codigo);
		Objects.requireNonNull(nome);
		salas = List.copyOf(salas);
	}
}
