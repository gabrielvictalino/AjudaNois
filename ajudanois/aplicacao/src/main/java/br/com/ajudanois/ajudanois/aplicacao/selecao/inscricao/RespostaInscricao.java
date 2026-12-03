package br.com.ajudanois.ajudanois.aplicacao.selecao.inscricao;

import java.util.List;

import br.com.ajudanois.ajudanois.dominio.selecao.processoseletivo.TipoPergunta;

/** Resposta do aluno ao lado da pergunta; nas de envio de arquivo, o valor é o nome do PDF (RN011, RN013). */
public record RespostaInscricao(int numero, String enunciado, TipoPergunta tipo, List<String> valores) {
}
