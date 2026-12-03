package br.com.ajudanois.ajudanois.aplicacao.sala.chamada;

import java.time.LocalDate;

import br.com.ajudanois.ajudanois.dominio.sala.chamada.ChamadaIdentificador;
import br.com.ajudanois.ajudanois.dominio.sala.chamada.SituacaoChamada;

/** Uma chamada no painel do aluno, com data, título e se ele esteve presente (RN009). */
public record ChamadaDoAluno(ChamadaIdentificador identificador, LocalDate dia, String titulo,
		SituacaoChamada situacao, boolean presente) {
}
