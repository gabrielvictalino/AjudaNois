package br.com.ajudanois.ajudanois.aplicacao.comunicacao.mensagem;

import java.time.LocalDateTime;

/** Uma leitura de uma mensagem da conversa (RN009). */
public record LeituraProjecao(Long mensagem, String leitor, LocalDateTime lidaEm) {
}
