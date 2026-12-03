package br.com.ajudanois.ajudanois.dominio.selecao.processoseletivo;

import java.util.List;
import java.util.Objects;

import br.com.ajudanois.ajudanois.dominio.Email;
import br.com.ajudanois.ajudanois.dominio.evento.IEventoComEmail;

/**
 * RN015: ao finalizar, cada candidato recebe o resultado. O serviço publica um evento para os
 * aprovados e outro para quem ficou na lista de espera.
 */
public record ResultadoProcessoSeletivo(ProcessoSeletivoIdentificador processo, String titulo, boolean aprovados,
		List<Email> destinatarios) implements IEventoComEmail {
	public ResultadoProcessoSeletivo {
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
		return "Resultado do processo seletivo: " + titulo;
	}

	@Override
	public String getTexto() {
		return aprovados
				? "Parabéns! Você foi aprovado no processo seletivo \"" + titulo
						+ "\" e já é monitor nas salas em que foi alocado."
				: "O processo seletivo \"" + titulo
						+ "\" foi finalizado. Você não foi aprovado desta vez e ficou na lista de espera.";
	}

	@Override
	public String getLink() {
		return "/selecao/inscricao/pesquisa";
	}
}
