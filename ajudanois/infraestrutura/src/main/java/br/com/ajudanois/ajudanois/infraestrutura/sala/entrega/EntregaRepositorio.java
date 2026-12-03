package br.com.ajudanois.ajudanois.infraestrutura.sala.entrega;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import br.com.ajudanois.ajudanois.dominio.Email;
import br.com.ajudanois.ajudanois.dominio.sala.atividade.AtividadeIdentificador;
import br.com.ajudanois.ajudanois.dominio.sala.entrega.ArquivoPdf;
import br.com.ajudanois.ajudanois.dominio.sala.entrega.Entrega;
import br.com.ajudanois.ajudanois.dominio.sala.entrega.EntregaIdentificador;
import br.com.ajudanois.ajudanois.dominio.sala.entrega.EntregaServico;
import br.com.ajudanois.ajudanois.dominio.sala.entrega.RespostaQuestao;
import br.com.ajudanois.ajudanois.dominio.sala.entrega.spi.IEntregaRepositorio;
import dev.sauloaraujo.d5.framework.dominio.AgregadoInexistenteExcecao;
import dev.sauloaraujo.d5.framework.infraestrutura.AgregadoRepositorioAbstrato;

public class EntregaRepositorio extends AgregadoRepositorioAbstrato<EntregaIdentificador, Entrega, Long, EntregaJpa>
		implements IEntregaRepositorio {
	private final IEntregaRepositorioJpa repositorioJpa;

	public EntregaRepositorio(IEntregaRepositorioJpa repositorioJpa) {
		super(repositorioJpa, EntregaServico.IDENTIFICADOR_INEXISTENTE_MODELO);
		this.repositorioJpa = Objects.requireNonNull(repositorioJpa);
	}

	static Optional<Long> converter(String identificador) {
		try {
			return Optional.of(Long.valueOf(identificador));
		} catch (NumberFormatException excecao) {
			return Optional.empty();
		}
	}

	@Override
	protected EntregaJpa paraJpa(Entrega agregado) {
		Objects.requireNonNull(agregado);
		var identificador = agregado.getIdentificador().map(this::paraIdentificadorJpa).orElse(null);
		var respostas = new ArrayList<RespostaJpa>();
		var marcadas = new ArrayList<MarcadaJpa>();
		for (var indice = 0; indice < agregado.getRespostas().size(); indice++) {
			var resposta = agregado.getRespostas().get(indice);
			respostas.add(new RespostaJpa(resposta.texto().orElse(null),
					resposta.arquivo().map(ArquivoPdf::nome).orElse(null),
					resposta.arquivo().map(ArquivoPdf::conteudo).orElse(null), resposta.pontos().orElse(null)));
			for (var opcao : resposta.marcadas()) {
				marcadas.add(new MarcadaJpa(indice, opcao));
			}
		}
		var atividade = converter(agregado.getAtividade().toString()).orElseThrow();
		return new EntregaJpa(identificador, atividade, agregado.getAluno().toString(), agregado.getEntregueEm(),
				agregado.getComentario().orElse(null), agregado.getCorrigidaEm().orElse(null), respostas, marcadas);
	}

	@Override
	protected Entrega paraAgregado(EntregaJpa jpa) {
		Objects.requireNonNull(jpa);
		var identificador = new EntregaIdentificador(Objects.requireNonNull(jpa.getIdentificador()).toString());
		var respostas = new ArrayList<RespostaQuestao>();
		for (var indice = 0; indice < jpa.getRespostas().size(); indice++) {
			var resposta = jpa.getRespostas().get(indice);
			var marcadas = new HashSet<Integer>();
			for (var marcada : jpa.getMarcadas()) {
				if (marcada.getQuestao() == indice) {
					marcadas.add(marcada.getOpcao());
				}
			}
			var conteudo = resposta.getArquivo();
			var arquivo = conteudo == null ? Optional.<ArquivoPdf>empty()
					: Optional.of(new ArquivoPdf(Objects.requireNonNullElse(resposta.getArquivoNome(), "resposta.pdf"),
							conteudo));
			respostas.add(new RespostaQuestao(Optional.ofNullable(resposta.getTexto()), marcadas, arquivo,
					Optional.<BigDecimal>ofNullable(resposta.getPontos())));
		}
		return new Entrega(Optional.of(identificador), new AtividadeIdentificador(jpa.getAtividade().toString()),
				new Email(jpa.getAluno()), jpa.getEntregueEm(), respostas, Optional.ofNullable(jpa.getComentario()),
				Optional.ofNullable(jpa.getCorrigidaEm()));
	}

	@Override
	protected Long paraIdentificadorJpa(EntregaIdentificador identificador) {
		Objects.requireNonNull(identificador);
		return converter(identificador.toString()).orElseThrow(() -> new AgregadoInexistenteExcecao(
				EntregaServico.IDENTIFICADOR_INEXISTENTE_MODELO.formatted(identificador)));
	}

	@Override
	public boolean existePorIdentificador(EntregaIdentificador identificador) {
		Objects.requireNonNull(identificador);
		return converter(identificador.toString()).map(repositorioJpa::existsById).orElse(false);
	}

	@Override
	public Optional<Entrega> buscarPorAtividadeEAluno(AtividadeIdentificador atividade, Email aluno) {
		Objects.requireNonNull(atividade);
		Objects.requireNonNull(aluno);
		return converter(atividade.toString())
				.flatMap(identificador -> repositorioJpa.findByAtividadeAndAluno(identificador, aluno.toString()))
				.map(this::paraAgregado);
	}

	@Override
	public List<Entrega> listarPorAtividade(AtividadeIdentificador atividade) {
		Objects.requireNonNull(atividade);
		return converter(atividade.toString()).map(identificador -> repositorioJpa
				.findByAtividadeOrderByEntregueEm(identificador).stream().map(this::paraAgregado).toList())
				.orElse(List.of());
	}
}
