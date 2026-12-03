package br.com.ajudanois.ajudanois.dominio.comunicacao.conversa;

/**
 * O que quem está logado pode fazer numa conversa: ler (e baixar os anexos), escrever (enviar,
 * responder, editar e excluir as próprias mensagens) e moderar (ocultar mensagens dos outros).
 */
public record AcessoConversa(boolean ler, boolean escrever, boolean moderar) {
	public static final AcessoConversa NENHUM = new AcessoConversa(false, false, false);
}
