package br.com.ajudanois.ajudanois.infraestrutura.sala.tipopostagem;

import java.util.Objects;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import br.com.ajudanois.ajudanois.aplicacao.sala.tipopostagem.TipoPostagemConsulta;
import br.com.ajudanois.ajudanois.aplicacao.sala.tipopostagem.TipoPostagemOrdenacao;
import br.com.ajudanois.ajudanois.aplicacao.sala.tipopostagem.TipoPostagemProjecao;
import br.com.ajudanois.ajudanois.aplicacao.sala.tipopostagem.spi.ITipoPostagemAplicacaoRepositorio;

import dev.sauloaraujo.d5.framework.infraestrutura.AgregadoAplicacaoRepositorioAbstrato;

public class TipoPostagemAplicacaoRepositorio
		extends AgregadoAplicacaoRepositorioAbstrato<TipoPostagemProjecao, TipoPostagemOrdenacao, TipoPostagemConsulta>
		implements ITipoPostagemAplicacaoRepositorio {
	private final ITipoPostagemRepositorioJpa repositorioJpa;

	public TipoPostagemAplicacaoRepositorio(ITipoPostagemRepositorioJpa repositorioJpa) {
		this.repositorioJpa = Objects.requireNonNull(repositorioJpa);
	}

	@Override
	protected Page<TipoPostagemProjecao> pesquisar(TipoPostagemConsulta consulta, Pageable pageable) {
		Objects.requireNonNull(consulta);
		Objects.requireNonNull(pageable);
		var nome = paraLike(consulta.getNome());
		var ativo = consulta.getAtivo().orElse(null);
		return repositorioJpa.pesquisar(nome, ativo, pageable);
	}

	@Override
	protected String paraPropriedadeOrdenacao(TipoPostagemOrdenacao ordenacao) {
		Objects.requireNonNull(ordenacao);
		return switch (ordenacao) {
		case IDENTIFICADOR -> "identificador";
		case NOME -> "nome";
		};
	}
}
