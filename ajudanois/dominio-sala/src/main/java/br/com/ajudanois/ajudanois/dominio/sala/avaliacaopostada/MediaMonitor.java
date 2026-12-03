package br.com.ajudanois.ajudanois.dominio.sala.avaliacaopostada;

import java.util.Objects;
import java.util.OptionalDouble;

import br.com.ajudanois.ajudanois.dominio.Email;
import dev.sauloaraujo.d5.framework.dominio.IObjetoValor;

/** RN007: média das estrelas de um monitor e quantas respostas entraram nela. */
public record MediaMonitor(Email monitor, OptionalDouble media, long respostas) implements IObjetoValor {
	public MediaMonitor {
		Objects.requireNonNull(monitor);
		Objects.requireNonNull(media);
	}
}
