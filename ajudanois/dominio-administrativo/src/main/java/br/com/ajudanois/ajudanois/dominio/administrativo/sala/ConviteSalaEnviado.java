package br.com.ajudanois.ajudanois.dominio.administrativo.sala;

import java.util.List;
import java.util.Objects;

import br.com.ajudanois.ajudanois.dominio.Email;
import br.com.ajudanois.ajudanois.dominio.evento.IEventoComEmail;

/** RN008: o convite para entrar na sala vai por e-mail para cada aluno convidado. */
public record ConviteSalaEnviado(String sala, List<Email> alunos) implements IEventoComEmail {
	public ConviteSalaEnviado {
		Objects.requireNonNull(sala);
		alunos = List.copyOf(alunos);
	}

	@Override
	public List<Email> getDestinatarios() {
		return alunos;
	}

	@Override
	public String getAssunto() {
		return "Convite para a sala " + sala;
	}

	@Override
	public String getTexto() {
		return "Você foi convidado para a sala " + sala + " no AjudaNois. Aceite ou recuse o convite em Minhas salas.";
	}

	@Override
	public String getLink() {
		return "/administrativo/sala/pesquisa";
	}
}
