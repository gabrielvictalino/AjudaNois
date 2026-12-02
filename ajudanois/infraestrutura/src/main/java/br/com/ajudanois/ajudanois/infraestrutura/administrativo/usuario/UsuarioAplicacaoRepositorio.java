package br.com.ajudanois.ajudanois.infraestrutura.administrativo.usuario;

import java.util.Objects;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import br.com.ajudanois.ajudanois.aplicacao.administrativo.usuario.UsuarioConsulta;
import br.com.ajudanois.ajudanois.aplicacao.administrativo.usuario.UsuarioOrdenacao;
import br.com.ajudanois.ajudanois.aplicacao.administrativo.usuario.UsuarioProjecao;
import br.com.ajudanois.ajudanois.aplicacao.administrativo.usuario.spi.IUsuarioAplicacaoRepositorio;

import dev.sauloaraujo.d5.framework.infraestrutura.AgregadoAplicacaoRepositorioAbstrato;

public class UsuarioAplicacaoRepositorio
		extends AgregadoAplicacaoRepositorioAbstrato<UsuarioProjecao, UsuarioOrdenacao, UsuarioConsulta>
		implements IUsuarioAplicacaoRepositorio {
	private final IUsuarioRepositorioJpa repositorioJpa;

	public UsuarioAplicacaoRepositorio(IUsuarioRepositorioJpa repositorioJpa) {
		this.repositorioJpa = Objects.requireNonNull(repositorioJpa);
	}

	@Override
	protected Page<UsuarioProjecao> pesquisar(UsuarioConsulta consulta, Pageable pageable) {
		Objects.requireNonNull(consulta);
		Objects.requireNonNull(pageable);

		return repositorioJpa.pesquisar(paraLike(consulta.getTermo()), consulta.getPapel().orElse(null),
				consulta.getSituacao().orElse(null), pageable);
	}

	@Override
	protected String paraPropriedadeOrdenacao(UsuarioOrdenacao ordenacao) {
		Objects.requireNonNull(ordenacao);

		return switch (ordenacao) {
		case IDENTIFICADOR -> "email";
		case NOME -> "nome";
		case PAPEL -> "papel";
		case SITUACAO -> "situacao";
		};
	}
}
