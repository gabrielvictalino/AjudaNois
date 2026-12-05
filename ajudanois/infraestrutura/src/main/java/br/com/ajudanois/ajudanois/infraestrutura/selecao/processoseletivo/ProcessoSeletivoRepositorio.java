package br.com.ajudanois.ajudanois.infraestrutura.selecao.processoseletivo;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import br.com.ajudanois.ajudanois.dominio.Email;
import br.com.ajudanois.ajudanois.dominio.administrativo.materia.MateriaIdentificador;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.SalaIdentificador;
import br.com.ajudanois.ajudanois.dominio.selecao.historico.Semestre;
import br.com.ajudanois.ajudanois.dominio.selecao.processoseletivo.Formulario;
import br.com.ajudanois.ajudanois.dominio.selecao.processoseletivo.PeriodoInscricao;
import br.com.ajudanois.ajudanois.dominio.selecao.processoseletivo.Pergunta;
import br.com.ajudanois.ajudanois.dominio.selecao.processoseletivo.ProcessoSeletivo;
import br.com.ajudanois.ajudanois.dominio.selecao.processoseletivo.ProcessoSeletivoIdentificador;
import br.com.ajudanois.ajudanois.dominio.selecao.processoseletivo.ProcessoSeletivoServico;
import br.com.ajudanois.ajudanois.dominio.selecao.processoseletivo.spi.IProcessoSeletivoRepositorio;
import dev.sauloaraujo.d5.framework.dominio.AgregadoInexistenteExcecao;
import dev.sauloaraujo.d5.framework.infraestrutura.AgregadoRepositorioAbstrato;

public class ProcessoSeletivoRepositorio
		extends AgregadoRepositorioAbstrato<ProcessoSeletivoIdentificador, ProcessoSeletivo, Long, ProcessoSeletivoJpa>
		implements IProcessoSeletivoRepositorio {
	private final IProcessoSeletivoRepositorioJpa repositorioJpa;

	public ProcessoSeletivoRepositorio(IProcessoSeletivoRepositorioJpa repositorioJpa) {
		super(repositorioJpa, ProcessoSeletivoServico.IDENTIFICADOR_INEXISTENTE_MODELO);
		this.repositorioJpa = Objects.requireNonNull(repositorioJpa);
	}

	static Optional<Long> converter(Object identificador) {
		try {
			return Optional.of(Long.valueOf(identificador.toString()));
		} catch (NumberFormatException excecao) {
			return Optional.empty();
		}
	}

	private static Long numero(Object identificador) {
		return converter(identificador).orElseThrow(
				() -> new IllegalArgumentException("Identificador inválido: " + identificador));
	}

	@Override
	protected ProcessoSeletivoJpa paraJpa(ProcessoSeletivo agregado) {
		Objects.requireNonNull(agregado);
		var identificador = agregado.getIdentificador().map(this::paraIdentificadorJpa).orElse(null);
		var perguntas = new ArrayList<PerguntaJpa>();
		var opcoes = new ArrayList<OpcaoJpa>();
		for (var iterador = agregado.getFormulario().iterator(); iterador.hasNext();) {
			var pergunta = iterador.next();
			perguntas.add(new PerguntaJpa(pergunta.getEnunciado(), pergunta.getTipo(), pergunta.isObrigatoria()));
			for (var opcao : pergunta.getOpcoes()) {
				opcoes.add(new OpcaoJpa(iterador.getNumero(), opcao));
			}
		}
		return new ProcessoSeletivoJpa(identificador, agregado.getTitulo(), numero(agregado.getMateria()),
				agregado.getSemestre().toString(), agregado.getVagas(), agregado.getInscricoes().getInicio(),
				agregado.getInscricoes().getFim(), agregado.getNotaMinima().orElse(null),
				agregado.getDescricao().orElse(null), agregado.getFormulario().getVersao(),
				agregado.getResponsavel().toString(), agregado.isCancelado(), agregado.isFinalizado(),
				agregado.isInscricoesFinalizadas(), agregado.getSalas().stream().map(ProcessoSeletivoRepositorio::numero).toList(), perguntas, opcoes);
	}

	@Override
	protected ProcessoSeletivo paraAgregado(ProcessoSeletivoJpa jpa) {
		Objects.requireNonNull(jpa);
		var perguntas = new ArrayList<Pergunta>();
		for (var indice = 0; indice < jpa.getPerguntas().size(); indice++) {
			var numero = indice + 1;
			var pergunta = jpa.getPerguntas().get(indice);
			var opcoes = jpa.getOpcoes().stream().filter(opcao -> opcao.getPergunta() == numero)
					.map(OpcaoJpa::getTexto).toList();
			perguntas.add(new Pergunta(pergunta.getEnunciado(), pergunta.getTipo(), pergunta.isObrigatoria(), opcoes));
		}
		List<SalaIdentificador> salas = jpa.getSalas().stream()
				.map(sala -> new SalaIdentificador(sala.toString())).toList();
		return new ProcessoSeletivo(
				Optional.of(new ProcessoSeletivoIdentificador(Objects.requireNonNull(jpa.getIdentificador()).toString())),
				jpa.getTitulo(), new MateriaIdentificador(jpa.getMateria().toString()), Semestre.ler(jpa.getSemestre()),
				jpa.getVagas(), new PeriodoInscricao(jpa.getInicio(), jpa.getFim()), salas,
				Optional.ofNullable(jpa.getNotaMinima()), Optional.ofNullable(jpa.getDescricao()),
				new Formulario(jpa.getVersaoFormulario(), perguntas), new Email(jpa.getResponsavel()), jpa.isCancelado(),
				jpa.isFinalizado(), jpa.isInscricoesFinalizadas());
	}

	@Override
	protected Long paraIdentificadorJpa(ProcessoSeletivoIdentificador identificador) {
		Objects.requireNonNull(identificador);
		return converter(identificador).orElseThrow(() -> new AgregadoInexistenteExcecao(
				ProcessoSeletivoServico.IDENTIFICADOR_INEXISTENTE_MODELO.formatted(identificador)));
	}

	@Override
	public boolean existePorIdentificador(ProcessoSeletivoIdentificador identificador) {
		Objects.requireNonNull(identificador);
		return converter(identificador).map(repositorioJpa::existsById).orElse(false);
	}

	@Override
	public long contar() {
		return repositorioJpa.count();
	}
}
