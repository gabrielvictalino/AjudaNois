package br.com.ajudanois.ajudanois.infraestrutura.selecao.processoseletivo;

import br.com.ajudanois.ajudanois.dominio.selecao.processoseletivo.Pergunta;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Opção de uma pergunta de marcar, ligada à pergunta pelo número dela (a partir de 1). */
@Embeddable
public class OpcaoJpa {
	@Column(name = "PSE_OPC_PERGUNTA")
	private int pergunta;

	@Column(name = "PSE_OPC_TX")
	@NotNull
	@Size(max = Pergunta.OPCAO_TAMANHO)
	private String texto;

	protected OpcaoJpa() {
	}

	public OpcaoJpa(int pergunta, String texto) {
		this.pergunta = pergunta;
		this.texto = texto;
	}

	public int getPergunta() {
		return pergunta;
	}

	public String getTexto() {
		return texto;
	}
}
