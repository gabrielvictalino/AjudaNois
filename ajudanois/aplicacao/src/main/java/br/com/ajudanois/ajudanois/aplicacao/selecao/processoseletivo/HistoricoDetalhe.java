package br.com.ajudanois.ajudanois.aplicacao.selecao.processoseletivo;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/** Histórico confirmado do candidato, com a média na matéria do processo (RN010, F03). */
public record HistoricoDetalhe(String semestre, LocalDateTime enviadoEm, boolean valeNoSemestre,
		Optional<BigDecimal> mediaNaMateria, List<DisciplinaDetalhe> disciplinas) {
}
