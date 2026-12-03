package br.com.ajudanois.ajudanois.aplicacao.sala.avaliacaopostada;

import java.util.Objects;
import java.util.Optional;

import br.com.ajudanois.ajudanois.aplicacao.sala.avaliacaopostada.spi.IAvaliacaoPostadaAplicacaoRepositorio;
import br.com.ajudanois.ajudanois.dominio.Autorizacao;
import br.com.ajudanois.ajudanois.dominio.sala.avaliacaopostada.AvaliacaoPostada;
import br.com.ajudanois.ajudanois.dominio.sala.avaliacaopostada.AvaliacaoPostadaAutorizacoes;
import br.com.ajudanois.ajudanois.dominio.sala.avaliacaopostada.AvaliacaoPostadaIdentificador;
import br.com.ajudanois.ajudanois.dominio.sala.avaliacaopostada.AvaliacaoPostadaServico;
import dev.sauloaraujo.d5.framework.aplicacao.IConsultaResultado;
import dev.sauloaraujo.d5.framework.aplicacao.impl.AgregadoAplicacaoServicoAbstrato;
import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;
import dev.sauloaraujo.d5.framework.dominio.spi.NaoAutorizadoExcecao;

/** Pesquisa das avaliações postadas, sem as respostas, para quem acompanha (RN007 e RN009). */
public final class AvaliacaoPostadaAplicacaoServico extends
		AgregadoAplicacaoServicoAbstrato<AvaliacaoPostadaIdentificador, AvaliacaoPostada, AvaliacaoPostadaAutorizacoes, AvaliacaoPostadaProjecao, AvaliacaoPostadaConsulta> {
	private final ISegurancaServico segurancaServico;

	public AvaliacaoPostadaAplicacaoServico(IAvaliacaoPostadaAplicacaoRepositorio repositorio,
			AvaliacaoPostadaServico servico, ISegurancaServico segurancaServico) {
		super(repositorio, servico);
		this.segurancaServico = Objects.requireNonNull(segurancaServico);
	}

	/** RN009: a coordenação vê todas; o professor, as das suas salas; os alunos, nenhuma. */
	@Override
	public IConsultaResultado<AvaliacaoPostadaProjecao> pesquisar(AvaliacaoPostadaConsulta consulta) {
		Objects.requireNonNull(consulta);
		if (segurancaServico.possuiAutorizacao(Autorizacao.COORDENADOR.name())) {
			return super.pesquisar(consulta.comProfessor(Optional.empty()));
		}
		if (segurancaServico.possuiAutorizacao(Autorizacao.PROFESSOR.name())) {
			return super.pesquisar(consulta.comProfessor(Optional.of(segurancaServico.getUsuario())));
		}
		throw new NaoAutorizadoExcecao("Só os professores e a coordenação acompanham as avaliações postadas");
	}
}
