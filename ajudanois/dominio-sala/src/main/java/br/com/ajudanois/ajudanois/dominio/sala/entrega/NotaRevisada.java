package br.com.ajudanois.ajudanois.dominio.sala.entrega;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;

import org.apache.commons.lang3.Validate;

import br.com.ajudanois.ajudanois.dominio.Email;
import br.com.ajudanois.ajudanois.dominio.evento.IEventoComEmail;

/** A revisão da correção mudou a nota: o aluno recebe o aviso por e-mail (RN008 e EX01). */
public record NotaRevisada(EntregaIdentificador entrega, Email aluno, String sala, String atividade,
		BigDecimal notaAnterior, BigDecimal notaNova) implements IEventoComEmail {
	public NotaRevisada {
		Objects.requireNonNull(entrega);
		Objects.requireNonNull(aluno);
		Validate.notBlank(sala);
		Validate.notBlank(atividade);
		Objects.requireNonNull(notaAnterior);
		Objects.requireNonNull(notaNova);
	}

	private static String formatar(BigDecimal nota) {
		return nota.setScale(2).toPlainString().replace('.', ',');
	}

	@Override
	public List<Email> getDestinatarios() {
		return List.of(aluno);
	}

	@Override
	public String getAssunto() {
		return "Sua nota foi revisada: " + atividade;
	}

	@Override
	public String getTexto() {
		return "A correção da atividade " + atividade + ", da sala " + sala + ", foi revisada.\n\nNota anterior: "
				+ formatar(notaAnterior) + "\nNota nova: " + formatar(notaNova);
	}

	@Override
	public String getLink() {
		return "/sala/entrega/" + entrega + "/visualizacao";
	}
}
