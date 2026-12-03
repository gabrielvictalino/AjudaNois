package br.com.ajudanois.ajudanois.aplicacao.sala.entrega;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

import br.com.ajudanois.ajudanois.aplicacao.administrativo.sala.Pessoa;
import br.com.ajudanois.ajudanois.aplicacao.administrativo.sala.spi.ISalaAplicacaoRepositorio;
import br.com.ajudanois.ajudanois.aplicacao.sala.entrega.spi.IEntregaAplicacaoRepositorio;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.Sala;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.spi.ISalaRepositorio;
import br.com.ajudanois.ajudanois.dominio.sala.atividade.AtividadeIdentificador;
import br.com.ajudanois.ajudanois.dominio.sala.atividade.AtividadeServico;
import br.com.ajudanois.ajudanois.dominio.sala.atividade.spi.IAtividadeRepositorio;
import br.com.ajudanois.ajudanois.dominio.sala.entrega.ArquivoPdf;
import br.com.ajudanois.ajudanois.dominio.sala.entrega.Entrega;
import br.com.ajudanois.ajudanois.dominio.sala.entrega.EntregaAutorizacoes;
import br.com.ajudanois.ajudanois.dominio.sala.entrega.EntregaIdentificador;
import br.com.ajudanois.ajudanois.dominio.sala.entrega.EntregaServico;
import dev.sauloaraujo.d5.framework.aplicacao.IConsultaResultado;
import dev.sauloaraujo.d5.framework.aplicacao.impl.AgregadoAplicacaoServicoAbstrato;
import dev.sauloaraujo.d5.framework.dominio.AgregadoInexistenteExcecao;
import dev.sauloaraujo.d5.framework.dominio.spi.NaoAutorizadoExcecao;

/** Consultas da F05 sobre as entregas: a página da entrega (RN013 e RN015) e o PDF enviado. */
public final class EntregaAplicacaoServico extends AgregadoAplicacaoServicoAbstrato<EntregaIdentificador, Entrega,
		EntregaAutorizacoes, EntregaProjecao, EntregaConsulta> {
	public static final String ATIVIDADE_OBRIGATORIA = "Informe a atividade";
	public static final String SEM_ARQUIVO = "A questão %d não tem PDF enviado";

	private final IEntregaAplicacaoRepositorio repositorio;
	private final EntregaServico servico;
	private final AtividadeServico atividadeServico;
	private final IAtividadeRepositorio atividadeRepositorio;
	private final ISalaRepositorio salaRepositorio;
	private final ISalaAplicacaoRepositorio salaAplicacaoRepositorio;

	public EntregaAplicacaoServico(IEntregaAplicacaoRepositorio repositorio, EntregaServico servico,
			AtividadeServico atividadeServico, IAtividadeRepositorio atividadeRepositorio,
			ISalaRepositorio salaRepositorio, ISalaAplicacaoRepositorio salaAplicacaoRepositorio) {
		super(repositorio, servico);
		this.repositorio = Objects.requireNonNull(repositorio);
		this.servico = Objects.requireNonNull(servico);
		this.atividadeServico = Objects.requireNonNull(atividadeServico);
		this.atividadeRepositorio = Objects.requireNonNull(atividadeRepositorio);
		this.salaRepositorio = Objects.requireNonNull(salaRepositorio);
		this.salaAplicacaoRepositorio = Objects.requireNonNull(salaAplicacaoRepositorio);
	}

	/** Entregas da atividade, só para quem gerencia (RN012). */
	@Override
	public IConsultaResultado<EntregaProjecao> pesquisar(EntregaConsulta consulta) {
		Objects.requireNonNull(consulta);
		var atividade = consulta.getAtividade().filter(texto -> !texto.isBlank())
				.orElseThrow(() -> new IllegalArgumentException(ATIVIDADE_OBRIGATORIA));
		if (!atividadeServico.criarAutorizacoes(Optional.of(new AtividadeIdentificador(atividade))).getGerenciar()) {
			throw new NaoAutorizadoExcecao("Ação não autorizada");
		}
		return repositorio.pesquisar(consulta);
	}

	/** Página da entrega (RN007, RN013 e RN015). */
	public EntregaDetalhes visualizar(EntregaIdentificador identificador) {
		Objects.requireNonNull(identificador);
		var entrega = servico.buscar(identificador);
		var autorizacoes = servico.criarAutorizacoes(Optional.of(identificador));
		var comGabarito = autorizacoes.getCorrigir();
		var atividade = atividadeRepositorio.buscarPorIdentificador(entrega.getAtividade());
		var nomeSala = Optional.of(atividade.getSala()).filter(salaRepositorio::existePorIdentificador)
				.map(salaRepositorio::buscarPorIdentificador).map(Sala::getNome).orElse("Sala excluída");
		var nomes = salaAplicacaoRepositorio.nomes(List.of(entrega.getAluno().toString()));
		var aluno = new Pessoa(entrega.getAluno().toString(),
				nomes.getOrDefault(entrega.getAluno().toString(), entrega.getAluno().toString()));
		var respostas = new ArrayList<RespostaDetalhe>();
		for (var iterador = atividade.percorrerQuestoes(); iterador.hasNext();) {
			var atual = iterador.next();
			var questao = atual.questao();
			var resposta = entrega.getRespostas().get(atual.indice());
			respostas.add(new RespostaDetalhe(atual.numero(), questao.getEnunciado(), questao.getTipo(),
					questao.getPontos(), questao.getOpcoes(), comGabarito ? questao.getGabarito() : Set.of(),
					resposta.marcadas(), resposta.texto(), resposta.arquivo().map(ArquivoPdf::nome),
					resposta.arquivo().map(ArquivoPdf::tamanhoEmBytes), resposta.pontos()));
		}
		return new EntregaDetalhes(identificador, entrega.getAtividade(), atividade.getTitulo(), atividade.getSala(),
				nomeSala, aluno, atividade.getPrazo(), entrega.getEntregueEm(),
				atividade.atrasada(entrega.getEntregueEm()), entrega.situacao(), atividade.getAtraso(),
				atividade.totalPontos(), entrega.pontosObtidos(), entrega.nota(atividade), entrega.getComentario(),
				entrega.getCorrigidaEm(), respostas, autorizacoes);
	}

	/** O PDF enviado numa questão (número começando em 1), para quem pode ver a entrega. */
	public ArquivoPdf arquivo(EntregaIdentificador identificador, int questao) {
		Objects.requireNonNull(identificador);
		var entrega = servico.buscar(identificador);
		if (questao < 1 || questao > entrega.getRespostas().size()) {
			throw new AgregadoInexistenteExcecao(SEM_ARQUIVO.formatted(questao));
		}
		return entrega.getRespostas().get(questao - 1).arquivo()
				.orElseThrow(() -> new AgregadoInexistenteExcecao(SEM_ARQUIVO.formatted(questao)));
	}
}
