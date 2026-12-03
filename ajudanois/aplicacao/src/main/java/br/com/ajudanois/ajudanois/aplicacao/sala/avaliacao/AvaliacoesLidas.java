package br.com.ajudanois.ajudanois.aplicacao.sala.avaliacao;

import java.util.List;
import java.util.Optional;

/**
 * Página "Avaliações" (RN009): as avaliações avulsas e as postadas de uma sala, para o professor
 * dela e a coordenação, ou de todas as salas, para a coordenação. Pode postar quando quem lê é
 * professor da sala ativa e ela ainda não tem avaliação postada (RN004).
 */
public record AvaliacoesLidas(Optional<String> sala, Optional<String> salaNome, List<AvaliacaoLida> avulsas,
		List<PostadaResumo> postadas, boolean podePostar) {
}
