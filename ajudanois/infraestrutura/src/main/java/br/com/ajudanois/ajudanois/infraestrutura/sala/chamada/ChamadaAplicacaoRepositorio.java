package br.com.ajudanois.ajudanois.infraestrutura.sala.chamada;

import java.util.Objects;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import br.com.ajudanois.ajudanois.aplicacao.sala.chamada.ChamadaConsulta;
import br.com.ajudanois.ajudanois.aplicacao.sala.chamada.ChamadaOrdenacao;
import br.com.ajudanois.ajudanois.aplicacao.sala.chamada.ChamadaProjecao;
import br.com.ajudanois.ajudanois.aplicacao.sala.chamada.spi.IChamadaAplicacaoRepositorio;
import dev.sauloaraujo.d5.framework.infraestrutura.AgregadoAplicacaoRepositorioAbstrato;

public class ChamadaAplicacaoRepositorio
		extends AgregadoAplicacaoRepositorioAbstrato<ChamadaProjecao, ChamadaOrdenacao, ChamadaConsulta>
		implements IChamadaAplicacaoRepositorio {
	private final IChamadaRepositorioJpa repositorioJpa;

	public ChamadaAplicacaoRepositorio(IChamadaRepositorioJpa repositorioJpa) {
		this.repositorioJpa = Objects.requireNonNull(repositorioJpa);
	}

	@Override
	protected Page<ChamadaProjecao> pesquisar(ChamadaConsulta consulta, Pageable pageable) {
		Objects.requireNonNull(consulta);
		Objects.requireNonNull(pageable);
		Long sala;
		try {
			sala = Long.valueOf(consulta.getSala().orElse(""));
		} catch (NumberFormatException excecao) {
			return Page.empty(pageable);
		}
		return repositorioJpa.pesquisar(sala, pageable);
	}

	@Override
	protected String paraPropriedadeOrdenacao(ChamadaOrdenacao ordenacao) {
		Objects.requireNonNull(ordenacao);
		return switch (ordenacao) {
		case DIA -> "abertaEm";
		case TITULO -> "titulo";
		};
	}
}
