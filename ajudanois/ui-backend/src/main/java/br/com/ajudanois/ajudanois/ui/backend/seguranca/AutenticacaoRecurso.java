package br.com.ajudanois.ajudanois.ui.backend.seguranca;

import java.util.List;
import java.util.Objects;

import br.com.ajudanois.ajudanois.dominio.administrativo.materia.MateriaAutorizacoes;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.SalaAutorizacoes;
import br.com.ajudanois.ajudanois.dominio.administrativo.usuario.UsuarioAutorizacoes;
import br.com.ajudanois.ajudanois.dominio.certificacao.assinatura.AssinaturaAutorizacoes;
import br.com.ajudanois.ajudanois.dominio.certificacao.certificado.CertificadoAutorizacoes;
import br.com.ajudanois.ajudanois.dominio.comunicacao.conversa.ConversaAutorizacoes;
import br.com.ajudanois.ajudanois.dominio.comunicacao.notificacao.NotificacaoAutorizacoes;
import br.com.ajudanois.ajudanois.dominio.sala.relatoriomonitoria.RelatorioMonitoriaAutorizacoes;
import br.com.ajudanois.ajudanois.dominio.sala.chamada.ChamadaAutorizacoes;
import br.com.ajudanois.ajudanois.dominio.sala.tipopostagem.TipoPostagemAutorizacoes;
import br.com.ajudanois.ajudanois.dominio.selecao.historico.HistoricoAcademicoAutorizacoes;
import br.com.ajudanois.ajudanois.dominio.selecao.inscricao.InscricaoAutorizacoes;
import br.com.ajudanois.ajudanois.dominio.selecao.processoseletivo.ProcessoSeletivoAutorizacoes;
import dev.sauloaraujo.d5.framework.ui.seguranca.AutenticacaoRecursoAbstrato;

/**
 * Usuário autenticado, seus papéis (para o cabeçalho do site) e, para cada agregado acessível pelo
 * menu, as autorizações que não dependem de uma instância, lidas no frontend com
 * {@code autorizacoesDe('<agregado>')}. Ao dar um item de menu a um agregado novo, acrescente aqui um
 * atributo com o nome dele iniciado em minúscula e receba o serviço dele no
 * {@link AutenticacaoControlador}.
 */
public class AutenticacaoRecurso extends AutenticacaoRecursoAbstrato {
	private final List<String> autorizacoes;
	private final UsuarioAutorizacoes usuarioAgregado;
	private final MateriaAutorizacoes materia;
	private final SalaAutorizacoes sala;
	private final TipoPostagemAutorizacoes tipoPostagem;
	private final HistoricoAcademicoAutorizacoes historicoAcademico;
	private final NotificacaoAutorizacoes notificacao;
	private final RelatorioMonitoriaAutorizacoes relatorioMonitoria;
	private final ProcessoSeletivoAutorizacoes processoSeletivo;
	private final ConversaAutorizacoes conversa;
	private final ChamadaAutorizacoes chamada;
	private final InscricaoAutorizacoes inscricao;
	private final CertificadoAutorizacoes certificado;
	private final AssinaturaAutorizacoes assinatura;

	public AutenticacaoRecurso(String usuario, List<String> autorizacoes, UsuarioAutorizacoes usuarioAgregado,
			MateriaAutorizacoes materia, SalaAutorizacoes sala, TipoPostagemAutorizacoes tipoPostagem,
			HistoricoAcademicoAutorizacoes historicoAcademico, NotificacaoAutorizacoes notificacao,
			RelatorioMonitoriaAutorizacoes relatorioMonitoria,
			ProcessoSeletivoAutorizacoes processoSeletivo,
			ConversaAutorizacoes conversa,
			ChamadaAutorizacoes chamada,
			InscricaoAutorizacoes inscricao,
			CertificadoAutorizacoes certificado, AssinaturaAutorizacoes assinatura) {
		super(usuario);
		this.autorizacoes = List.copyOf(Objects.requireNonNull(autorizacoes));
		this.usuarioAgregado = Objects.requireNonNull(usuarioAgregado);
		this.materia = Objects.requireNonNull(materia);
		this.sala = Objects.requireNonNull(sala);
		this.tipoPostagem = Objects.requireNonNull(tipoPostagem);
		this.historicoAcademico = Objects.requireNonNull(historicoAcademico);
		this.notificacao = Objects.requireNonNull(notificacao);
		this.relatorioMonitoria = Objects.requireNonNull(relatorioMonitoria);
		this.processoSeletivo = Objects.requireNonNull(processoSeletivo);
		this.conversa = Objects.requireNonNull(conversa);
		this.chamada = Objects.requireNonNull(chamada);
		this.inscricao = Objects.requireNonNull(inscricao);
		this.certificado = Objects.requireNonNull(certificado);
		this.assinatura = Objects.requireNonNull(assinatura);
	}

	/** Papéis do usuário (COORDENADOR, PROFESSOR ou ALUNO). */
	public List<String> getAutorizacoes() {
		return autorizacoes;
	}

	/**
	 * Autorizações do agregado Usuario. A propriedade "usuario" do JSON já é o nome de quem está
	 * logado, por isso esta se chama "usuarioAgregado".
	 */
	public UsuarioAutorizacoes getUsuarioAgregado() {
		return usuarioAgregado;
	}

	public MateriaAutorizacoes getMateria() {
		return materia;
	}

	public SalaAutorizacoes getSala() {
		return sala;
	}

	public TipoPostagemAutorizacoes getTipoPostagem() {
		return tipoPostagem;
	}

	public HistoricoAcademicoAutorizacoes getHistoricoAcademico() {
		return historicoAcademico;
	}

	public NotificacaoAutorizacoes getNotificacao() {
		return notificacao;
	}

	public RelatorioMonitoriaAutorizacoes getRelatorioMonitoria() {
		return relatorioMonitoria;
	}

	public ProcessoSeletivoAutorizacoes getProcessoSeletivo() {
		return processoSeletivo;
	}

	public ConversaAutorizacoes getConversa() {
		return conversa;
	}

	/** Autorizações da chamada (F11); {@code buscar} é o painel "Minha presença" do aluno. */
	public ChamadaAutorizacoes getChamada() {
		return chamada;
	}

	/** Autorizações da inscrição (F03); {@code buscar} é o menu "Processos abertos" do aluno. */
	public InscricaoAutorizacoes getInscricao() {
		return inscricao;
	}

	/** Autorizações do certificado (F08); {@code buscar} é a página "Certificados". */
	public CertificadoAutorizacoes getCertificado() {
		return certificado;
	}

	/** Autorizações da assinatura (F08); {@code buscar} é a página de configurações da coordenação. */
	public AssinaturaAutorizacoes getAssinatura() {
		return assinatura;
	}
}
