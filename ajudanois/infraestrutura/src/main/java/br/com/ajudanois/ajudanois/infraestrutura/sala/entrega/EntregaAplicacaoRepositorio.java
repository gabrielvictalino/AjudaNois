package br.com.ajudanois.ajudanois.infraestrutura.sala.entrega;

import java.util.Objects;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import br.com.ajudanois.ajudanois.aplicacao.sala.entrega.EntregaConsulta;
import br.com.ajudanois.ajudanois.aplicacao.sala.entrega.EntregaOrdenacao;
import br.com.ajudanois.ajudanois.aplicacao.sala.entrega.EntregaProjecao;
import br.com.ajudanois.ajudanois.aplicacao.sala.entrega.spi.IEntregaAplicacaoRepositorio;
import dev.sauloaraujo.d5.framework.infraestrutura.AgregadoAplicacaoRepositorioAbstrato;

public class EntregaAplicacaoRepositorio
		extends AgregadoAplicacaoRepositorioAbstrato<EntregaProjecao, EntregaOrdenacao, EntregaConsulta>
		implements IEntregaAplicacaoRepositorio {
	private final IEntregaRepositorioJpa repositorioJpa;

	public EntregaAplicacaoRepositorio(IEntregaRepositorioJpa repositorioJpa) {
		this.repositorioJpa = Objects.requireNonNull(repositorioJpa);
	}

	@Override
	protected Page<EntregaProjecao> pesquisar(EntregaConsulta consulta, Pageable pageable) {
		Objects.requireNonNull(consulta);
		Objects.requireNonNull(pageable);
		return EntregaRepositorio.converter(consulta.getAtividade().orElse(""))
				.map(atividade -> repositorioJpa.pesquisar(atividade, pageable)).orElse(Page.empty(pageable));
	}

	@Override
	protected String paraPropriedadeOrdenacao(EntregaOrdenacao ordenacao) {
		Objects.requireNonNull(ordenacao);
		return switch (ordenacao) {
		case ENTREGUE_EM -> "entregueEm";
		case ALUNO -> "aluno";
		};
	}
}
