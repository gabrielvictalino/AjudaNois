package br.com.ajudanois.ajudanois.dominio.sala.atividade;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Objects;

import org.apache.commons.lang3.Validate;

import br.com.ajudanois.ajudanois.dominio.Email;
import br.com.ajudanois.ajudanois.dominio.evento.IEventoComEmail;

/** Uma atividade foi publicada: os alunos da sala recebem o aviso por e-mail (EX01). */
public record AtividadePublicada(AtividadeIdentificador atividade, String sala, String titulo, LocalDateTime prazo,
		List<Email> destinatarios) implements IEventoComEmail {
	private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("dd/MM/yyyy 'às' HH:mm");

	public AtividadePublicada {
		Objects.requireNonNull(atividade);
		Validate.notBlank(sala);
		Validate.notBlank(titulo);
		Objects.requireNonNull(prazo);
		destinatarios = List.copyOf(destinatarios);
		Validate.isTrue(!destinatarios.isEmpty(), "A atividade precisa de destinatários");
	}

	@Override
	public List<Email> getDestinatarios() {
		return destinatarios;
	}

	@Override
	public String getAssunto() {
		return "Nova atividade em " + sala + ": " + titulo;
	}

	@Override
	public String getTexto() {
		return "Há uma nova atividade na sala " + sala + ".\n\n" + titulo + "\nPrazo: " + FORMATO.format(prazo);
	}

	@Override
	public String getLink() {
		return "/sala/atividade/" + atividade + "/visualizacao";
	}
}
