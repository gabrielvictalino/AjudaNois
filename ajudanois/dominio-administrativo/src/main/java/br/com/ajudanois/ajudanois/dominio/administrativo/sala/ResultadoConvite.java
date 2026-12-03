package br.com.ajudanois.ajudanois.dominio.administrativo.sala;

import java.util.List;

import br.com.ajudanois.ajudanois.dominio.Email;

/** Resultado do convite de vários alunos de uma vez: quem foi convidado e quem não pôde ser. */
public record ResultadoConvite(List<Email> convidados, List<ConviteRecusado> recusados) {
	public ResultadoConvite {
		convidados = List.copyOf(convidados);
		recusados = List.copyOf(recusados);
	}
}
