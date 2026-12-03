package br.com.ajudanois.ajudanois.aplicacao.sala.chamada;

import java.util.Optional;

import br.com.ajudanois.ajudanois.dominio.administrativo.sala.SalaIdentificador;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.SituacaoSala;
import br.com.ajudanois.ajudanois.dominio.sala.chamada.ChamadaIdentificador;

/**
 * Dados da página de abertura: a sala, se ela aceita chamadas (RN001 e RN012) e a chamada de hoje,
 * se já houver uma (RN002).
 */
public record AberturaChamada(SalaIdentificador sala, String nomeSala, SituacaoSala situacaoSala, boolean gerencia,
		Optional<ChamadaIdentificador> chamadaDeHoje) {
}
