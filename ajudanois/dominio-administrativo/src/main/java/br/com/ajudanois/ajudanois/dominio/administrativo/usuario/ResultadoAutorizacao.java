package br.com.ajudanois.ajudanois.dominio.administrativo.usuario;

import java.util.List;

/** Resposta da autorização em lote (F09, RN002): quais e-mails foram aceitos e quais recusados. */
public record ResultadoAutorizacao(List<String> aceitos, List<EmailRecusado> recusados) {
	public ResultadoAutorizacao {
		aceitos = List.copyOf(aceitos);
		recusados = List.copyOf(recusados);
	}
}
