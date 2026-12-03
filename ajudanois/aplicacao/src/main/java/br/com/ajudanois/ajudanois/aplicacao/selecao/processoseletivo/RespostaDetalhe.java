package br.com.ajudanois.ajudanois.aplicacao.selecao.processoseletivo;

import java.util.List;

import br.com.ajudanois.ajudanois.dominio.selecao.processoseletivo.TipoPergunta;

/** Resposta do candidato ao lado da pergunta (RN010). */
public record RespostaDetalhe(int numero, String enunciado, TipoPergunta tipo, List<String> valores) {
}
