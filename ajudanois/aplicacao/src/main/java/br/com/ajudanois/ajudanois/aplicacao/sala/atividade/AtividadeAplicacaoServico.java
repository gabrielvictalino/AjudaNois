package br.com.ajudanois.ajudanois.aplicacao.sala.atividade;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

import br.com.ajudanois.ajudanois.aplicacao.administrativo.sala.Pessoa;
import br.com.ajudanois.ajudanois.aplicacao.administrativo.sala.spi.ISalaAplicacaoRepositorio;
import br.com.ajudanois.ajudanois.aplicacao.sala.atividade.spi.IAtividadeAplicacaoRepositorio;
import br.com.ajudanois.ajudanois.dominio.Email;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.Sala;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.SalaIdentificador;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.SituacaoSala;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.spi.ISalaRepositorio;
import br.com.ajudanois.ajudanois.dominio.sala.atividade.Atividade;
import br.com.ajudanois.ajudanois.dominio.sala.atividade.AtividadeAutorizacoes;
import br.com.ajudanois.ajudanois.dominio.sala.atividade.AtividadeIdentificador;
import br.com.ajudanois.ajudanois.dominio.sala.atividade.AtividadeServico;
import br.com.ajudanois.ajudanois.dominio.sala.atividade.Nota;
import br.com.ajudanois.ajudanois.dominio.sala.atividade.spi.IAtividadeRepositorio;
import br.com.ajudanois.ajudanois.dominio.sala.entrega.Entrega;
import br.com.ajudanois.ajudanois.dominio.sala.entrega.EntregaServico;
import br.com.ajudanois.ajudanois.dominio.sala.entrega.SituacaoEntrega;
import br.com.ajudanois.ajudanois.dominio.sala.entrega.spi.IEntregaRepositorio;
import dev.sauloaraujo.d5.framework.aplicacao.IConsultaResultado;
import dev.sauloaraujo.d5.framework.aplicacao.impl.AgregadoAplicacaoServicoAbstrato;
import dev.sauloaraujo.d5.framework.dominio.AgregadoInexistenteExcecao;
import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;
import dev.sauloaraujo.d5.framework.dominio.spi.NaoAutorizadoExcecao;

/**
 * Consultas da F05 para as telas: a aba "Atividades" e o mural (RN014), a página da atividade, a
 * edição (RN009 e RN017) e o acompanhamento das entregas (RN012). O aluno nunca recebe o gabarito
 * nem as notas dos colegas (RN013).
 */
public final class AtividadeAplicacaoServico extends AgregadoAplicacaoServicoAbstrato<AtividadeIdentificador,
		Atividade, AtividadeAutorizacoes, AtividadeProjecao, AtividadeConsulta> {
	public static final String SALA_OBRIGATORIA = "Informe a sala";
	public static final String NAO_AUTORIZADO = "Ação não autorizada";

	private final IAtividadeAplicacaoRepositorio repositorio;
	private final AtividadeServico servico;
	private final EntregaServico entregaServico;
	private final IAtividadeRepositorio atividadeRepositorio;
	private final IEntregaRepositorio entregaRepositorio;
	private final ISalaRepositorio salaRepositorio;
	private final ISalaAplicacaoRepositorio salaAplicacaoRepositorio;
	private final ISegurancaServico segurancaServico;

	public AtividadeAplicacaoServico(IAtividadeAplicacaoRepositorio repositorio, AtividadeServico servico,
			EntregaServico entregaServico, IAtividadeRepositorio atividadeRepositorio,
			IEntregaRepositorio entregaRepositorio, ISalaRepositorio salaRepositorio,
			ISalaAplicacaoRepositorio salaAplicacaoRepositorio, ISegurancaServico segurancaServico) {
		super(repositorio, servico);
		this.repositorio = Objects.requireNonNull(repositorio);
		this.servico = Objects.requireNonNull(servico);
		this.entregaServico = Objects.requireNonNull(entregaServico);
		this.atividadeRepositorio = Objects.requireNonNull(atividadeRepositorio);
		this.entregaRepositorio = Objects.requireNonNull(entregaRepositorio);
		this.salaRepositorio = Objects.requireNonNull(salaRepositorio);
		this.salaAplicacaoRepositorio = Objects.requireNonNull(salaAplicacaoRepositorio);
		this.segurancaServico = Objects.requireNonNull(segurancaServico);
	}

	private Email eu() {
		return new Email(segurancaServico.getUsuario());
	}

	private Sala sala(SalaIdentificador identificador) {
		if (!salaRepositorio.existePorIdentificador(identificador)) {
			throw new AgregadoInexistenteExcecao(AtividadeServico.SALA_INEXISTENTE_MODELO.formatted(identificador));
		}
		return salaRepositorio.buscarPorIdentificador(identificador);
	}

	private Map<String, String> nomes(Collection<Email> emails) {
		return salaAplicacaoRepositorio.nomes(emails.stream().map(Email::toString).toList());
	}

	private static Pessoa pessoa(Email email, Map<String, String> nomes) {
		return new Pessoa(email.toString(), nomes.getOrDefault(email.toString(), email.toString()));
	}

	private static List<QuestaoDetalhe> questoes(Atividade atividade, boolean comGabarito) {
		var questoes = new ArrayList<QuestaoDetalhe>();
		for (var iterador = atividade.percorrerQuestoes(); iterador.hasNext();) {
			var atual = iterador.next();
			var questao = atual.questao();
			questoes.add(new QuestaoDetalhe(atual.numero(), questao.getEnunciado(), questao.getTipo(),
					questao.getPontos(), questao.getOpcoes(), comGabarito ? questao.getGabarito() : Set.of()));
		}
		return questoes;
	}

	private static MinhaEntrega minhaEntrega(Atividade atividade, Entrega entrega) {
		return new MinhaEntrega(entrega.getIdentificador().orElseThrow(), entrega.getEntregueEm(),
				atividade.atrasada(entrega.getEntregueEm()), entrega.nota(atividade));
	}

	/** Pesquisa do D5: as atividades da sala, só para quem gerencia (RN012). */
	@Override
	public IConsultaResultado<AtividadeProjecao> pesquisar(AtividadeConsulta consulta) {
		Objects.requireNonNull(consulta);
		var sala = consulta.getSala().filter(texto -> !texto.isBlank())
				.orElseThrow(() -> new IllegalArgumentException(SALA_OBRIGATORIA));
		if (!servico.gerencia(sala(new SalaIdentificador(sala)))) {
			throw new NaoAutorizadoExcecao(NAO_AUTORIZADO);
		}
		return repositorio.pesquisar(consulta);
	}

	/** Aba "Atividades" e mural (RN012 a RN014): quem gerencia e os alunos da sala. */
	public AtividadesDaSala daSala(SalaIdentificador identificador) {
		Objects.requireNonNull(identificador);
		var sala = sala(identificador);
		var eu = eu();
		var gerencia = servico.gerencia(sala);
		var aluno = sala.ehAluno(eu);
		if (!gerencia && !aluno || sala.getSituacao() == SituacaoSala.EXCLUIDA && !gerencia) {
			throw new NaoAutorizadoExcecao(NAO_AUTORIZADO);
		}
		var agora = servico.agora();
		var resumos = atividadeRepositorio.listarPorSala(identificador).stream().map(atividade -> {
			var id = atividade.getIdentificador().orElseThrow();
			long entregas = 0;
			long aguardando = 0;
			Optional<SituacaoEntrega> minhaSituacao = Optional.empty();
			Optional<MinhaEntrega> minha = Optional.empty();
			if (gerencia) {
				var todas = entregaRepositorio.listarPorAtividade(id);
				entregas = todas.size();
				aguardando = todas.stream().filter(entrega -> !entrega.corrigida()).count();
			} else {
				var entrega = entregaRepositorio.buscarPorAtividadeEAluno(id, eu);
				minhaSituacao = Optional.of(entregaServico.situacao(atividade, entrega));
				minha = entrega.map(registro -> minhaEntrega(atividade, registro));
			}
			return new ResumoAtividade(id, atividade.getTitulo(), atividade.getPrazo(), atividade.getPublicadaEm(),
					atividade.quantidadeQuestoes(), atividade.totalPontos(), atividade.correcaoAutomatica(),
					atividade.getAtraso(), atividade.prazoTerminou(agora), atividade.aceitaEntregaEm(agora), entregas,
					aguardando, minhaSituacao, minha);
		}).toList();
		return new AtividadesDaSala(identificador, sala.getNome(), sala.getSituacao(), gerencia,
				gerencia && sala.getSituacao() == SituacaoSala.ATIVA, sala.getAlunos().size(), resumos);
	}

	/** Página da atividade (RN005 e RN013). */
	public AtividadeDetalhes visualizar(AtividadeIdentificador identificador) {
		Objects.requireNonNull(identificador);
		var atividade = servico.buscar(identificador);
		var autorizacoes = servico.criarAutorizacoes(Optional.of(identificador));
		var gerencia = autorizacoes.getGerenciar();
		var sala = sala(atividade.getSala());
		var eu = eu();
		var agora = servico.agora();
		Optional<SituacaoEntrega> minhaSituacao = Optional.empty();
		Optional<MinhaEntrega> minha = Optional.empty();
		if (!gerencia) {
			var entrega = entregaRepositorio.buscarPorAtividadeEAluno(identificador, eu);
			minhaSituacao = Optional.of(entregaServico.situacao(atividade, entrega));
			minha = entrega.map(registro -> minhaEntrega(atividade, registro));
		}
		var nomes = nomes(List.of(atividade.getAutor()));
		return new AtividadeDetalhes(identificador, atividade.getSala(), sala.getNome(),
				pessoa(atividade.getAutor(), nomes), atividade.getTitulo(), atividade.getInstrucoes(),
				atividade.getPrazo(), atividade.getPublicadaEm(), atividade.getEditadaEm(),
				questoes(atividade, gerencia), atividade.totalPontos(), atividade.correcaoAutomatica(),
				atividade.getAtraso(), atividade.prazoTerminou(agora), atividade.aceitaEntregaEm(agora),
				gerencia && atividadeRepositorio.possuiEntrega(identificador),
				gerencia && atividadeRepositorio.possuiEntregaAtrasada(identificador), minhaSituacao, minha,
				autorizacoes);
	}

	/** Página de edição, com as travas da RN009 e da RN017. */
	public AtividadeEdicao edicao(AtividadeIdentificador identificador) {
		Objects.requireNonNull(identificador);
		var atividade = servico.buscar(identificador);
		if (!servico.criarAutorizacoes(Optional.of(identificador)).getAlterar()) {
			throw new NaoAutorizadoExcecao(NAO_AUTORIZADO);
		}
		var sala = sala(atividade.getSala());
		return new AtividadeEdicao(identificador, atividade.getSala(), sala.getNome(), atividade.getTitulo(),
				atividade.getInstrucoes(), atividade.getPrazo(), questoes(atividade, true), atividade.getAtraso(),
				atividadeRepositorio.possuiEntrega(identificador),
				atividadeRepositorio.possuiEntregaAtrasada(identificador));
	}

	/** RN010 e RN012: alunos da sala (e quem entregou e já saiu), entregas, média e acerto por questão. */
	public AcompanhamentoAtividade acompanhamento(AtividadeIdentificador identificador) {
		Objects.requireNonNull(identificador);
		var atividade = servico.buscar(identificador);
		if (!servico.criarAutorizacoes(Optional.of(identificador)).getGerenciar()) {
			throw new NaoAutorizadoExcecao(NAO_AUTORIZADO);
		}
		var sala = sala(atividade.getSala());
		var entregas = entregaRepositorio.listarPorAtividade(identificador);
		var porAluno = new HashMap<Email, Entrega>();
		entregas.forEach(entrega -> porAluno.put(entrega.getAluno(), entrega));
		var alunos = new LinkedHashSet<>(sala.getAlunos());
		alunos.addAll(porAluno.keySet());
		var nomes = nomes(alunos);

		var linhas = alunos.stream().map(aluno -> {
			var entrega = Optional.ofNullable(porAluno.get(aluno));
			return new AlunoNaAtividade(pessoa(aluno, nomes), entregaServico.situacao(atividade, entrega),
					entrega.filter(registro -> atividade.atrasada(registro.getEntregueEm())).isPresent(),
					entrega.flatMap(Entrega::getIdentificador), entrega.map(Entrega::getEntregueEm),
					entrega.flatMap(registro -> registro.nota(atividade)), sala.ehAluno(aluno));
		}).sorted(Comparator.comparing(AlunoNaAtividade::aluno)).toList();

		var notas = linhas.stream().flatMap(linha -> linha.nota().stream()).map(Nota::valor).toList();
		var media = notas.isEmpty() ? Optional.<BigDecimal>empty()
				: Optional.of(notas.stream().reduce(BigDecimal.ZERO, BigDecimal::add)
						.divide(BigDecimal.valueOf(notas.size()), 2, RoundingMode.HALF_UP));

		var acertos = new ArrayList<AcertoQuestao>();
		for (var iterador = atividade.percorrerQuestoes(); iterador.hasNext();) {
			var atual = iterador.next();
			if (!atual.questao().deMarcar()) {
				continue;
			}
			var certos = entregas.stream()
					.filter(entrega -> atual.questao().acertou(entrega.getRespostas().get(atual.indice()).marcadas()))
					.count();
			var percentual = entregas.isEmpty() ? Optional.<Integer>empty()
					: Optional.of((int) Math.round(certos * 100.0 / entregas.size()));
			acertos.add(new AcertoQuestao(atual.numero(), atual.questao().getEnunciado(), certos, entregas.size(),
					percentual));
		}
		return new AcompanhamentoAtividade(identificador, atividade.getSala(), sala.getNome(), atividade.getTitulo(),
				atividade.getPrazo(), atividade.totalPontos(), linhas, entregas.size(), notas.size(), media, acertos);
	}
}
