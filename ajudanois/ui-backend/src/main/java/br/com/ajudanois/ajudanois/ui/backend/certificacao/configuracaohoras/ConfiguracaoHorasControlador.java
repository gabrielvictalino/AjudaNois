package br.com.ajudanois.ajudanois.ui.backend.certificacao.configuracaohoras;

import java.util.Objects;
import java.util.Optional;

import org.apache.commons.lang3.Validate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.com.ajudanois.ajudanois.dominio.certificacao.configuracaohoras.ConfiguracaoHoras;
import br.com.ajudanois.ajudanois.dominio.certificacao.configuracaohoras.ConfiguracaoHorasIdentificador;
import br.com.ajudanois.ajudanois.dominio.certificacao.configuracaohoras.ConfiguracaoHorasServico;
import dev.sauloaraujo.d5.framework.dominio.impl.AgregadoAutorizacoes;
import dev.sauloaraujo.d5.framework.ui.Backend;

/** F08 - Configuração de horas dos certificados (RN003), única no sistema. */
@RestController
@RequestMapping(Backend.PREFIXO + "certificacao/configuracao-horas")
public class ConfiguracaoHorasControlador {
	private final ConfiguracaoHorasServico servico;

	public ConfiguracaoHorasControlador(ConfiguracaoHorasServico servico) {
		this.servico = Objects.requireNonNull(servico);
	}

	public record ConfiguracaoAtual(Optional<ConfiguracaoHoras> agregado,
			AgregadoAutorizacoes<ConfiguracaoHoras> autorizacoes) {
	}

	@GetMapping("atual")
	public ConfiguracaoAtual atual() {
		var atual = servico.atual();
		return new ConfiguracaoAtual(atual,
				servico.criarAutorizacoes(atual.flatMap(ConfiguracaoHoras::getIdentificador)));
	}

	@PostMapping("{identificador}/alterar")
	public void alterar(@PathVariable ConfiguracaoHorasIdentificador identificador,
			@RequestBody ConfiguracaoHoras agregado) {
		Validate.isTrue(Optional.of(identificador).equals(agregado.getIdentificador()),
				"O identificador do caminho difere do identificador da configuração");
		servico.alterar(agregado);
	}
}
