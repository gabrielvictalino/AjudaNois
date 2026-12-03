package br.com.ajudanois.ajudanois.aplicacao.sala.avaliacaoavulsa;

import java.util.Objects;
import java.util.Optional;

import br.com.ajudanois.ajudanois.aplicacao.sala.avaliacaoavulsa.spi.IAvaliacaoAvulsaAplicacaoRepositorio;
import br.com.ajudanois.ajudanois.dominio.Autorizacao;
import br.com.ajudanois.ajudanois.dominio.sala.avaliacaoavulsa.AvaliacaoAvulsa;
import br.com.ajudanois.ajudanois.dominio.sala.avaliacaoavulsa.AvaliacaoAvulsaAutorizacoes;
import br.com.ajudanois.ajudanois.dominio.sala.avaliacaoavulsa.AvaliacaoAvulsaIdentificador;
import br.com.ajudanois.ajudanois.dominio.sala.avaliacaoavulsa.AvaliacaoAvulsaServico;
import dev.sauloaraujo.d5.framework.aplicacao.IConsultaResultado;
import dev.sauloaraujo.d5.framework.aplicacao.impl.AgregadoAplicacaoServicoAbstrato;
import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;
import dev.sauloaraujo.d5.framework.dominio.spi.NaoAutorizadoExcecao;

/** Pesquisa das avaliações avulsas, sem o autor, para quem lê (RN008 e RN009). */
public final class AvaliacaoAvulsaAplicacaoServico extends
		AgregadoAplicacaoServicoAbstrato<AvaliacaoAvulsaIdentificador, AvaliacaoAvulsa, AvaliacaoAvulsaAutorizacoes, AvaliacaoAvulsaProjecao, AvaliacaoAvulsaConsulta> {
	private final ISegurancaServico segurancaServico;

	public AvaliacaoAvulsaAplicacaoServico(IAvaliacaoAvulsaAplicacaoRepositorio repositorio,
			AvaliacaoAvulsaServico servico, ISegurancaServico segurancaServico) {
		super(repositorio, servico);
		this.segurancaServico = Objects.requireNonNull(segurancaServico);
	}

	/** RN009: a coordenação vê todas; o professor, as das suas salas; os alunos, nenhuma. */
	@Override
	public IConsultaResultado<AvaliacaoAvulsaProjecao> pesquisar(AvaliacaoAvulsaConsulta consulta) {
		Objects.requireNonNull(consulta);
		if (segurancaServico.possuiAutorizacao(Autorizacao.COORDENADOR.name())) {
			return super.pesquisar(consulta.comProfessor(Optional.empty()));
		}
		if (segurancaServico.possuiAutorizacao(Autorizacao.PROFESSOR.name())) {
			return super.pesquisar(consulta.comProfessor(Optional.of(segurancaServico.getUsuario())));
		}
		throw new NaoAutorizadoExcecao(AvaliacaoAvulsaServico.LEITURA_INDEVIDA);
	}
}
