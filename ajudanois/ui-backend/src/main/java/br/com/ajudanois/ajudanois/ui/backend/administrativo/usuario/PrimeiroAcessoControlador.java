package br.com.ajudanois.ajudanois.ui.backend.administrativo.usuario;

import java.util.Objects;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.com.ajudanois.ajudanois.dominio.Email;
import br.com.ajudanois.ajudanois.dominio.administrativo.usuario.UsuarioServico;

import dev.sauloaraujo.d5.framework.ui.Backend;

/**
 * Primeiro acesso pelo link do convite (F09, RN004 e RN005). Fica fora do login: a pessoa ainda não
 * tem senha. O link chega no e-mail do convite.
 */
@RestController
@RequestMapping(Backend.PREFIXO + PrimeiroAcessoControlador.CAMINHO)
public class PrimeiroAcessoControlador {
	/** Caminho liberado sem login na configuração de segurança. */
	public static final String CAMINHO = "acesso";

	public record PedidoPrimeiroAcesso(String email, String codigo, String senha) {
	}

	private final UsuarioServico servico;

	public PrimeiroAcessoControlador(UsuarioServico servico) {
		this.servico = Objects.requireNonNull(servico);
	}

	/** Conclui o primeiro acesso. */
	@PostMapping("primeiro-acesso")
	public void concluir(@RequestBody PedidoPrimeiroAcesso pedido) {
		Objects.requireNonNull(pedido);

		var email = new Email(pedido.email());
		servico.concluirPrimeiroAcesso(email, pedido.codigo(), pedido.senha());
	}
}
