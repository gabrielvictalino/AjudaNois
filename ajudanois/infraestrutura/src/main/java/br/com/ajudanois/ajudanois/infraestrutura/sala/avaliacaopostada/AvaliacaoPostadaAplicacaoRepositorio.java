package br.com.ajudanois.ajudanois.infraestrutura.sala.avaliacaopostada;

import java.util.Objects;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import br.com.ajudanois.ajudanois.aplicacao.sala.avaliacaopostada.AvaliacaoPostadaConsulta;
import br.com.ajudanois.ajudanois.aplicacao.sala.avaliacaopostada.AvaliacaoPostadaOrdenacao;
import br.com.ajudanois.ajudanois.aplicacao.sala.avaliacaopostada.AvaliacaoPostadaProjecao;
import br.com.ajudanois.ajudanois.aplicacao.sala.avaliacaopostada.spi.IAvaliacaoPostadaAplicacaoRepositorio;
import dev.sauloaraujo.d5.framework.infraestrutura.AgregadoAplicacaoRepositorioAbstrato;

public class AvaliacaoPostadaAplicacaoRepositorio extends
		AgregadoAplicacaoRepositorioAbstrato<AvaliacaoPostadaProjecao, AvaliacaoPostadaOrdenacao, AvaliacaoPostadaConsulta>
		implements IAvaliacaoPostadaAplicacaoRepositorio {
	private final IAvaliacaoPostadaRepositorioJpa repositorioJpa;

	public AvaliacaoPostadaAplicacaoRepositorio(IAvaliacaoPostadaRepositorioJpa repositorioJpa) {
		this.repositorioJpa = Objects.requireNonNull(repositorioJpa);
	}

	@Override
	protected Page<AvaliacaoPostadaProjecao> pesquisar(AvaliacaoPostadaConsulta consulta, Pageable pageable) {
		Objects.requireNonNull(consulta);
		Objects.requireNonNull(pageable);
		var sala = consulta.getSala().map(AvaliacaoPostadaRepositorio::converter);
		if (sala.isPresent() && sala.get().isEmpty()) {
			return Page.empty(pageable);
		}
		return repositorioJpa.pesquisar(sala.flatMap(valor -> valor).orElse(null),
				consulta.getProfessor().orElse(null), pageable);
	}

	@Override
	protected String paraPropriedadeOrdenacao(AvaliacaoPostadaOrdenacao ordenacao) {
		Objects.requireNonNull(ordenacao);
		return switch (ordenacao) {
		case PRAZO -> "prazo";
		case POSTADA_EM -> "postadaEm";
		};
	}
}
