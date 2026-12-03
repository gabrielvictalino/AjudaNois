package br.com.ajudanois.ajudanois.infraestrutura.comunicacao.notificacao;

import java.time.LocalDateTime;

import br.com.ajudanois.ajudanois.dominio.Email;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Aceite de receber notificações por e-mail, pelo e-mail do usuário (EX01, R001 e R002). */
@Entity
@Table(name = "COM_ACEITE_NOTIFICACAO")
public class AceiteNotificacaoJpa {
	@Id
	@Column(name = "USU_EMAIL", updatable = false)
	@NotNull
	@Size(max = Email.TAMANHO)
	private String email;

	@Column(name = "ACE_EM", updatable = false)
	@NotNull
	private LocalDateTime aceiteEm;

	protected AceiteNotificacaoJpa() {
	}

	public AceiteNotificacaoJpa(String email, LocalDateTime aceiteEm) {
		this.email = email;
		this.aceiteEm = aceiteEm;
	}

	public String getEmail() {
		return email;
	}

	public LocalDateTime getAceiteEm() {
		return aceiteEm;
	}
}
