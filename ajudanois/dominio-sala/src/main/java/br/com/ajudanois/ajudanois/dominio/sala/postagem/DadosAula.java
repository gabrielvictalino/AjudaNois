package br.com.ajudanois.ajudanois.dominio.sala.postagem;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Objects;

import dev.sauloaraujo.d5.framework.dominio.IObjetoValor;

/**
 * Dados da aula (RN004): a aula acontece fora do sistema, que guarda só a data, o horário de início
 * e o link externo.
 */
public record DadosAula(LocalDate data, LocalTime horarioInicio, Link linkExterno) implements IObjetoValor {
	public DadosAula {
		Objects.requireNonNull(data, Postagem.FALTAM_CAMPOS + "data");
		Objects.requireNonNull(horarioInicio, Postagem.FALTAM_CAMPOS + "horário de início");
		Objects.requireNonNull(linkExterno, Postagem.FALTAM_CAMPOS + "link da aula");
	}

	/** O momento em que a aula começa. Não é getter, para não entrar no JSON do agregado. */
	public LocalDateTime inicio() {
		return data.atTime(horarioInicio);
	}
}
