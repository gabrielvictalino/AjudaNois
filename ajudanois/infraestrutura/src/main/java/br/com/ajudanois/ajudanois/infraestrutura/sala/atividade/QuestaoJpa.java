package br.com.ajudanois.ajudanois.infraestrutura.sala.atividade;

import java.math.BigDecimal;

import br.com.ajudanois.ajudanois.dominio.sala.atividade.Questao;
import br.com.ajudanois.ajudanois.dominio.sala.atividade.TipoQuestao;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Embeddable
public class QuestaoJpa {
	@Column(name = "QUE_ENUNCIADO")
	@NotNull
	@Size(max = Questao.ENUNCIADO_TAMANHO)
	private String enunciado;

	@Enumerated(EnumType.STRING)
	@Column(name = "QUE_TIPO")
	@NotNull
	private TipoQuestao tipo;

	@Column(name = "QUE_PONTOS", precision = 6, scale = 2)
	@NotNull
	private BigDecimal pontos;

	protected QuestaoJpa() {
	}

	public QuestaoJpa(String enunciado, TipoQuestao tipo, BigDecimal pontos) {
		this.enunciado = enunciado;
		this.tipo = tipo;
		this.pontos = pontos;
	}

	public String getEnunciado() {
		return enunciado;
	}

	public TipoQuestao getTipo() {
		return tipo;
	}

	public BigDecimal getPontos() {
		return pontos;
	}
}
