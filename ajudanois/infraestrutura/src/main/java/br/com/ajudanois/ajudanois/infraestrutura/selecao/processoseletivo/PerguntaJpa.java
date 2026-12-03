package br.com.ajudanois.ajudanois.infraestrutura.selecao.processoseletivo;

import br.com.ajudanois.ajudanois.dominio.selecao.processoseletivo.Pergunta;
import br.com.ajudanois.ajudanois.dominio.selecao.processoseletivo.TipoPergunta;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Pergunta do formulário; as opções ficam em {@link OpcaoJpa}, pelo número da pergunta. */
@Embeddable
public class PerguntaJpa {
	@Column(name = "PSE_PER_ENUNCIADO")
	@NotNull
	@Size(max = Pergunta.ENUNCIADO_TAMANHO)
	private String enunciado;

	@Enumerated(EnumType.STRING)
	@Column(name = "PSE_PER_TIPO")
	@NotNull
	private TipoPergunta tipo;

	@Column(name = "PSE_PER_OBRIGATORIA")
	private boolean obrigatoria;

	protected PerguntaJpa() {
	}

	public PerguntaJpa(String enunciado, TipoPergunta tipo, boolean obrigatoria) {
		this.enunciado = enunciado;
		this.tipo = tipo;
		this.obrigatoria = obrigatoria;
	}

	public String getEnunciado() {
		return enunciado;
	}

	public TipoPergunta getTipo() {
		return tipo;
	}

	public boolean isObrigatoria() {
		return obrigatoria;
	}
}
