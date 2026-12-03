package br.com.ajudanois.ajudanois.infraestrutura.selecao.inscricao;

import java.util.Locale;
import java.util.Objects;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import br.com.ajudanois.ajudanois.aplicacao.selecao.inscricao.InscricaoConsulta;
import br.com.ajudanois.ajudanois.aplicacao.selecao.inscricao.InscricaoOrdenacao;
import br.com.ajudanois.ajudanois.aplicacao.selecao.inscricao.InscricaoProjecao;
import br.com.ajudanois.ajudanois.aplicacao.selecao.inscricao.spi.IInscricaoAplicacaoRepositorio;
import dev.sauloaraujo.d5.framework.infraestrutura.AgregadoAplicacaoRepositorioAbstrato;

public class InscricaoAplicacaoRepositorio
		extends AgregadoAplicacaoRepositorioAbstrato<InscricaoProjecao, InscricaoOrdenacao, InscricaoConsulta>
		implements IInscricaoAplicacaoRepositorio {
	private final IInscricaoRepositorioJpa repositorioJpa;

	public InscricaoAplicacaoRepositorio(IInscricaoRepositorioJpa repositorioJpa) {
		this.repositorioJpa = Objects.requireNonNull(repositorioJpa);
	}

	/** Sem aluno não há inscrição para mostrar: cada aluno vê só as próprias (F03, RN013). */
	@Override
	protected Page<InscricaoProjecao> pesquisar(InscricaoConsulta consulta, Pageable pageable) {
		Objects.requireNonNull(consulta);
		Objects.requireNonNull(pageable);
		return repositorioJpa.pesquisar(consulta.getAluno().orElse(""),
				paraLike(consulta.getTermo().map(texto -> texto.toLowerCase(Locale.ROOT))), pageable);
	}

	@Override
	protected String paraPropriedadeOrdenacao(InscricaoOrdenacao ordenacao) {
		Objects.requireNonNull(ordenacao);
		return switch (ordenacao) {
		case INSCRITA_EM -> "inscritaEm";
		case PROCESSO -> "p.titulo";
		};
	}
}
