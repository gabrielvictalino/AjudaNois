package br.com.ajudanois.ajudanois.aplicacao.sala.postagem;

import java.util.Objects;
import java.util.Optional;

import org.apache.commons.lang3.Validate;

import br.com.ajudanois.ajudanois.aplicacao.sala.postagem.spi.IPostagemAplicacaoRepositorio;
import br.com.ajudanois.ajudanois.dominio.sala.postagem.Anexo;
import br.com.ajudanois.ajudanois.dominio.sala.postagem.Postagem;
import br.com.ajudanois.ajudanois.dominio.sala.postagem.PostagemAutorizacoes;
import br.com.ajudanois.ajudanois.dominio.sala.postagem.PostagemIdentificador;
import br.com.ajudanois.ajudanois.dominio.sala.postagem.PostagemServico;
import dev.sauloaraujo.d5.framework.aplicacao.IConsultaResultado;
import dev.sauloaraujo.d5.framework.aplicacao.impl.AgregadoAplicacaoServicoAbstrato;

/** Consultas da F06 para as telas: o mural da sala, a página da postagem e o anexo. */
public final class PostagemAplicacaoServico extends
		AgregadoAplicacaoServicoAbstrato<PostagemIdentificador, Postagem, PostagemAutorizacoes, PostagemProjecao, PostagemConsulta> {
	public static final String SEM_SALA = "Informe a sala do mural";
	public static final String SEM_ANEXO = "A postagem não tem arquivo anexado";

	private final IPostagemAplicacaoRepositorio repositorio;
	private final PostagemServico servico;

	public PostagemAplicacaoServico(IPostagemAplicacaoRepositorio repositorio, PostagemServico servico) {
		super(repositorio, servico);
		this.repositorio = Objects.requireNonNull(repositorio);
		this.servico = Objects.requireNonNull(servico);
	}

	/** RN013: só quem participa da sala vê o mural. */
	@Override
	public IConsultaResultado<PostagemProjecao> pesquisar(PostagemConsulta consulta) {
		Objects.requireNonNull(consulta);
		Validate.isTrue(consulta.getSala().isPresent(), SEM_SALA);
		servico.validarLeituraMural(consulta.getSala().get());
		return super.pesquisar(consulta);
	}

	/** Página da postagem, conferindo se quem pede pode vê-la (RN013). */
	public PostagemVisualizacao visualizar(PostagemIdentificador identificador) {
		Objects.requireNonNull(identificador);
		servico.buscar(identificador);
		return new PostagemVisualizacao(repositorio.buscarProjecao(identificador),
				servico.criarAutorizacoes(Optional.of(identificador)));
	}

	/** O arquivo anexado, para baixar, conferindo se quem pede pode ver a postagem. */
	public Anexo anexo(PostagemIdentificador identificador) {
		Objects.requireNonNull(identificador);
		return servico.buscar(identificador).getAnexo().orElseThrow(() -> new java.util.NoSuchElementException(SEM_ANEXO));
	}
}
