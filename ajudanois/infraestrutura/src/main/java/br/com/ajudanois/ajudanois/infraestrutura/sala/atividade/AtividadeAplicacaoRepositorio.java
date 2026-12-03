package br.com.ajudanois.ajudanois.infraestrutura.sala.atividade;

import java.util.Objects;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import br.com.ajudanois.ajudanois.aplicacao.sala.atividade.AtividadeConsulta;
import br.com.ajudanois.ajudanois.aplicacao.sala.atividade.AtividadeOrdenacao;
import br.com.ajudanois.ajudanois.aplicacao.sala.atividade.AtividadeProjecao;
import br.com.ajudanois.ajudanois.aplicacao.sala.atividade.spi.IAtividadeAplicacaoRepositorio;
import dev.sauloaraujo.d5.framework.infraestrutura.AgregadoAplicacaoRepositorioAbstrato;

public class AtividadeAplicacaoRepositorio
		extends AgregadoAplicacaoRepositorioAbstrato<AtividadeProjecao, AtividadeOrdenacao, AtividadeConsulta>
		implements IAtividadeAplicacaoRepositorio {
	private final IAtividadeRepositorioJpa repositorioJpa;

	public AtividadeAplicacaoRepositorio(IAtividadeRepositorioJpa repositorioJpa) {
		this.repositorioJpa = Objects.requireNonNull(repositorioJpa);
	}

	@Override
	protected Page<AtividadeProjecao> pesquisar(AtividadeConsulta consulta, Pageable pageable) {
		Objects.requireNonNull(consulta);
		Objects.requireNonNull(pageable);
		return AtividadeRepositorio.converter(consulta.getSala().orElse(""))
				.map(sala -> repositorioJpa.pesquisar(sala, pageable)).orElse(Page.empty(pageable));
	}

	@Override
	protected String paraPropriedadeOrdenacao(AtividadeOrdenacao ordenacao) {
		Objects.requireNonNull(ordenacao);
		return switch (ordenacao) {
		case PRAZO -> "prazo";
		case TITULO -> "titulo";
		};
	}
}
