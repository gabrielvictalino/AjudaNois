package br.com.ajudanois.ajudanois.aplicacao.sala.atividade;

import java.time.LocalDateTime;
import java.util.Optional;

import br.com.ajudanois.ajudanois.dominio.sala.atividade.Nota;
import br.com.ajudanois.ajudanois.dominio.sala.entrega.EntregaIdentificador;

/** A entrega do aluno logado, com a nota quando já liberada (RN007 e RN013). */
public record MinhaEntrega(EntregaIdentificador identificador, LocalDateTime entregueEm, boolean atrasada,
		Optional<Nota> nota) {
}
