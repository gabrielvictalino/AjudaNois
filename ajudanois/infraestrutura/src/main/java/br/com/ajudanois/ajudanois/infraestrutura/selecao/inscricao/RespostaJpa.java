package br.com.ajudanois.ajudanois.infraestrutura.selecao.inscricao;

import br.com.ajudanois.ajudanois.dominio.selecao.inscricao.RespostaFormulario;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Um valor da resposta (texto, opção marcada ou nome do arquivo) à pergunta de número dado. */
@Embeddable
public class RespostaJpa {
	@Column(name = "INS_RES_PERGUNTA")
	private int pergunta;

	@Column(name = "INS_RES_VALOR")
	@NotNull
	@Size(max = RespostaFormulario.VALOR_TAMANHO)
	private String valor;

	protected RespostaJpa() {
	}

	public RespostaJpa(int pergunta, String valor) {
		this.pergunta = pergunta;
		this.valor = valor;
	}

	public int getPergunta() {
		return pergunta;
	}

	public String getValor() {
		return valor;
	}
}
