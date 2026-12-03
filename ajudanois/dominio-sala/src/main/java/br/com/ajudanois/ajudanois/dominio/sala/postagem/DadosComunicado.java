package br.com.ajudanois.ajudanois.dominio.sala.postagem;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

import org.apache.commons.lang3.Validate;

import br.com.ajudanois.ajudanois.dominio.Email;
import dev.sauloaraujo.d5.framework.dominio.IObjetoValor;

/**
 * Dados do comunicado (RN005, RN006 e RN010). Sem destinatários escolhidos, o comunicado é para a
 * sala toda. Cada aluno lê o comunicado uma vez.
 */
public record DadosComunicado(Set<Email> destinatarios, boolean urgente, boolean fixado,
		List<LeituraComunicado> leituras) implements IObjetoValor {
	public static final String LEITURA_REPETIDA = "Cada aluno marca o comunicado como lido uma vez";
	public static final String LEITOR_NAO_DESTINATARIO = "Só os destinatários leem o comunicado";

	public DadosComunicado {
		destinatarios = Set.copyOf(Objects.requireNonNull(destinatarios));
		leituras = List.copyOf(Objects.requireNonNull(leituras));
		var leitores = new HashSet<Email>();
		for (var leitura : leituras) {
			Validate.isTrue(leitores.add(leitura.leitor()), LEITURA_REPETIDA);
			Validate.isTrue(destinatarios.isEmpty() || destinatarios.contains(leitura.leitor()),
					LEITOR_NAO_DESTINATARIO);
		}
	}

	public boolean paraSalaToda() {
		return destinatarios.isEmpty();
	}

	boolean destinadoA(Email aluno) {
		return paraSalaToda() || destinatarios.contains(aluno);
	}

	boolean lidoPor(Email aluno) {
		return leituras.stream().anyMatch(leitura -> leitura.leitor().equals(aluno));
	}

	DadosComunicado comFixado(boolean novoFixado) {
		return new DadosComunicado(destinatarios, urgente, novoFixado, leituras);
	}

	DadosComunicado semLeituras() {
		return new DadosComunicado(destinatarios, urgente, fixado, List.of());
	}

	DadosComunicado lidoPor(Email aluno, LocalDateTime momento) {
		var novas = new ArrayList<>(leituras);
		novas.add(new LeituraComunicado(aluno, momento));
		return new DadosComunicado(destinatarios, urgente, fixado, novas);
	}
}
