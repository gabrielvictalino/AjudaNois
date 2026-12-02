package br.com.ajudanois.ajudanois.ui.backend.sala.tipopostagem;

import java.util.Objects;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.com.ajudanois.ajudanois.aplicacao.sala.tipopostagem.TipoPostagemAplicacaoServico;
import br.com.ajudanois.ajudanois.aplicacao.sala.tipopostagem.TipoPostagemConsulta;
import br.com.ajudanois.ajudanois.aplicacao.sala.tipopostagem.TipoPostagemProjecao;
import br.com.ajudanois.ajudanois.dominio.sala.tipopostagem.TipoPostagem;
import br.com.ajudanois.ajudanois.dominio.sala.tipopostagem.TipoPostagemAutorizacoes;
import br.com.ajudanois.ajudanois.dominio.sala.tipopostagem.TipoPostagemIdentificador;
import br.com.ajudanois.ajudanois.dominio.sala.tipopostagem.TipoPostagemServico;

import dev.sauloaraujo.d5.framework.ui.AgregadoControladorAbstrato;
import dev.sauloaraujo.d5.framework.ui.Backend;

@RestController
@RequestMapping(Backend.PREFIXO + "sala/tipo-postagem")
public class TipoPostagemControlador extends
		AgregadoControladorAbstrato<TipoPostagemIdentificador, TipoPostagem, TipoPostagemAutorizacoes, TipoPostagemProjecao, TipoPostagemConsulta> {
	private final TipoPostagemServico servico;

	public TipoPostagemControlador(TipoPostagemServico servico, TipoPostagemAplicacaoServico servicoAplicacao) {
		super(servico, servicoAplicacao);
		this.servico = Objects.requireNonNull(servico);
	}

	@PostMapping("{identificador}/desativar")
	public void desativar(@PathVariable TipoPostagemIdentificador identificador) {
		Objects.requireNonNull(identificador);
		servico.desativar(identificador);
	}

	@PostMapping("{identificador}/reativar")
	public void reativar(@PathVariable TipoPostagemIdentificador identificador) {
		Objects.requireNonNull(identificador);
		servico.reativar(identificador);
	}

	/** Quantas postagens usam o tipo, mostrado na confirmação da exclusão (RN006). */
	@GetMapping("{identificador}/quantidade-postagens")
	public long quantidadePostagens(@PathVariable TipoPostagemIdentificador identificador) {
		Objects.requireNonNull(identificador);
		return servico.contarPostagens(identificador);
	}
}
