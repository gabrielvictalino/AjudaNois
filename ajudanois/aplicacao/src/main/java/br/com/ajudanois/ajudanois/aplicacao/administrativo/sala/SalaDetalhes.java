package br.com.ajudanois.ajudanois.aplicacao.administrativo.sala;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import br.com.ajudanois.ajudanois.dominio.administrativo.materia.MateriaIdentificador;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.SalaAutorizacoes;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.SalaIdentificador;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.SituacaoSala;

/**
 * Página da sala e página de participantes. O máximo de monitores, o código de convite e os
 * convites só vêm para quem gerencia a sala (RN005).
 */
public record SalaDetalhes(SalaIdentificador identificador, String nome, Optional<String> descricao,
		MateriaIdentificador materia, String materiaCodigo, String materiaNome, boolean materiaArquivada,
		boolean materiaBloqueada, List<Pessoa> professores, List<Pessoa> monitores, List<Pessoa> alunos,
		Optional<Integer> maximoMonitores, Optional<String> codigoConvite, List<ConviteDetalhe> convites,
		Pessoa criadaPor, SituacaoSala situacao, Optional<LocalDate> excluidaEm,
		Optional<LocalDate> prazoRestauracao, PapelNaSala papel, SalaAutorizacoes autorizacoes) {
}
