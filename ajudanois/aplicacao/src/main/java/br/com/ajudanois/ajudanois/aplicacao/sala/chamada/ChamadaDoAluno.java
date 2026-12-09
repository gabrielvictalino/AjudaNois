package br.com.ajudanois.ajudanois.aplicacao.sala.chamada;

import java.time.LocalDate;
import java.util.Optional;

import br.com.ajudanois.ajudanois.dominio.sala.chamada.ChamadaIdentificador;
import br.com.ajudanois.ajudanois.dominio.sala.chamada.SituacaoChamada;

/**
 * Uma chamada no painel do aluno, com data, título e se ele esteve presente (RN009). O código do link
 * vem só quando ele ainda pode marcar presença, para o botão "Estou presente" da aba Presença.
 */
public record ChamadaDoAluno(ChamadaIdentificador identificador, LocalDate dia, String titulo,
		SituacaoChamada situacao, boolean presente, Optional<String> codigo) {
}
