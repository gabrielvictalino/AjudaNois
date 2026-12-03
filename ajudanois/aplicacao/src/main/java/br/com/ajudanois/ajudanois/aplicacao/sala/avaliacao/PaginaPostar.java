package br.com.ajudanois.ajudanois.aplicacao.sala.avaliacao;

import java.util.Optional;

/** RN004: se quem está logado pode postar a avaliação na sala e, se não puder, o motivo. */
public record PaginaPostar(String sala, String salaNome, boolean podePostar, Optional<String> motivo) {
}
