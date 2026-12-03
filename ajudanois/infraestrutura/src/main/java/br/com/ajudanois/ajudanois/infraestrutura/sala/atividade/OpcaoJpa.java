package br.com.ajudanois.ajudanois.infraestrutura.sala.atividade;

import br.com.ajudanois.ajudanois.dominio.sala.atividade.Questao;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Opção de uma questão de marcar; a questão é a posição dela na atividade (RN003). */
@Embeddable
public class OpcaoJpa {
	@Column(name = "QUE_INDICE")
	private int questao;

	@Column(name = "OPC_TEXTO")
	@NotNull
	@Size(max = Questao.OPCAO_TAMANHO)
	private String texto;

	@Column(name = "OPC_CORRETA")
	private boolean correta;

	protected OpcaoJpa() {
	}

	public OpcaoJpa(int questao, String texto, boolean correta) {
		this.questao = questao;
		this.texto = texto;
		this.correta = correta;
	}

	public int getQuestao() {
		return questao;
	}

	public String getTexto() {
		return texto;
	}

	public boolean isCorreta() {
		return correta;
	}
}
