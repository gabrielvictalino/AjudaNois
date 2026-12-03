package br.com.ajudanois.ajudanois.infraestrutura.selecao.processoseletivo;

import java.time.LocalDate;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

import org.jspecify.annotations.Nullable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import br.com.ajudanois.ajudanois.aplicacao.selecao.processoseletivo.ProcessoSeletivoConsulta;
import br.com.ajudanois.ajudanois.aplicacao.selecao.processoseletivo.ProcessoSeletivoOrdenacao;
import br.com.ajudanois.ajudanois.aplicacao.selecao.processoseletivo.ProcessoSeletivoProjecao;
import br.com.ajudanois.ajudanois.aplicacao.selecao.processoseletivo.spi.IProcessoSeletivoAplicacaoRepositorio;
import br.com.ajudanois.ajudanois.dominio.administrativo.materia.Materia;
import br.com.ajudanois.ajudanois.dominio.administrativo.materia.MateriaIdentificador;
import br.com.ajudanois.ajudanois.dominio.administrativo.materia.spi.IMateriaRepositorio;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.Sala;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.SalaIdentificador;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.spi.ISalaRepositorio;
import br.com.ajudanois.ajudanois.dominio.selecao.inscricao.SituacaoInscricao;
import br.com.ajudanois.ajudanois.dominio.selecao.processoseletivo.SituacaoProcesso;
import dev.sauloaraujo.d5.framework.infraestrutura.AgregadoAplicacaoRepositorioAbstrato;

public class ProcessoSeletivoAplicacaoRepositorio extends
		AgregadoAplicacaoRepositorioAbstrato<ProcessoSeletivoProjecao, ProcessoSeletivoOrdenacao, ProcessoSeletivoConsulta>
		implements IProcessoSeletivoAplicacaoRepositorio {
	private final IProcessoSeletivoRepositorioJpa repositorioJpa;
	private final IMateriaRepositorio materiaRepositorio;
	private final ISalaRepositorio salaRepositorio;

	public ProcessoSeletivoAplicacaoRepositorio(IProcessoSeletivoRepositorioJpa repositorioJpa,
			IMateriaRepositorio materiaRepositorio, ISalaRepositorio salaRepositorio) {
		this.repositorioJpa = Objects.requireNonNull(repositorioJpa);
		this.materiaRepositorio = Objects.requireNonNull(materiaRepositorio);
		this.salaRepositorio = Objects.requireNonNull(salaRepositorio);
	}

	/** Filtros das datas que dão cada situação (RN003). */
	private record Filtro(@Nullable Boolean cancelado, @Nullable Boolean finalizado, @Nullable LocalDate inicioDepoisDe,
			@Nullable LocalDate inicioAte, @Nullable LocalDate fimDesde, @Nullable LocalDate fimAntesDe) {
	}

	private static Filtro filtro(Optional<SituacaoProcesso> situacao, LocalDate hoje) {
		if (situacao.isEmpty()) {
			return new Filtro(null, null, null, null, null, null);
		}
		return switch (situacao.get()) {
		case AGENDADO -> new Filtro(false, false, hoje, null, null, null);
		case INSCRICOES_ABERTAS -> new Filtro(false, false, null, hoje, hoje, null);
		case EM_AVALIACAO -> new Filtro(false, false, null, null, null, hoje);
		case FINALIZADO -> new Filtro(null, true, null, null, null, null);
		case CANCELADO -> new Filtro(true, null, null, null, null, null);
		};
	}

	private Page<ProcessoSeletivoProjecao> pesquisar(Optional<String> termo, Optional<String> professor,
			Optional<SituacaoProcesso> situacao, LocalDate hoje, Pageable pageable) {
		var filtro = filtro(situacao, hoje);
		return repositorioJpa.pesquisar(paraLike(termo.map(texto -> texto.toLowerCase(Locale.ROOT))),
				professor.orElse(null), filtro.cancelado(), filtro.finalizado(), filtro.inicioDepoisDe(),
				filtro.inicioAte(), filtro.fimDesde(), filtro.fimAntesDe(), SituacaoInscricao.CANCELADA,
				SituacaoInscricao.APROVADA, pageable);
	}

	@Override
	protected Page<ProcessoSeletivoProjecao> pesquisar(ProcessoSeletivoConsulta consulta, Pageable pageable) {
		Objects.requireNonNull(consulta);
		Objects.requireNonNull(pageable);
		return pesquisar(consulta.getTermo(), consulta.getProfessor(), consulta.getSituacao(), LocalDate.now(),
				pageable);
	}

	@Override
	protected String paraPropriedadeOrdenacao(ProcessoSeletivoOrdenacao ordenacao) {
		Objects.requireNonNull(ordenacao);
		return switch (ordenacao) {
		case TITULO -> "titulo";
		case INICIO -> "inicio";
		};
	}

	@Override
	public Map<String, String> nomes(Collection<String> emails) {
		Objects.requireNonNull(emails);
		var nomes = new HashMap<String, String>();
		if (!emails.isEmpty()) {
			for (var linha : repositorioJpa.nomes(emails)) {
				nomes.put((String) linha[0], (String) linha[1]);
			}
		}
		return nomes;
	}

	@Override
	public List<ProcessoSeletivoProjecao> abertos(LocalDate hoje) {
		Objects.requireNonNull(hoje);
		return pesquisar(Optional.empty(), Optional.empty(), Optional.of(SituacaoProcesso.INSCRICOES_ABERTAS), hoje,
				PageRequest.of(0, 1000, Sort.by("fim"))).getContent();
	}

	@Override
	public List<Materia> materiasAtivas() {
		return repositorioJpa.materiasAtivas().stream().map(
				identificador -> materiaRepositorio.buscarPorIdentificador(new MateriaIdentificador(identificador.toString())))
				.toList();
	}

	@Override
	public List<Sala> salasAtivas() {
		return repositorioJpa.salasAtivas().stream()
				.map(identificador -> salaRepositorio.buscarPorIdentificador(new SalaIdentificador(identificador.toString())))
				.toList();
	}
}
