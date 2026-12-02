package br.com.ajudanois.ajudanois.ui.backend.administrativo.usuario;

import java.util.Objects;
import java.util.Optional;

import org.jspecify.annotations.Nullable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.com.ajudanois.ajudanois.dominio.Email;
import br.com.ajudanois.ajudanois.dominio.administrativo.usuario.UsuarioServico;

import dev.sauloaraujo.d5.framework.ui.Backend;

/**
 * Primeiro acesso pelo link do convite (F09, RN004 e RN005). Fica fora do login: a pessoa ainda não
 * tem senha. O envio do convite por e-mail é simulado; o link aparece na página do usuário.
 */
@RestController
@RequestMapping(Backend.PREFIXO + PrimeiroAcessoControlador.CAMINHO)
public class PrimeiroAcessoControlador {
	/** Caminho liberado sem login na configuração de segurança. */
	public static final String CAMINHO = "acesso";

	public record PedidoPrimeiroAcesso(String email, String codigo, String nome, @Nullable String matricula,
			String senha, boolean aceitaNotificacoes) {
	}

	private final UsuarioServico servico;

	public PrimeiroAcessoControlador(UsuarioServico servico) {
		this.servico = Objects.requireNonNull(servico);
	}

	@PostMapping("primeiro-acesso")
	public void concluir(@RequestBody PedidoPrimeiroAcesso pedido) {
		Objects.requireNonNull(pedido);

		servico.concluirPrimeiroAcesso(new Email(pedido.email()), pedido.codigo(), pedido.nome(),
				Optional.ofNullable(pedido.matricula()), pedido.senha(), pedido.aceitaNotificacoes());
	}
}
