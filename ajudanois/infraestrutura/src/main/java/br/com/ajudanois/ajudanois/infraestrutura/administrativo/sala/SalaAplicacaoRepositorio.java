package br.com.ajudanois.ajudanois.infraestrutura.administrativo.sala;

import java.time.LocalDate;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import br.com.ajudanois.ajudanois.aplicacao.administrativo.sala.ConvitePendente;
import br.com.ajudanois.ajudanois.aplicacao.administrativo.sala.SalaAba;
import br.com.ajudanois.ajudanois.aplicacao.administrativo.sala.SalaConsulta;
import br.com.ajudanois.ajudanois.aplicacao.administrativo.sala.SalaOrdenacao;
import br.com.ajudanois.ajudanois.aplicacao.administrativo.sala.SalaProjecao;
import br.com.ajudanois.ajudanois.aplicacao.administrativo.sala.spi.ISalaAplicacaoRepositorio;
import br.com.ajudanois.ajudanois.dominio.administrativo.materia.Materia;
import br.com.ajudanois.ajudanois.dominio.administrativo.materia.MateriaIdentificador;
import br.com.ajudanois.ajudanois.dominio.administrativo.materia.spi.IMateriaRepositorio;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.SituacaoConvite;
import dev.sauloaraujo.d5.framework.infraestrutura.AgregadoAplicacaoRepositorioAbstrato;

public class SalaAplicacaoRepositorio
		extends AgregadoAplicacaoRepositorioAbstrato<SalaProjecao, SalaOrdenacao, SalaConsulta>
		implements ISalaAplicacaoRepositorio {
	private final ISalaRepositorioJpa repositorioJpa;
	private final IMateriaRepositorio materiaRepositorio;

	public SalaAplicacaoRepositorio(ISalaRepositorioJpa repositorioJpa, IMateriaRepositorio materiaRepositorio) {
		this.repositorioJpa = Objects.requireNonNull(repositorioJpa);
		this.materiaRepositorio = Objects.requireNonNull(materiaRepositorio);
	}

	@Override
	protected Page<SalaProjecao> pesquisar(SalaConsulta consulta, Pageable pageable) {
		Objects.requireNonNull(consulta);
		Objects.requireNonNull(pageable);
		var aba = consulta.getAba();
		// Quem não é coordenador nunca vê as excluídas (RN012), nem pedindo a aba.
		var excluidas = aba.filter(SalaAba.EXCLUIDAS::equals).isPresent() && consulta.getParticipante().isEmpty();
		var semResultado = aba.filter(SalaAba.EXCLUIDAS::equals).isPresent() && !excluidas;
		Boolean arquivada = aba.map(valor -> switch (valor) {
		case ATIVAS -> Boolean.FALSE;
		case ARQUIVADAS -> Boolean.TRUE;
		case EXCLUIDAS -> null;
		}).orElse(null);
		var termo = paraLike(consulta.getTermo().map(texto -> texto.toLowerCase(java.util.Locale.ROOT)));
		if (semResultado) {
			return Page.empty(pageable);
		}
		return repositorioJpa.pesquisar(termo, excluidas, arquivada, consulta.getParticipante().orElse(null),
				pageable);
	}

	@Override
	protected String paraPropriedadeOrdenacao(SalaOrdenacao ordenacao) {
		Objects.requireNonNull(ordenacao);
		return switch (ordenacao) {
		case NOME -> "nome";
		case MATERIA -> "materia";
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
	public List<ConvitePendente> convitesPendentes(String aluno, LocalDate enviadosDesde) {
		Objects.requireNonNull(aluno);
		Objects.requireNonNull(enviadosDesde);
		return repositorioJpa.convitesPendentes(aluno, SituacaoConvite.PENDENTE, enviadosDesde);
	}

	@Override
	public List<Materia> materiasAtivas() {
		return repositorioJpa.materiasAtivas().stream()
				.map(identificador -> materiaRepositorio.buscarPorIdentificador(
						new MateriaIdentificador(identificador.toString())))
				.toList();
	}
}
