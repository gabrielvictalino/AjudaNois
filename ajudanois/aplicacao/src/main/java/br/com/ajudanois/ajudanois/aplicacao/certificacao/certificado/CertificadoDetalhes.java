package br.com.ajudanois.ajudanois.aplicacao.certificacao.certificado;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import br.com.ajudanois.ajudanois.dominio.certificacao.certificado.CertificadoAutorizacoes;
import br.com.ajudanois.ajudanois.dominio.certificacao.certificado.EventoCertificado;
import br.com.ajudanois.ajudanois.dominio.certificacao.certificado.PreviaAval;
import br.com.ajudanois.ajudanois.dominio.certificacao.certificado.SituacaoCertificado;

/**
 * Página do certificado. A prévia do aval vem só para quem pode aprovar (RN007) e o histórico, só
 * para o professor da matéria e a coordenação (RN016).
 */
public record CertificadoDetalhes(String identificador, Optional<String> codigo, String monitor, String monitorNome,
		String materia, String semestre, List<String> salas, SituacaoCertificado situacao, Optional<Integer> horas,
		Optional<LocalDate> emitidoEm, Optional<String> assinaturaNome, Optional<String> assinaturaCargo,
		Optional<String> aprovadoPor, Optional<String> observacao, Optional<String> justificativaRecusa, int versao,
		Optional<PreviaAval> previaAval, List<EventoCertificado> historico, CertificadoAutorizacoes autorizacoes) {
}
