package br.com.ajudanois.ajudanois.aplicacao.sala.postagem;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

import org.apache.commons.lang3.Validate;

import br.com.ajudanois.ajudanois.aplicacao.administrativo.sala.Pessoa;
import br.com.ajudanois.ajudanois.aplicacao.administrativo.sala.spi.ISalaAplicacaoRepositorio;
import br.com.ajudanois.ajudanois.aplicacao.sala.postagem.spi.IPostagemAplicacaoRepositorio;
import br.com.ajudanois.ajudanois.dominio.Email;
import br.com.ajudanois.ajudanois.dominio.sala.postagem.Anexo;
import br.com.ajudanois.ajudanois.dominio.sala.postagem.LeituraComunicado;
import br.com.ajudanois.ajudanois.dominio.sala.postagem.Postagem;
import br.com.ajudanois.ajudanois.dominio.sala.postagem.PostagemAutorizacoes;
import br.com.ajudanois.ajudanois.dominio.sala.postagem.PostagemIdentificador;
import br.com.ajudanois.ajudanois.dominio.sala.postagem.PostagemServico;
import dev.sauloaraujo.d5.framework.aplicacao.IConsultaResultado;
import dev.sauloaraujo.d5.framework.aplicacao.impl.AgregadoAplicacaoServicoAbstrato;
import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;

/** Consultas da F06 para as telas: o mural da sala, a página da postagem e o anexo. */
public final class PostagemAplicacaoServico extends
		AgregadoAplicacaoServicoAbstrato<PostagemIdentificador, Postagem, PostagemAutorizacoes, PostagemProjecao, PostagemConsulta> {
	public static final String SEM_SALA = "Informe a sala do mural";
	public static final String SEM_ANEXO = "A postagem não tem arquivo anexado";

	private final IPostagemAplicacaoRepositorio repositorio;
	private final PostagemServico servico;
	private final ISalaAplicacaoRepositorio salaRepositorio;
	private final ISegurancaServico segurancaServico;

	public PostagemAplicacaoServico(IPostagemAplicacaoRepositorio repositorio, PostagemServico servico,
			ISalaAplicacaoRepositorio salaRepositorio, ISegurancaServico segurancaServico) {
		super(repositorio, servico);
		this.repositorio = Objects.requireNonNull(repositorio);
		this.servico = Objects.requireNonNull(servico);
		this.salaRepositorio = Objects.requireNonNull(salaRepositorio);
		this.segurancaServico = Objects.requireNonNull(segurancaServico);
	}

	/** RN013: só quem participa da sala vê o mural; os alunos não veem os comunicados de outros. */
	@Override
	public IConsultaResultado<PostagemProjecao> pesquisar(PostagemConsulta consulta) {
		Objects.requireNonNull(consulta);
		Validate.isTrue(consulta.getSala().isPresent(), SEM_SALA);
		var equipe = servico.validarLeituraMural(consulta.getSala().get());
		return super.pesquisar(consulta.comLeitor(segurancaServico.getUsuario(), equipe));
	}

	private List<Pessoa> pessoas(Collection<Email> emails) {
		if (emails.isEmpty()) {
			return List.of();
		}
		Map<String, String> nomes = salaRepositorio.nomes(emails.stream().map(Email::toString).toList());
		return emails.stream().map(Email::toString).map(email -> new Pessoa(email, nomes.getOrDefault(email, email)))
				.sorted().toList();
	}

	/** Página da postagem, conferindo se quem pede pode vê-la (RN005 e RN013). */
	public PostagemVisualizacao visualizar(PostagemIdentificador identificador) {
		Objects.requireNonNull(identificador);
		var postagem = servico.buscar(identificador);
		var autorizacoes = servico.criarAutorizacoes(Optional.of(identificador));
		var projecao = repositorio.buscarProjecao(identificador, segurancaServico.getUsuario());
		if (!autorizacoes.getVerLeituras()) {
			return new PostagemVisualizacao(projecao, autorizacoes, List.of(), List.of());
		}
		var leitores = postagem.getComunicado().map(dados -> dados.leituras().stream()
				.map(LeituraComunicado::leitor).toList()).orElse(List.of());
		return new PostagemVisualizacao(projecao, autorizacoes, pessoas(postagem.destinatariosEscolhidos()),
				pessoas(leitores));
	}

	/** O arquivo anexado, para baixar, conferindo se quem pede pode ver a postagem. */
	public Anexo anexo(PostagemIdentificador identificador) {
		Objects.requireNonNull(identificador);
		return servico.buscar(identificador).getAnexo().orElseThrow(() -> new java.util.NoSuchElementException(SEM_ANEXO));
	}
}
