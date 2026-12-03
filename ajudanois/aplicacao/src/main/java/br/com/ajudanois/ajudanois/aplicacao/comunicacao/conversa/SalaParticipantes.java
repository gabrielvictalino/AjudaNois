package br.com.ajudanois.ajudanois.aplicacao.comunicacao.conversa;

import java.util.List;

import br.com.ajudanois.ajudanois.aplicacao.administrativo.sala.Pessoa;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.SalaIdentificador;

/** RN001: os participantes ativos de uma sala, separados em professores, monitores e alunos. */
public record SalaParticipantes(SalaIdentificador sala, String nome, List<Pessoa> professores,
		List<Pessoa> monitores, List<Pessoa> alunos) {
}
