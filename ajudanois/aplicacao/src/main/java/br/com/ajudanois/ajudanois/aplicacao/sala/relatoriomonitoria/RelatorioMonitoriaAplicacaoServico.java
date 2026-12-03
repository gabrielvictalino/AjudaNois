package br.com.ajudanois.ajudanois.aplicacao.sala.relatoriomonitoria;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.IntStream;

import br.com.ajudanois.ajudanois.aplicacao.sala.relatoriomonitoria.spi.IRelatorioMonitoriaAplicacaoRepositorio;
import br.com.ajudanois.ajudanois.dominio.Autorizacao;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.spi.ISalaRepositorio;
import br.com.ajudanois.ajudanois.dominio.sala.relatoriomonitoria.AnexoRelatorio;
import br.com.ajudanois.ajudanois.dominio.sala.relatoriomonitoria.RelatorioMonitoria;
import br.com.ajudanois.ajudanois.dominio.sala.relatoriomonitoria.RelatorioMonitoriaAutorizacoes;
import br.com.ajudanois.ajudanois.dominio.sala.relatoriomonitoria.RelatorioMonitoriaIdentificador;
import br.com.ajudanois.ajudanois.dominio.sala.relatoriomonitoria.RelatorioMonitoriaServico;
import br.com.ajudanois.ajudanois.dominio.sala.relatoriomonitoria.SituacaoRelatorio;
import br.com.ajudanois.ajudanois.dominio.sala.relatoriomonitoria.spi.IRelatorioMonitoriaRepositorio;
import dev.sauloaraujo.d5.framework.aplicacao.IConsultaResultado;
import dev.sauloaraujo.d5.framework.aplicacao.impl.AgregadoAplicacaoServicoAbstrato;
import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;
import dev.sauloaraujo.d5.framework.dominio.spi.NaoAutorizadoExcecao;

/** Consultas da F12 para as telas: a lista de quem lê, a página do relatório e a inclusão. */
public final class RelatorioMonitoriaAplicacaoServico extends
		AgregadoAplicacaoServicoAbstrato<RelatorioMonitoriaIdentificador, RelatorioMonitoria, RelatorioMonitoriaAutorizacoes, RelatorioMonitoriaProjecao, RelatorioMonitoriaConsulta> {
	public static final String SEM_ANEXO = "O relatório não tem esse anexo";

	private final IRelatorioMonitoriaAplicacaoRepositorio aplicacaoRepositorio;
	private final RelatorioMonitoriaServico servico;
	private final IRelatorioMonitoriaRepositorio repositorio;
	private final ISalaRepositorio salaRepositorio;
	private final ISegurancaServico segurancaServico;

	public RelatorioMonitoriaAplicacaoServico(IRelatorioMonitoriaAplicacaoRepositorio aplicacaoRepositorio,
			RelatorioMonitoriaServico servico, IRelatorioMonitoriaRepositorio repositorio,
			ISalaRepositorio salaRepositorio, ISegurancaServico segurancaServico) {
		super(aplicacaoRepositorio, servico);
		this.aplicacaoRepositorio = Objects.requireNonNull(aplicacaoRepositorio);
		this.servico = Objects.requireNonNull(servico);
		this.repositorio = Objects.requireNonNull(repositorio);
		this.salaRepositorio = Objects.requireNonNull(salaRepositorio);
		this.segurancaServico = Objects.requireNonNull(segurancaServico);
	}

	/**
	 * RN002 e RN006: cada um vê os próprios relatórios e, depois do envio, os das salas que lê (o
	 * professor, as em que leciona; o coordenador, todas).
	 */
	@Override
	public IConsultaResultado<RelatorioMonitoriaProjecao> pesquisar(RelatorioMonitoriaConsulta consulta) {
		Objects.requireNonNull(consulta);
		var coordenador = segurancaServico.possuiAutorizacao(Autorizacao.COORDENADOR.name());
		return super.pesquisar(consulta.comLeitor(segurancaServico.getUsuario(), coordenador));
	}

	/** RN001: as salas ativas em que quem está logado é monitor. */
	public InclusaoRelatorio inclusao() {
		return new InclusaoRelatorio(aplicacaoRepositorio.salasAtivasDoMonitor(segurancaServico.getUsuario()));
	}

	private static List<AnexoRelatorioResumo> resumir(RelatorioMonitoria relatorio) {
		var anexos = relatorio.getAnexos();
		return IntStream.range(0, anexos.size()).mapToObj(indice -> new AnexoRelatorioResumo(indice,
				anexos.get(indice).nome(), anexos.get(indice).tipoConteudo(), anexos.get(indice).tamanhoEmBytes()))
				.toList();
	}

	/** Anexo de um relatório, para quem pode vê-lo; o do excluído não é mais entregue (RN008). */
	public AnexoRelatorio anexo(RelatorioMonitoriaIdentificador identificador, int indice) {
		Objects.requireNonNull(identificador);
		if (!servico.criarAutorizacoes(Optional.of(identificador)).getVisualizar()) {
			throw new NaoAutorizadoExcecao("Ação não autorizada");
		}
		var relatorio = repositorio.buscarPorIdentificador(identificador);
		var anexos = relatorio.getAnexos();
		if (relatorio.getSituacao() == SituacaoRelatorio.EXCLUIDO || indice < 0 || indice >= anexos.size()) {
			throw new NoSuchElementException(SEM_ANEXO);
		}
		return anexos.get(indice);
	}

	/** Página do relatório para quem pode vê-lo; o excluído vem sem o conteúdo (RN008). */
	public RelatorioMonitoriaDetalhes visualizar(RelatorioMonitoriaIdentificador identificador) {
		Objects.requireNonNull(identificador);
		var autorizacoes = servico.criarAutorizacoes(Optional.of(identificador));
		if (!autorizacoes.getVisualizar()) {
			throw new NaoAutorizadoExcecao("Ação não autorizada");
		}
		var relatorio = repositorio.buscarPorIdentificador(identificador);
		var sala = salaRepositorio.buscarPorIdentificador(relatorio.getSala());
		var conteudo = relatorio.getSituacao() != SituacaoRelatorio.EXCLUIDO;
		return new RelatorioMonitoriaDetalhes(identificador, relatorio.getSala(),
				Optional.of(sala.getNome()).filter(nome -> conteudo), relatorio.getMonitor(),
				aplicacaoRepositorio.nome(relatorio.getMonitor().toString()),
				Optional.of(relatorio.getTitulo()).filter(titulo -> conteudo),
				Optional.of(relatorio.getPeriodo().getInicio()).filter(data -> conteudo),
				Optional.of(relatorio.getPeriodo().getFim()).filter(data -> conteudo),
				Optional.of(relatorio.getTexto()).filter(texto -> conteudo), conteudo ? resumir(relatorio) : List.of(),
				relatorio.getSituacao(),
				relatorio.getEnviadoEm(), relatorio.getExcluidoEm(), autorizacoes);
	}
}
