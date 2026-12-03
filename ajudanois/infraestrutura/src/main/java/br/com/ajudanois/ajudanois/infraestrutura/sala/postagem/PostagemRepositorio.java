package br.com.ajudanois.ajudanois.infraestrutura.sala.postagem;

import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

import br.com.ajudanois.ajudanois.dominio.Email;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.SalaIdentificador;
import br.com.ajudanois.ajudanois.dominio.sala.postagem.Anexo;
import br.com.ajudanois.ajudanois.dominio.sala.postagem.DadosAula;
import br.com.ajudanois.ajudanois.dominio.sala.postagem.DadosComunicado;
import br.com.ajudanois.ajudanois.dominio.sala.postagem.LeituraComunicado;
import br.com.ajudanois.ajudanois.dominio.sala.postagem.Link;
import br.com.ajudanois.ajudanois.dominio.sala.postagem.Postagem;
import br.com.ajudanois.ajudanois.dominio.sala.postagem.PostagemIdentificador;
import br.com.ajudanois.ajudanois.dominio.sala.postagem.PostagemServico;
import br.com.ajudanois.ajudanois.dominio.sala.postagem.spi.IPostagemRepositorio;
import br.com.ajudanois.ajudanois.dominio.sala.tipopostagem.TipoPostagemIdentificador;
import br.com.ajudanois.ajudanois.infraestrutura.administrativo.sala.ISalaRepositorioJpa;
import br.com.ajudanois.ajudanois.infraestrutura.sala.tipopostagem.ITipoPostagemRepositorioJpa;
import dev.sauloaraujo.d5.framework.dominio.AgregadoInexistenteExcecao;
import dev.sauloaraujo.d5.framework.infraestrutura.AgregadoRepositorioAbstrato;

public class PostagemRepositorio extends AgregadoRepositorioAbstrato<PostagemIdentificador, Postagem, Long, PostagemJpa>
		implements IPostagemRepositorio {
	private final ISalaRepositorioJpa salaRepositorioJpa;
	private final ITipoPostagemRepositorioJpa tipoRepositorioJpa;

	public PostagemRepositorio(IPostagemRepositorioJpa repositorioJpa, ISalaRepositorioJpa salaRepositorioJpa,
			ITipoPostagemRepositorioJpa tipoRepositorioJpa) {
		super(repositorioJpa, PostagemServico.IDENTIFICADOR_INEXISTENTE_MODELO);
		this.salaRepositorioJpa = Objects.requireNonNull(salaRepositorioJpa);
		this.tipoRepositorioJpa = Objects.requireNonNull(tipoRepositorioJpa);
	}

	private static Long paraLong(String valor) {
		return Long.valueOf(valor);
	}

	@Override
	protected PostagemJpa paraJpa(Postagem agregado) {
		Objects.requireNonNull(agregado);
		var identificador = agregado.getIdentificador().map(this::paraIdentificadorJpa).orElse(null);
		var anexo = agregado.getAnexo();
		var aula = agregado.getAula();
		var comunicado = agregado.getComunicado();
		var destinatarios = comunicado.map(dados -> dados.destinatarios().stream().map(Email::toString)
				.collect(Collectors.toSet())).orElse(java.util.Set.of());
		var leituras = comunicado.map(dados -> dados.leituras().stream()
				.map(leitura -> new LeituraComunicadoJpa(leitura.leitor().toString(), leitura.lidaEm())).toList())
				.orElse(java.util.List.of());
		return new PostagemJpa(identificador, salaRepositorioJpa.getReferenceById(paraLong(agregado.getSala().toString())),
				tipoRepositorioJpa.getReferenceById(paraLong(agregado.getTipo().toString())), agregado.getModelo(),
				agregado.getAutor().toString(), agregado.getTitulo(), agregado.getPublicadaEm(),
				agregado.getEditadaEm().orElse(null), agregado.getTexto().orElse(null),
				agregado.getLink().map(Link::toString).orElse(null), anexo.map(Anexo::nome).orElse(null),
				anexo.map(Anexo::tipoConteudo).orElse(null), anexo.map(Anexo::conteudo).orElse(null),
				aula.map(DadosAula::data).orElse(null), aula.map(DadosAula::horarioInicio).orElse(null),
				aula.map(dados -> dados.linkExterno().toString()).orElse(null), agregado.getUnidade().orElse(null),
				comunicado.isPresent(), comunicado.map(DadosComunicado::urgente).orElse(false),
				comunicado.map(DadosComunicado::fixado).orElse(false), destinatarios, leituras);
	}

	@Override
	protected Postagem paraAgregado(PostagemJpa jpa) {
		Objects.requireNonNull(jpa);
		var identificador = new PostagemIdentificador(Objects.requireNonNull(jpa.getIdentificador()).toString());
		Optional<Anexo> anexo = jpa.getAnexoNome() == null ? Optional.empty()
				: Optional.of(new Anexo(jpa.getAnexoNome(), Objects.requireNonNull(jpa.getAnexoTipo()),
						Objects.requireNonNull(jpa.getAnexoConteudo())));
		Optional<DadosAula> aula = jpa.getAulaData() == null ? Optional.empty()
				: Optional.of(new DadosAula(jpa.getAulaData(), Objects.requireNonNull(jpa.getAulaHorario()),
						new Link(Objects.requireNonNull(jpa.getAulaLink()))));
		Optional<DadosComunicado> comunicado = !jpa.isComunicado() ? Optional.empty()
				: Optional.of(new DadosComunicado(
						jpa.getDestinatarios().stream().map(Email::new).collect(Collectors.toSet()), jpa.isUrgente(),
						jpa.isFixado(), jpa.getLeituras().stream()
								.map(leitura -> new LeituraComunicado(new Email(leitura.getLeitor()), leitura.getLidaEm()))
								.toList()));
		return new Postagem(Optional.of(identificador),
				new SalaIdentificador(Objects.requireNonNull(jpa.getSala().getIdentificador()).toString()),
				new TipoPostagemIdentificador(Objects.requireNonNull(jpa.getTipo().getIdentificador()).toString()),
				jpa.getModelo(), new Email(jpa.getAutor()), jpa.getTitulo(), jpa.getPublicadaEm(),
				Optional.ofNullable(jpa.getEditadaEm()), Optional.ofNullable(jpa.getTexto()),
				Optional.ofNullable(jpa.getLink()).map(Link::new), anexo, aula, comunicado,
				Optional.ofNullable(jpa.getUnidade()));
	}

	@Override
	protected Long paraIdentificadorJpa(PostagemIdentificador identificador) {
		Objects.requireNonNull(identificador);
		return converter(identificador).orElseThrow(() -> new AgregadoInexistenteExcecao(
				PostagemServico.IDENTIFICADOR_INEXISTENTE_MODELO.formatted(identificador)));
	}

	static Optional<Long> converter(PostagemIdentificador identificador) {
		try {
			return Optional.of(Long.valueOf(identificador.toString()));
		} catch (NumberFormatException excecao) {
			return Optional.empty();
		}
	}

	@Override
	public boolean existePorIdentificador(PostagemIdentificador identificador) {
		Objects.requireNonNull(identificador);
		return converter(identificador).isPresent() && super.existePorIdentificador(identificador);
	}
}
