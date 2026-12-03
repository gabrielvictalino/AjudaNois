package br.com.ajudanois.ajudanois.infraestrutura.selecao.inscricao;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import br.com.ajudanois.ajudanois.dominio.Email;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.SalaIdentificador;
import br.com.ajudanois.ajudanois.dominio.selecao.inscricao.Inscricao;
import br.com.ajudanois.ajudanois.dominio.selecao.inscricao.InscricaoIdentificador;
import br.com.ajudanois.ajudanois.dominio.selecao.inscricao.RespostaFormulario;
import br.com.ajudanois.ajudanois.dominio.selecao.inscricao.SituacaoInscricao;
import br.com.ajudanois.ajudanois.dominio.selecao.inscricao.spi.IInscricaoRepositorio;
import br.com.ajudanois.ajudanois.dominio.selecao.processoseletivo.ProcessoSeletivoIdentificador;
import br.com.ajudanois.ajudanois.dominio.selecao.processoseletivo.ProcessoSeletivoServico;
import dev.sauloaraujo.d5.framework.dominio.AgregadoInexistenteExcecao;
import dev.sauloaraujo.d5.framework.infraestrutura.AgregadoRepositorioAbstrato;

public class InscricaoRepositorio extends AgregadoRepositorioAbstrato<InscricaoIdentificador, Inscricao, Long, InscricaoJpa>
		implements IInscricaoRepositorio {
	private final IInscricaoRepositorioJpa repositorioJpa;

	public InscricaoRepositorio(IInscricaoRepositorioJpa repositorioJpa) {
		super(repositorioJpa, ProcessoSeletivoServico.INSCRICAO_INEXISTENTE_MODELO);
		this.repositorioJpa = Objects.requireNonNull(repositorioJpa);
	}

	private static Optional<Long> converter(Object identificador) {
		try {
			return Optional.of(Long.valueOf(identificador.toString()));
		} catch (NumberFormatException excecao) {
			return Optional.empty();
		}
	}

	@Override
	protected InscricaoJpa paraJpa(Inscricao agregado) {
		Objects.requireNonNull(agregado);
		var respostas = new ArrayList<RespostaJpa>();
		for (var resposta : agregado.getRespostas()) {
			for (var valor : resposta.getValores()) {
				respostas.add(new RespostaJpa(resposta.getPergunta(), valor));
			}
		}
		return new InscricaoJpa(agregado.getIdentificador().map(this::paraIdentificadorJpa).orElse(null),
				converter(agregado.getProcesso()).orElseThrow(), agregado.getAluno().toString(),
				agregado.getVersaoFormulario(), agregado.getInscritaEm(), agregado.getSituacao(), respostas,
				agregado.getSalasAlocadas().stream().map(sala -> converter(sala).orElseThrow()).toList());
	}

	@Override
	protected Inscricao paraAgregado(InscricaoJpa jpa) {
		Objects.requireNonNull(jpa);
		var valores = new LinkedHashMap<Integer, List<String>>();
		for (var resposta : jpa.getRespostas()) {
			valores.computeIfAbsent(resposta.getPergunta(), pergunta -> new ArrayList<>()).add(resposta.getValor());
		}
		var respostas = valores.entrySet().stream()
				.map(entrada -> new RespostaFormulario(entrada.getKey(), entrada.getValue())).toList();
		return new Inscricao(
				Optional.of(new InscricaoIdentificador(Objects.requireNonNull(jpa.getIdentificador()).toString())),
				new ProcessoSeletivoIdentificador(jpa.getProcesso().toString()), new Email(jpa.getAluno()),
				jpa.getVersaoFormulario(), respostas, jpa.getInscritaEm(), jpa.getSituacao(),
				jpa.getSalasAlocadas().stream().map(sala -> new SalaIdentificador(sala.toString())).toList());
	}

	@Override
	protected Long paraIdentificadorJpa(InscricaoIdentificador identificador) {
		Objects.requireNonNull(identificador);
		return converter(identificador).orElseThrow(() -> new AgregadoInexistenteExcecao(
				ProcessoSeletivoServico.INSCRICAO_INEXISTENTE_MODELO.formatted(identificador)));
	}

	@Override
	public boolean existePorIdentificador(InscricaoIdentificador identificador) {
		Objects.requireNonNull(identificador);
		return converter(identificador).map(repositorioJpa::existsById).orElse(false);
	}

	@Override
	public boolean existeDoProcesso(ProcessoSeletivoIdentificador processo) {
		Objects.requireNonNull(processo);
		return converter(processo).map(repositorioJpa::existsByProcesso).orElse(false);
	}

	@Override
	public boolean existeCandidatoDoProcesso(ProcessoSeletivoIdentificador processo) {
		Objects.requireNonNull(processo);
		return converter(processo)
				.map(numero -> repositorioJpa.existsByProcessoAndSituacaoNot(numero, SituacaoInscricao.CANCELADA))
				.orElse(false);
	}

	@Override
	public List<Inscricao> candidatosDoProcesso(ProcessoSeletivoIdentificador processo) {
		Objects.requireNonNull(processo);
		return converter(processo)
				.map(numero -> repositorioJpa.candidatos(numero, SituacaoInscricao.CANCELADA).stream()
						.map(this::paraAgregado).toList())
				.orElse(List.of());
	}
}
