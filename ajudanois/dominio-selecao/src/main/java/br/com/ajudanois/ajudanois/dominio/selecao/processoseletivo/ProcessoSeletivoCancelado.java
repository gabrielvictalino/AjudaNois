package br.com.ajudanois.ajudanois.dominio.selecao.processoseletivo;

import java.util.List;
import java.util.Objects;

import br.com.ajudanois.ajudanois.dominio.Email;
import br.com.ajudanois.ajudanois.dominio.evento.IEventoComEmail;

/** RN005: os candidatos do processo cancelado são avisados por e-mail (EX01). */
public record ProcessoSeletivoCancelado(ProcessoSeletivoIdentificador processo, String titulo,
		List<Email> destinatarios) implements IEventoComEmail {
	public ProcessoSeletivoCancelado {
		Objects.requireNonNull(processo);
		Objects.requireNonNull(titulo);
		destinatarios = List.copyOf(destinatarios);
	}

	@Override
	public List<Email> getDestinatarios() {
		return destinatarios;
	}

	@Override
	public String getAssunto() {
		return "Processo seletivo cancelado: " + titulo;
	}

	@Override
	public String getTexto() {
		return "O processo seletivo \"" + titulo + "\", em que você se inscreveu, foi cancelado pelo professor.";
	}

	@Override
	public String getLink() {
		return "/selecao/inscricao/pesquisa";
	}
}
