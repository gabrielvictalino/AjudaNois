package br.com.ajudanois.ajudanois.aplicacao.sala.chamada;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import br.com.ajudanois.ajudanois.aplicacao.administrativo.sala.Pessoa;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.SalaIdentificador;
import br.com.ajudanois.ajudanois.dominio.sala.chamada.ChamadaAutorizacoes;
import br.com.ajudanois.ajudanois.dominio.sala.chamada.ChamadaIdentificador;
import br.com.ajudanois.ajudanois.dominio.sala.chamada.FormaRegistro;
import br.com.ajudanois.ajudanois.dominio.sala.chamada.SituacaoChamada;

/** Página da chamada, com a lista de presentes e ausentes, para quem gerencia (RN011). */
public record ChamadaDetalhes(ChamadaIdentificador identificador, SalaIdentificador sala, String nomeSala,
		String titulo, LocalDate dia, FormaRegistro forma, Optional<Integer> limiteHoras, LocalDateTime prazo,
		Optional<String> codigo, Pessoa abertaPor, LocalDateTime abertaEm, Optional<LocalDateTime> encerradaEm,
		SituacaoChamada situacao, List<AlunoNaChamada> alunos, long presentes, ChamadaAutorizacoes autorizacoes) {
}
