package br.com.ajudanois.ajudanois.aplicacao.sala.atividade;

import java.time.LocalDateTime;
import java.util.Optional;

import br.com.ajudanois.ajudanois.aplicacao.administrativo.sala.Pessoa;
import br.com.ajudanois.ajudanois.dominio.sala.atividade.Nota;
import br.com.ajudanois.ajudanois.dominio.sala.entrega.EntregaIdentificador;
import br.com.ajudanois.ajudanois.dominio.sala.entrega.SituacaoEntrega;

/** Linha do acompanhamento: a situação de cada aluno da sala na atividade (RN010 e RN012). */
public record AlunoNaAtividade(Pessoa aluno, SituacaoEntrega situacao, boolean atrasada,
		Optional<EntregaIdentificador> entrega, Optional<LocalDateTime> entregueEm, Optional<Nota> nota,
		boolean naSala) {
}
