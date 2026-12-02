package br.com.ajudanois.ajudanois.dominio.administrativo.usuario;

import java.time.LocalDateTime;
import java.util.Objects;

import org.apache.commons.lang3.Validate;

/** Uma linha do histórico de alterações do usuário (F09, RN010): o que mudou, quando e quem fez. */
public record AlteracaoUsuario(LocalDateTime data, String descricao, String responsavel) {
	public AlteracaoUsuario {
		Objects.requireNonNull(data);
		Validate.notBlank(descricao, "Descrição da alteração em branco");
		Validate.notBlank(responsavel, "Responsável pela alteração em branco");
	}
}
