package br.com.ajudanois.ajudanois.infraestrutura.sala.avaliacaoavulsa;

import java.util.Objects;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import br.com.ajudanois.ajudanois.aplicacao.sala.avaliacaoavulsa.AvaliacaoAvulsaConsulta;
import br.com.ajudanois.ajudanois.aplicacao.sala.avaliacaoavulsa.AvaliacaoAvulsaOrdenacao;
import br.com.ajudanois.ajudanois.aplicacao.sala.avaliacaoavulsa.AvaliacaoAvulsaProjecao;
import br.com.ajudanois.ajudanois.aplicacao.sala.avaliacaoavulsa.spi.IAvaliacaoAvulsaAplicacaoRepositorio;
import dev.sauloaraujo.d5.framework.infraestrutura.AgregadoAplicacaoRepositorioAbstrato;

public class AvaliacaoAvulsaAplicacaoRepositorio extends
		AgregadoAplicacaoRepositorioAbstrato<AvaliacaoAvulsaProjecao, AvaliacaoAvulsaOrdenacao, AvaliacaoAvulsaConsulta>
		implements IAvaliacaoAvulsaAplicacaoRepositorio {
	private final IAvaliacaoAvulsaRepositorioJpa repositorioJpa;

	public AvaliacaoAvulsaAplicacaoRepositorio(IAvaliacaoAvulsaRepositorioJpa repositorioJpa) {
		this.repositorioJpa = Objects.requireNonNull(repositorioJpa);
	}

	@Override
	protected Page<AvaliacaoAvulsaProjecao> pesquisar(AvaliacaoAvulsaConsulta consulta, Pageable pageable) {
		Objects.requireNonNull(consulta);
		Objects.requireNonNull(pageable);
		var sala = consulta.getSala().map(AvaliacaoAvulsaRepositorio::converter);
		if (sala.isPresent() && sala.get().isEmpty()) {
			return Page.empty(pageable);
		}
		return repositorioJpa.pesquisar(sala.flatMap(valor -> valor).orElse(null),
				consulta.getProfessor().orElse(null), pageable);
	}

	@Override
	protected String paraPropriedadeOrdenacao(AvaliacaoAvulsaOrdenacao ordenacao) {
		Objects.requireNonNull(ordenacao);
		return switch (ordenacao) {
		case ENVIADA_EM -> "enviadaEm";
		};
	}
}
