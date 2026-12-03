package br.com.ajudanois.ajudanois.infraestrutura.sala.entrega;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

/** Opção marcada numa questão de marcar; a questão é a posição dela na atividade. */
@Embeddable
public class MarcadaJpa {
	@Column(name = "RES_INDICE")
	private int questao;

	@Column(name = "MAR_OPCAO")
	private int opcao;

	protected MarcadaJpa() {
	}

	public MarcadaJpa(int questao, int opcao) {
		this.questao = questao;
		this.opcao = opcao;
	}

	public int getQuestao() {
		return questao;
	}

	public int getOpcao() {
		return opcao;
	}
}
