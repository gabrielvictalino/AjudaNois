package br.com.ajudanois.ajudanois.ui.backend.seguranca;

import java.util.Objects;
import java.util.Optional;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.com.ajudanois.ajudanois.dominio.administrativo.materia.MateriaServico;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.SalaServico;
import br.com.ajudanois.ajudanois.dominio.administrativo.usuario.UsuarioServico;
import br.com.ajudanois.ajudanois.dominio.certificacao.assinatura.AssinaturaServico;
import br.com.ajudanois.ajudanois.dominio.certificacao.certificado.CertificadoServico;
import br.com.ajudanois.ajudanois.dominio.comunicacao.conversa.ConversaServico;
import br.com.ajudanois.ajudanois.dominio.comunicacao.notificacao.NotificacaoServico;
import br.com.ajudanois.ajudanois.dominio.sala.relatoriomonitoria.RelatorioMonitoriaServico;
import br.com.ajudanois.ajudanois.dominio.sala.chamada.ChamadaServico;
import br.com.ajudanois.ajudanois.dominio.sala.tipopostagem.TipoPostagemServico;
import br.com.ajudanois.ajudanois.dominio.selecao.historico.HistoricoAcademicoServico;
import br.com.ajudanois.ajudanois.dominio.selecao.inscricao.InscricaoServico;
import br.com.ajudanois.ajudanois.dominio.selecao.processoseletivo.ProcessoSeletivoServico;
import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;
import dev.sauloaraujo.d5.framework.ui.Backend;
import dev.sauloaraujo.d5.framework.ui.seguranca.AutenticacaoControladorAbstrato;

@RestController
@RequestMapping(Backend.PREFIXO + "autenticacao")
public class AutenticacaoControlador extends AutenticacaoControladorAbstrato {
	private final UsuarioServico usuarioServico;
	private final MateriaServico materiaServico;
	private final SalaServico salaServico;
	private final TipoPostagemServico tipoPostagemServico;
	private final HistoricoAcademicoServico historicoAcademicoServico;
	private final ProcessoSeletivoServico processoSeletivoServico;
	private final NotificacaoServico notificacaoServico;
	private final RelatorioMonitoriaServico relatorioMonitoriaServico;
	private final ConversaServico conversaServico;
	private final ChamadaServico chamadaServico;
	private final InscricaoServico inscricaoServico;
	private final CertificadoServico certificadoServico;
	private final AssinaturaServico assinaturaServico;

	public AutenticacaoControlador(ISegurancaServico segurancaServico, UsuarioServico usuarioServico,
			MateriaServico materiaServico, SalaServico salaServico, TipoPostagemServico tipoPostagemServico,
			HistoricoAcademicoServico historicoAcademicoServico, NotificacaoServico notificacaoServico,
			RelatorioMonitoriaServico relatorioMonitoriaServico,
			ProcessoSeletivoServico processoSeletivoServico,
			ConversaServico conversaServico,
			ChamadaServico chamadaServico,
			InscricaoServico inscricaoServico,
			CertificadoServico certificadoServico, AssinaturaServico assinaturaServico) {
		super(segurancaServico);
		this.usuarioServico = Objects.requireNonNull(usuarioServico);
		this.materiaServico = Objects.requireNonNull(materiaServico);
		this.salaServico = Objects.requireNonNull(salaServico);
		this.tipoPostagemServico = Objects.requireNonNull(tipoPostagemServico);
		this.historicoAcademicoServico = Objects.requireNonNull(historicoAcademicoServico);
		this.notificacaoServico = Objects.requireNonNull(notificacaoServico);
		this.relatorioMonitoriaServico = Objects.requireNonNull(relatorioMonitoriaServico);
		this.processoSeletivoServico = Objects.requireNonNull(processoSeletivoServico);
		this.conversaServico = Objects.requireNonNull(conversaServico);
		this.chamadaServico = Objects.requireNonNull(chamadaServico);
		this.inscricaoServico = Objects.requireNonNull(inscricaoServico);
		this.certificadoServico = Objects.requireNonNull(certificadoServico);
		this.assinaturaServico = Objects.requireNonNull(assinaturaServico);
	}

	@Override
	protected AutenticacaoRecurso recurso() {
		return new AutenticacaoRecurso(segurancaServico.getUsuario(), segurancaServico.getAutorizacoes(),
				usuarioServico.criarAutorizacoes(Optional.empty()), materiaServico.criarAutorizacoes(Optional.empty()),
				salaServico.criarAutorizacoes(Optional.empty()), tipoPostagemServico.criarAutorizacoes(Optional.empty()),
				historicoAcademicoServico.criarAutorizacoes(Optional.empty()),
				notificacaoServico.criarAutorizacoes(Optional.empty()),
				relatorioMonitoriaServico.criarAutorizacoes(Optional.empty()),
				processoSeletivoServico.criarAutorizacoes(Optional.empty()),
				conversaServico.criarAutorizacoes(Optional.empty()),
				chamadaServico.criarAutorizacoes(Optional.empty()),
				inscricaoServico.criarAutorizacoes(Optional.empty()),
				certificadoServico.criarAutorizacoes(Optional.empty()),
				assinaturaServico.criarAutorizacoes(Optional.empty()));
	}
}
