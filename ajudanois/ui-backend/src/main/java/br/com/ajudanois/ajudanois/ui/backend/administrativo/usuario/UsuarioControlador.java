package br.com.ajudanois.ajudanois.ui.backend.administrativo.usuario;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

import org.jspecify.annotations.Nullable;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.com.ajudanois.ajudanois.aplicacao.administrativo.usuario.UsuarioAplicacaoServico;
import br.com.ajudanois.ajudanois.aplicacao.administrativo.usuario.UsuarioConsulta;
import br.com.ajudanois.ajudanois.aplicacao.administrativo.usuario.UsuarioProjecao;
import br.com.ajudanois.ajudanois.dominio.Autorizacao;
import br.com.ajudanois.ajudanois.dominio.Email;
import br.com.ajudanois.ajudanois.dominio.administrativo.usuario.Usuario;
import br.com.ajudanois.ajudanois.dominio.administrativo.usuario.UsuarioAutorizacoes;
import br.com.ajudanois.ajudanois.dominio.administrativo.usuario.UsuarioServico;

import dev.sauloaraujo.d5.framework.ui.AgregadoControladorAbstrato;
import dev.sauloaraujo.d5.framework.ui.Backend;

/** F09 - Gerenciamento de usuários. Inclusão, alteração e exclusão genéricas ficam negadas. */
@RestController
@RequestMapping(Backend.PREFIXO + "administrativo/usuario")
public class UsuarioControlador extends
		AgregadoControladorAbstrato<Email, Usuario, UsuarioAutorizacoes, UsuarioProjecao, UsuarioConsulta> {
	/** Um usuário por vez: e-mail, papel, nome completo e, se for aluno, a matrícula (RN002). */
	public record PedidoAdicao(String email, Autorizacao papel, String nome, @Nullable String matricula,
			@Nullable List<String> materias) {
	}

	private final UsuarioServico servico;

	public UsuarioControlador(UsuarioServico servico, UsuarioAplicacaoServico servicoAplicacao) {
		super(servico, servicoAplicacao);

		this.servico = Objects.requireNonNull(servico);
	}

	@PostMapping("adicionar")
	public void adicionar(@RequestBody PedidoAdicao pedido) {
		Objects.requireNonNull(pedido);

		var materias = pedido.materias() == null ? List.<String>of() : pedido.materias();
		servico.adicionar(new Email(pedido.email().strip()), pedido.papel(), pedido.nome(),
				Optional.ofNullable(pedido.matricula()), materias);
	}

	@PostMapping("{identificador}/reenviar-convite")
	public void reenviarConvite(@PathVariable Email identificador) {
		servico.reenviarConvite(Objects.requireNonNull(identificador));
	}

	@PostMapping("{identificador}/cancelar-convite")
	public void cancelarConvite(@PathVariable Email identificador) {
		servico.cancelarConvite(Objects.requireNonNull(identificador));
	}

	@PostMapping("{identificador}/remover")
	public void remover(@PathVariable Email identificador) {
		servico.remover(Objects.requireNonNull(identificador));
	}

	@PostMapping("{identificador}/materias")
	public void alterarMaterias(@PathVariable Email identificador, @RequestBody List<String> materias) {
		servico.alterarMaterias(Objects.requireNonNull(identificador), Objects.requireNonNull(materias));
	}
}
