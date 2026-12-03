package br.com.ajudanois.ajudanois.dominio.comunicacao.notificacao;

import dev.sauloaraujo.d5.framework.dominio.impl.AgregadoAutorizacoes;

public final class NotificacaoAutorizacoes extends AgregadoAutorizacoes<Notificacao> {
	private final boolean enviarTeste;

	public NotificacaoAutorizacoes(boolean buscar, boolean enviarTeste) {
		// Os e-mails só entram na caixa de saída pelo notificador; ninguém inclui, altera nem exclui.
		super(false, buscar, false, false);
		this.enviarTeste = enviarTeste;
	}

	public boolean getEnviarTeste() {
		return enviarTeste;
	}
}
