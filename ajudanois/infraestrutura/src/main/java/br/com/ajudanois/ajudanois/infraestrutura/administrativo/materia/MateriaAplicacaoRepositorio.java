package br.com.ajudanois.ajudanois.infraestrutura.administrativo.materia;

import java.util.Objects;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import br.com.ajudanois.ajudanois.aplicacao.administrativo.materia.MateriaConsulta;
import br.com.ajudanois.ajudanois.aplicacao.administrativo.materia.MateriaOrdenacao;
import br.com.ajudanois.ajudanois.aplicacao.administrativo.materia.MateriaProjecao;
import br.com.ajudanois.ajudanois.aplicacao.administrativo.materia.spi.IMateriaAplicacaoRepositorio;
import dev.sauloaraujo.d5.framework.infraestrutura.AgregadoAplicacaoRepositorioAbstrato;

public class MateriaAplicacaoRepositorio
		extends AgregadoAplicacaoRepositorioAbstrato<MateriaProjecao, MateriaOrdenacao, MateriaConsulta>
		implements IMateriaAplicacaoRepositorio {
	private final IMateriaRepositorioJpa repositorioJpa;

	public MateriaAplicacaoRepositorio(IMateriaRepositorioJpa repositorioJpa) {
		this.repositorioJpa = Objects.requireNonNull(repositorioJpa);
	}

	@Override
	protected Page<MateriaProjecao> pesquisar(MateriaConsulta consulta, Pageable pageable) {
		Objects.requireNonNull(consulta);
		Objects.requireNonNull(pageable);
		return repositorioJpa.pesquisar(paraLike(consulta.getTermo()), consulta.getArquivada().orElse(null), pageable);
	}

	@Override
	protected String paraPropriedadeOrdenacao(MateriaOrdenacao ordenacao) {
		Objects.requireNonNull(ordenacao);
		return switch (ordenacao) {
		case CODIGO -> "codigo";
		case NOME -> "nome";
		};
	}
}
