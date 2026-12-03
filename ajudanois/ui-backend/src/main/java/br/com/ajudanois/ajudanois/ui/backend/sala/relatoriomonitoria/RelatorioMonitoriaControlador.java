package br.com.ajudanois.ajudanois.ui.backend.sala.relatoriomonitoria;

import java.util.Objects;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.com.ajudanois.ajudanois.aplicacao.sala.relatoriomonitoria.InclusaoRelatorio;
import br.com.ajudanois.ajudanois.aplicacao.sala.relatoriomonitoria.RelatorioMonitoriaAplicacaoServico;
import br.com.ajudanois.ajudanois.aplicacao.sala.relatoriomonitoria.RelatorioMonitoriaConsulta;
import br.com.ajudanois.ajudanois.aplicacao.sala.relatoriomonitoria.RelatorioMonitoriaDetalhes;
import br.com.ajudanois.ajudanois.aplicacao.sala.relatoriomonitoria.RelatorioMonitoriaProjecao;
import br.com.ajudanois.ajudanois.dominio.sala.relatoriomonitoria.RelatorioMonitoria;
import br.com.ajudanois.ajudanois.dominio.sala.relatoriomonitoria.RelatorioMonitoriaAutorizacoes;
import br.com.ajudanois.ajudanois.dominio.sala.relatoriomonitoria.RelatorioMonitoriaIdentificador;
import br.com.ajudanois.ajudanois.dominio.sala.relatoriomonitoria.RelatorioMonitoriaServico;
import dev.sauloaraujo.d5.framework.ui.AgregadoControladorAbstrato;
import dev.sauloaraujo.d5.framework.ui.Backend;

/** F12 - Relatório de monitoria. Incluir, alterar, excluir e pesquisar vêm do D5. */
@RestController
@RequestMapping(Backend.PREFIXO + "sala/relatorio-monitoria")
public class RelatorioMonitoriaControlador extends
		AgregadoControladorAbstrato<RelatorioMonitoriaIdentificador, RelatorioMonitoria, RelatorioMonitoriaAutorizacoes, RelatorioMonitoriaProjecao, RelatorioMonitoriaConsulta> {
	private final RelatorioMonitoriaServico servico;
	private final RelatorioMonitoriaAplicacaoServico servicoAplicacao;

	public RelatorioMonitoriaControlador(RelatorioMonitoriaServico servico,
			RelatorioMonitoriaAplicacaoServico servicoAplicacao) {
		super(servico, servicoAplicacao);
		this.servico = Objects.requireNonNull(servico);
		this.servicoAplicacao = Objects.requireNonNull(servicoAplicacao);
	}

	/** As salas ativas em que quem está logado é monitor, para escolher a do relatório (RN001). */
	@Override
	@GetMapping("inclusao")
	public InclusaoRelatorio inclusao() {
		return servicoAplicacao.inclusao();
	}

	@GetMapping("{identificador}/visualizacao")
	public RelatorioMonitoriaDetalhes visualizacao(@PathVariable RelatorioMonitoriaIdentificador identificador) {
		Objects.requireNonNull(identificador);
		return servicoAplicacao.visualizar(identificador);
	}

	@PostMapping("{identificador}/enviar")
	public void enviar(@PathVariable RelatorioMonitoriaIdentificador identificador) {
		Objects.requireNonNull(identificador);
		servico.enviar(identificador);
	}
}
