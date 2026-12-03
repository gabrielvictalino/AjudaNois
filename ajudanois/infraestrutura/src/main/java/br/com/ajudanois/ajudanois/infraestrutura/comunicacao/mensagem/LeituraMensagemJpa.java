package br.com.ajudanois.ajudanois.infraestrutura.comunicacao.mensagem;

import java.time.LocalDateTime;

import br.com.ajudanois.ajudanois.dominio.Email;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Embeddable
public class LeituraMensagemJpa {
	@Column(name = "USU_EMAIL")
	@NotNull
	@Size(max = Email.TAMANHO)
	private String leitor;

	@Column(name = "MSG_LIDA_EM")
	@NotNull
	private LocalDateTime lidaEm;

	protected LeituraMensagemJpa() {
	}

	public LeituraMensagemJpa(String leitor, LocalDateTime lidaEm) {
		this.leitor = leitor;
		this.lidaEm = lidaEm;
	}

	public String getLeitor() {
		return leitor;
	}

	public LocalDateTime getLidaEm() {
		return lidaEm;
	}
}
