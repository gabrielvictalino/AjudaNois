package br.com.ajudanois.ajudanois.infraestrutura.sala.postagem;

import java.util.Objects;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import br.com.ajudanois.ajudanois.aplicacao.sala.postagem.PostagemConsulta;
import br.com.ajudanois.ajudanois.aplicacao.sala.postagem.PostagemOrdenacao;
import br.com.ajudanois.ajudanois.aplicacao.sala.postagem.PostagemProjecao;
import br.com.ajudanois.ajudanois.aplicacao.sala.postagem.spi.IPostagemAplicacaoRepositorio;
import br.com.ajudanois.ajudanois.dominio.sala.postagem.PostagemIdentificador;
import br.com.ajudanois.ajudanois.dominio.sala.postagem.PostagemServico;
import dev.sauloaraujo.d5.framework.dominio.AgregadoInexistenteExcecao;
import dev.sauloaraujo.d5.framework.infraestrutura.AgregadoAplicacaoRepositorioAbstrato;

public class PostagemAplicacaoRepositorio
		extends AgregadoAplicacaoRepositorioAbstrato<PostagemProjecao, PostagemOrdenacao, PostagemConsulta>
		implements IPostagemAplicacaoRepositorio {
	private final IPostagemRepositorioJpa repositorioJpa;

	public PostagemAplicacaoRepositorio(IPostagemRepositorioJpa repositorioJpa) {
		this.repositorioJpa = Objects.requireNonNull(repositorioJpa);
	}

	private static Long numero(Object identificador) {
		try {
			return Long.valueOf(identificador.toString());
		} catch (NumberFormatException excecao) {
			// Nenhum registro tem identificador que não é número.
			return -1L;
		}
	}

	@Override
	protected Page<PostagemProjecao> pesquisar(PostagemConsulta consulta, Pageable pageable) {
		Objects.requireNonNull(consulta);
		Objects.requireNonNull(pageable);
		var sala = numero(consulta.getSala().orElseThrow());
		var tipo = consulta.getTipo().map(PostagemAplicacaoRepositorio::numero).orElse(null);
		return repositorioJpa.pesquisar(sala, tipo, consulta.getLeitor().orElse(""),
				consulta.getEquipe().orElse(false), pageable);
	}

	@Override
	protected String paraPropriedadeOrdenacao(PostagemOrdenacao ordenacao) {
		Objects.requireNonNull(ordenacao);
		return switch (ordenacao) {
		case PUBLICACAO -> "publicadaEm";
		case TITULO -> "titulo";
		};
	}

	@Override
	public PostagemProjecao buscarProjecao(PostagemIdentificador identificador, String leitor) {
		Objects.requireNonNull(identificador);
		Objects.requireNonNull(leitor);
		return PostagemRepositorio.converter(identificador)
				.flatMap(numero -> repositorioJpa.buscarProjecao(numero, leitor))
				.orElseThrow(() -> new AgregadoInexistenteExcecao(
						PostagemServico.IDENTIFICADOR_INEXISTENTE_MODELO.formatted(identificador)));
	}
}
