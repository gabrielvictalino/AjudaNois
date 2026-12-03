package br.com.ajudanois.ajudanois.infraestrutura.selecao.historico;

import java.util.Objects;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import br.com.ajudanois.ajudanois.aplicacao.selecao.historico.HistoricoAcademicoConsulta;
import br.com.ajudanois.ajudanois.aplicacao.selecao.historico.HistoricoAcademicoOrdenacao;
import br.com.ajudanois.ajudanois.aplicacao.selecao.historico.HistoricoAcademicoProjecao;
import br.com.ajudanois.ajudanois.aplicacao.selecao.historico.spi.IHistoricoAcademicoAplicacaoRepositorio;
import dev.sauloaraujo.d5.framework.infraestrutura.AgregadoAplicacaoRepositorioAbstrato;

public class HistoricoAcademicoAplicacaoRepositorio extends
		AgregadoAplicacaoRepositorioAbstrato<HistoricoAcademicoProjecao, HistoricoAcademicoOrdenacao, HistoricoAcademicoConsulta>
		implements IHistoricoAcademicoAplicacaoRepositorio {
	private final IHistoricoAcademicoRepositorioJpa repositorioJpa;

	public HistoricoAcademicoAplicacaoRepositorio(IHistoricoAcademicoRepositorioJpa repositorioJpa) {
		this.repositorioJpa = Objects.requireNonNull(repositorioJpa);
	}

	@Override
	protected Page<HistoricoAcademicoProjecao> pesquisar(HistoricoAcademicoConsulta consulta, Pageable pageable) {
		Objects.requireNonNull(consulta);
		Objects.requireNonNull(pageable);
		return repositorioJpa.pesquisar(consulta.getSemestre().orElse(null), pageable);
	}

	@Override
	protected String paraPropriedadeOrdenacao(HistoricoAcademicoOrdenacao ordenacao) {
		Objects.requireNonNull(ordenacao);
		return switch (ordenacao) {
		case ALUNO -> "aluno";
		case ENVIADO_EM -> "confirmadoEnviadoEm";
		};
	}
}
