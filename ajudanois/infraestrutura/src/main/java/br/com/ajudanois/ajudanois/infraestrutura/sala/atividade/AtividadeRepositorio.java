package br.com.ajudanois.ajudanois.infraestrutura.sala.atividade;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import br.com.ajudanois.ajudanois.dominio.Email;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.SalaIdentificador;
import br.com.ajudanois.ajudanois.dominio.sala.atividade.Atividade;
import br.com.ajudanois.ajudanois.dominio.sala.atividade.AtividadeIdentificador;
import br.com.ajudanois.ajudanois.dominio.sala.atividade.AtividadeServico;
import br.com.ajudanois.ajudanois.dominio.sala.atividade.Questao;
import br.com.ajudanois.ajudanois.dominio.sala.atividade.RegraAtraso;
import br.com.ajudanois.ajudanois.infraestrutura.sala.entrega.IEntregaRepositorioJpa;
import br.com.ajudanois.ajudanois.dominio.sala.atividade.spi.IAtividadeRepositorio;
import dev.sauloaraujo.d5.framework.dominio.AgregadoInexistenteExcecao;
import dev.sauloaraujo.d5.framework.infraestrutura.AgregadoRepositorioAbstrato;

public class AtividadeRepositorio
		extends AgregadoRepositorioAbstrato<AtividadeIdentificador, Atividade, Long, AtividadeJpa>
		implements IAtividadeRepositorio {
	private final IAtividadeRepositorioJpa repositorioJpa;
	private final IEntregaRepositorioJpa entregaRepositorioJpa;

	public AtividadeRepositorio(IAtividadeRepositorioJpa repositorioJpa, IEntregaRepositorioJpa entregaRepositorioJpa) {
		super(repositorioJpa, AtividadeServico.IDENTIFICADOR_INEXISTENTE_MODELO);
		this.repositorioJpa = Objects.requireNonNull(repositorioJpa);
		this.entregaRepositorioJpa = Objects.requireNonNull(entregaRepositorioJpa);
	}

	static Optional<Long> converter(String identificador) {
		try {
			return Optional.of(Long.valueOf(identificador));
		} catch (NumberFormatException excecao) {
			return Optional.empty();
		}
	}

	private static Long sala(SalaIdentificador sala) {
		return converter(sala.toString()).orElseThrow(
				() -> new AgregadoInexistenteExcecao(AtividadeServico.SALA_INEXISTENTE_MODELO.formatted(sala)));
	}

	@Override
	protected AtividadeJpa paraJpa(Atividade agregado) {
		Objects.requireNonNull(agregado);
		var identificador = agregado.getIdentificador().map(this::paraIdentificadorJpa).orElse(null);
		var questoes = new ArrayList<QuestaoJpa>();
		var opcoes = new ArrayList<OpcaoJpa>();
		for (var iterador = agregado.percorrerQuestoes(); iterador.hasNext();) {
			var atual = iterador.next();
			var questao = atual.questao();
			questoes.add(new QuestaoJpa(questao.getEnunciado(), questao.getTipo(), questao.getPontos()));
			for (var indice = 0; indice < questao.getOpcoes().size(); indice++) {
				opcoes.add(new OpcaoJpa(atual.indice(), questao.getOpcoes().get(indice),
						questao.getGabarito().contains(indice)));
			}
		}
		var atraso = agregado.getAtraso();
		return new AtividadeJpa(identificador, sala(agregado.getSala()), agregado.getAutor().toString(),
				agregado.getTitulo(), agregado.getInstrucoes().orElse(null), agregado.getPrazo(), atraso.aceita(),
				atraso.penalidade(), atraso.percentualPorDia().orElse(null), atraso.notaMaxima().orElse(null),
				atraso.prazoFinal().orElse(null), agregado.getPublicadaEm(), agregado.getEditadaEm().orElse(null),
				questoes, opcoes);
	}

	@Override
	protected Atividade paraAgregado(AtividadeJpa jpa) {
		Objects.requireNonNull(jpa);
		var identificador = new AtividadeIdentificador(Objects.requireNonNull(jpa.getIdentificador()).toString());
		var questoes = new ArrayList<Questao>();
		for (var indice = 0; indice < jpa.getQuestoes().size(); indice++) {
			var questao = jpa.getQuestoes().get(indice);
			var opcoes = new ArrayList<String>();
			var gabarito = new HashSet<Integer>();
			for (var opcao : jpa.getOpcoes()) {
				if (opcao.getQuestao() == indice) {
					if (opcao.isCorreta()) {
						gabarito.add(opcoes.size());
					}
					opcoes.add(opcao.getTexto());
				}
			}
			questoes.add(new Questao(questao.getEnunciado(), questao.getTipo(), questao.getPontos(), opcoes, gabarito));
		}
		var atraso = new RegraAtraso(jpa.isAceitaAtraso(), jpa.getPenalidade(),
				Optional.ofNullable(jpa.getPercentualPorDia()), Optional.ofNullable(jpa.getNotaMaxima()),
				Optional.ofNullable(jpa.getPrazoFinal()));
		return new Atividade(Optional.of(identificador), new SalaIdentificador(jpa.getSala().toString()),
				new Email(jpa.getAutor()), jpa.getTitulo(), Optional.ofNullable(jpa.getInstrucoes()), jpa.getPrazo(),
				questoes, atraso, jpa.getPublicadaEm(), Optional.ofNullable(jpa.getEditadaEm()));
	}

	@Override
	protected Long paraIdentificadorJpa(AtividadeIdentificador identificador) {
		Objects.requireNonNull(identificador);
		return converter(identificador.toString()).orElseThrow(() -> new AgregadoInexistenteExcecao(
				AtividadeServico.IDENTIFICADOR_INEXISTENTE_MODELO.formatted(identificador)));
	}

	@Override
	public boolean existePorIdentificador(AtividadeIdentificador identificador) {
		Objects.requireNonNull(identificador);
		return converter(identificador.toString()).map(repositorioJpa::existsById).orElse(false);
	}

	@Override
	public boolean possuiEntrega(AtividadeIdentificador atividade) {
		Objects.requireNonNull(atividade);
		return converter(atividade.toString()).map(entregaRepositorioJpa::existsByAtividade).orElse(false);
	}

	@Override
	public boolean possuiEntregaAtrasada(AtividadeIdentificador atividade) {
		Objects.requireNonNull(atividade);
		return converter(atividade.toString()).map(repositorioJpa::possuiEntregaAtrasada).orElse(false);
	}

	@Override
	public boolean possuiEntregaDe(AtividadeIdentificador atividade, Email aluno) {
		Objects.requireNonNull(atividade);
		Objects.requireNonNull(aluno);
		return converter(atividade.toString())
				.map(identificador -> entregaRepositorioJpa.existsByAtividadeAndAluno(identificador, aluno.toString()))
				.orElse(false);
	}

	@Override
	public List<Atividade> listarPorSala(SalaIdentificador sala) {
		Objects.requireNonNull(sala);
		return converter(sala.toString()).map(identificador -> repositorioJpa.findBySalaOrderByPrazoDesc(identificador)
				.stream().map(this::paraAgregado).toList()).orElse(List.of());
	}
}
