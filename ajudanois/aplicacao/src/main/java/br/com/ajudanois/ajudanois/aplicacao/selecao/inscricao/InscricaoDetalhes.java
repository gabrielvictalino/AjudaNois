package br.com.ajudanois.ajudanois.aplicacao.selecao.inscricao;

import java.time.LocalDateTime;
import java.util.List;

import br.com.ajudanois.ajudanois.dominio.selecao.inscricao.InscricaoAutorizacoes;
import br.com.ajudanois.ajudanois.dominio.selecao.inscricao.InscricaoIdentificador;
import br.com.ajudanois.ajudanois.dominio.selecao.processoseletivo.ProcessoSeletivoIdentificador;
import br.com.ajudanois.ajudanois.dominio.selecao.processoseletivo.SituacaoProcesso;

/**
 * Página "Minha inscrição" (RN013): situação, respostas, salas em que foi alocado e se ainda pode ser
 * cancelada (RN014).
 */
public record InscricaoDetalhes(InscricaoIdentificador identificador, ProcessoSeletivoIdentificador processo,
		String processoTitulo, String materiaCodigo, String materiaNome, String semestre,
		SituacaoProcesso processoSituacao, LocalDateTime inscritaEm, SituacaoParaAluno situacao, int versaoFormulario,
		List<RespostaInscricao> respostas, List<String> salas, boolean cancelavel, InscricaoAutorizacoes autorizacoes) {
}
