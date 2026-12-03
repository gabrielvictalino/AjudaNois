package br.com.ajudanois.ajudanois.aplicacao.selecao.processoseletivo;

import java.math.BigDecimal;

/** Disciplina aprovada do histórico do candidato (F03). */
public record DisciplinaDetalhe(String codigo, String nome, BigDecimal media) {
}
