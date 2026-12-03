package br.com.ajudanois.ajudanois.ui.backend.certificacao.assinatura;

import java.util.Objects;
import java.util.Optional;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import org.apache.commons.lang3.Validate;

import br.com.ajudanois.ajudanois.dominio.certificacao.assinatura.Assinatura;
import br.com.ajudanois.ajudanois.dominio.certificacao.assinatura.AssinaturaAutorizacoes;
import br.com.ajudanois.ajudanois.dominio.certificacao.assinatura.AssinaturaIdentificador;
import br.com.ajudanois.ajudanois.dominio.certificacao.assinatura.AssinaturaServico;
import dev.sauloaraujo.d5.framework.ui.Backend;

/**
 * F08 - Assinatura dos certificados (RN001 e RN002). Como ela é única, a página da coordenação lê a
 * atual em vez de pesquisar.
 */
@RestController
@RequestMapping(Backend.PREFIXO + "certificacao/assinatura")
public class AssinaturaControlador {
	private final AssinaturaServico servico;

	public AssinaturaControlador(AssinaturaServico servico) {
		this.servico = Objects.requireNonNull(servico);
	}

	/** A assinatura atual (vazia, se ainda não foi cadastrada) e o que quem está logado pode fazer. */
	public record AssinaturaAtual(Optional<Assinatura> agregado, AssinaturaAutorizacoes autorizacoes) {
	}

	@GetMapping("atual")
	public AssinaturaAtual atual() {
		var atual = servico.atual();
		return new AssinaturaAtual(atual, servico.criarAutorizacoes(atual.flatMap(Assinatura::getIdentificador)));
	}

	@PostMapping("incluir")
	public void incluir(@RequestBody Assinatura agregado) {
		servico.incluir(agregado);
	}

	@PostMapping("{identificador}/alterar")
	public void alterar(@PathVariable AssinaturaIdentificador identificador, @RequestBody Assinatura agregado) {
		Validate.isTrue(Optional.of(identificador).equals(agregado.getIdentificador()),
				"O identificador do caminho difere do identificador da assinatura");
		servico.alterar(agregado);
	}

	@PostMapping("{identificador}/remover-imagem")
	public void removerImagem(@PathVariable AssinaturaIdentificador identificador) {
		servico.removerImagem(identificador);
	}

	@PostMapping("{identificador}/excluir")
	public void excluir(@PathVariable AssinaturaIdentificador identificador) {
		servico.excluir(identificador);
	}
}
