package br.com.ajudanois.ajudanois.ui.backend.administrativo.materia;

import java.util.Objects;

import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.com.ajudanois.ajudanois.aplicacao.administrativo.materia.MateriaAplicacaoServico;
import br.com.ajudanois.ajudanois.aplicacao.administrativo.materia.MateriaConsulta;
import br.com.ajudanois.ajudanois.aplicacao.administrativo.materia.MateriaProjecao;
import br.com.ajudanois.ajudanois.dominio.administrativo.materia.Materia;
import br.com.ajudanois.ajudanois.dominio.administrativo.materia.MateriaAutorizacoes;
import br.com.ajudanois.ajudanois.dominio.administrativo.materia.MateriaIdentificador;
import br.com.ajudanois.ajudanois.dominio.administrativo.materia.MateriaServico;
import dev.sauloaraujo.d5.framework.ui.AgregadoControladorAbstrato;
import dev.sauloaraujo.d5.framework.ui.Backend;

@RestController
@RequestMapping(Backend.PREFIXO + "administrativo/materia")
public class MateriaControlador extends
		AgregadoControladorAbstrato<MateriaIdentificador, Materia, MateriaAutorizacoes, MateriaProjecao, MateriaConsulta> {
	private final MateriaServico servico;

	public MateriaControlador(MateriaServico servico, MateriaAplicacaoServico servicoAplicacao) {
		super(servico, servicoAplicacao);
		this.servico = Objects.requireNonNull(servico);
	}

	@PostMapping("{identificador}/arquivar")
	public void arquivar(@PathVariable MateriaIdentificador identificador) {
		servico.arquivar(Objects.requireNonNull(identificador));
	}

	@PostMapping("{identificador}/desarquivar")
	public void desarquivar(@PathVariable MateriaIdentificador identificador) {
		servico.desarquivar(Objects.requireNonNull(identificador));
	}
}
