package br.com.ajudanois.ajudanois.aplicacao.administrativo.sala;

import java.util.List;

import br.com.ajudanois.ajudanois.dominio.administrativo.materia.MateriaIdentificador;

/** Matéria que pode ser escolhida para a sala, com os professores que a lecionam (RN003, RN004). */
public record MateriaOpcao(MateriaIdentificador identificador, String codigo, String nome,
		List<Pessoa> professores) {
}
