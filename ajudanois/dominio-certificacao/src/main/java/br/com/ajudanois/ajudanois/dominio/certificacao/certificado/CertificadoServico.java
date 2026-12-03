package br.com.ajudanois.ajudanois.dominio.certificacao.certificado;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.Optional;

import org.apache.commons.lang3.Validate;

import br.com.ajudanois.ajudanois.dominio.Autorizacao;
import br.com.ajudanois.ajudanois.dominio.Email;
import br.com.ajudanois.ajudanois.dominio.administrativo.materia.MateriaIdentificador;
import br.com.ajudanois.ajudanois.dominio.administrativo.materia.spi.IMateriaRepositorio;
import br.com.ajudanois.ajudanois.dominio.certificacao.assinatura.CopiaAssinatura;
import br.com.ajudanois.ajudanois.dominio.certificacao.assinatura.spi.IAssinaturaRepositorio;
import br.com.ajudanois.ajudanois.dominio.certificacao.certificado.spi.ICertificadoRepositorio;
import br.com.ajudanois.ajudanois.dominio.certificacao.certificado.spi.IMonitorias;
import br.com.ajudanois.ajudanois.dominio.certificacao.configuracaohoras.ConfiguracaoHoras;
import br.com.ajudanois.ajudanois.dominio.certificacao.configuracaohoras.spi.IConfiguracaoHorasRepositorio;
import br.com.ajudanois.ajudanois.dominio.evento.IPublicadorEventos;
import br.com.ajudanois.ajudanois.dominio.selecao.historico.Semestre;
import dev.sauloaraujo.d5.framework.dominio.impl.AgregadoServicoAbstrato;
import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;

/**
 * Regras da F08 - Certificados de monitoria. As monitorias vêm da seleção (F02), o professor da
 * matéria vem da F10 e os avisos por e-mail vão pela EX01.
 */
public final class CertificadoServico
		extends AgregadoServicoAbstrato<CertificadoIdentificador, Certificado, CertificadoAutorizacoes> {
	public static final String IDENTIFICADOR_INEXISTENTE_MODELO = "Não existe certificado com o identificador %s";
	public static final String IDENTIFICADOR_EXISTENTE_MODELO = "Já existe um certificado com o identificador %s";
	public static final String SEMESTRE_NAO_TERMINOU_MODELO = "O semestre %s ainda não terminou";
	public static final String SEM_ASSINATURA = "Cadastre a assinatura dos certificados antes de aprovar ou reemitir";
	public static final String SEM_CONFIGURACAO = "A coordenação ainda não configurou as horas dos certificados";
	public static final String JA_ATIVO = "O monitor já tem um certificado aguardando aval ou disponível desta matéria neste semestre";

	private final ICertificadoRepositorio repositorio;
	private final IMonitorias monitorias;
	private final IAssinaturaRepositorio assinaturaRepositorio;
	private final IConfiguracaoHorasRepositorio configuracaoRepositorio;
	private final IMateriaRepositorio materiaRepositorio;
	private final IPublicadorEventos publicador;

	public CertificadoServico(ISegurancaServico segurancaServico, ICertificadoRepositorio repositorio,
			IMonitorias monitorias, IAssinaturaRepositorio assinaturaRepositorio,
			IConfiguracaoHorasRepositorio configuracaoRepositorio, IMateriaRepositorio materiaRepositorio,
			IPublicadorEventos publicador) {
		super(segurancaServico, repositorio, IDENTIFICADOR_EXISTENTE_MODELO, IDENTIFICADOR_INEXISTENTE_MODELO);
		this.repositorio = Objects.requireNonNull(repositorio);
		this.monitorias = Objects.requireNonNull(monitorias);
		this.assinaturaRepositorio = Objects.requireNonNull(assinaturaRepositorio);
		this.configuracaoRepositorio = Objects.requireNonNull(configuracaoRepositorio);
		this.materiaRepositorio = Objects.requireNonNull(materiaRepositorio);
		this.publicador = Objects.requireNonNull(publicador);
	}

	private boolean possui(Autorizacao autorizacao) {
		return getSegurancaServico().possuiAutorizacao(autorizacao.name());
	}

	private Email usuario() {
		return new Email(getSegurancaServico().getUsuario());
	}

	/** RN007: o professor dá o aval nos certificados das matérias que leciona (F10). */
	private boolean lecionaMateria(MateriaIdentificador materia, Email professor) {
		return materiaRepositorio.existePorIdentificador(materia)
				&& materiaRepositorio.buscarPorIdentificador(materia).lecionadaPor(professor);
	}

	/** RN007 e RN016: a coordenação avalia todos; o professor, os das matérias que leciona. */
	public boolean avaliador(Certificado certificado) {
		Objects.requireNonNull(certificado);
		return possui(Autorizacao.COORDENADOR)
				|| (possui(Autorizacao.PROFESSOR) && lecionaMateria(certificado.getMateria(), usuario()));
	}

	/** RN007, RN009, RN011, RN012, RN013 e RN016. */
	@Override
	public CertificadoAutorizacoes criarAutorizacoes(Optional<CertificadoIdentificador> identificador) {
		Objects.requireNonNull(identificador);
		var coordenador = possui(Autorizacao.COORDENADOR);
		var certificado = identificador.filter(repositorio::existePorIdentificador)
				.map(repositorio::buscarPorIdentificador);
		if (certificado.isEmpty()) {
			// Sem certificado, vale o papel: o aluno só vê a página se é ou foi monitor (RN013); o
			// professor e a coordenação dão o aval e veem o histórico (RN007 e RN016).
			var eu = usuario();
			var avaliador = coordenador || possui(Autorizacao.PROFESSOR);
			var buscar = avaliador || (possui(Autorizacao.ALUNO)
					&& (repositorio.existePorMonitor(eu) || monitorias.ehMonitor(eu)));
			return new CertificadoAutorizacoes(buscar, coordenador, avaliador, avaliador, false, false, false,
					false, avaliador);
		}

		var atual = certificado.get();
		var avaliador = avaliador(atual);
		var dono = possui(Autorizacao.ALUNO) && atual.ehDe(usuario());
		var situacao = atual.getSituacao();
		var aguarda = situacao == SituacaoCertificado.AGUARDANDO_AVAL;
		var disponivel = situacao == SituacaoCertificado.DISPONIVEL;
		return new CertificadoAutorizacoes(avaliador || dono, coordenador, avaliador && aguarda,
				avaliador && aguarda, avaliador && situacao == SituacaoCertificado.RECUSADO,
				coordenador && disponivel, coordenador && disponivel, (avaliador || dono) && disponivel, avaliador);
	}

	/** O último dia do semestre: 31 de julho ou 31 de dezembro (RN006). */
	public static LocalDate ultimoDia(Semestre semestre) {
		Objects.requireNonNull(semestre);
		return semestre.getNumero() == 1 ? LocalDate.of(semestre.getAno(), 7, 31)
				: LocalDate.of(semestre.getAno(), 12, 31);
	}

	/** RN006: um certificado aguardando aval por monitoria, para quem ainda não tem o da matéria. */
	private int gerar(Semestre semestre, String responsavel) {
		var momento = LocalDateTime.now();
		var gerados = 0;
		for (var monitoria : monitorias.doSemestre(semestre)) {
			if (!repositorio.existePara(monitoria.aluno(), monitoria.materia(), monitoria.semestre())) {
				repositorio.incluir(Certificado.gerar(monitoria, momento, responsavel));
				gerados++;
			}
		}
		return gerados;
	}

	/** RN006: a coordenação pede a geração de um semestre que já terminou. Devolve quantos foram gerados. */
	public int gerarDoSemestre(Semestre semestre) {
		Objects.requireNonNull(semestre);
		validarAutorizacao(Optional.empty(), CertificadoAutorizacoes::getGerar);
		Validate.validState(!LocalDate.now().isBefore(ultimoDia(semestre)), SEMESTRE_NAO_TERMINOU_MODELO, semestre);
		return gerar(semestre, usuario().toString());
	}

	/**
	 * RN006: a geração automática, feita pelo sistema no último dia do semestre. Em qualquer outro dia
	 * não faz nada.
	 */
	public int gerarAutomaticamente(LocalDate hoje) {
		Objects.requireNonNull(hoje);
		var semestre = Semestre.de(hoje);
		return hoje.equals(ultimoDia(semestre)) ? gerar(semestre, EventoCertificado.SISTEMA) : 0;
	}

	private ConfiguracaoHoras configuracao() {
		return configuracaoRepositorio.atual().orElseThrow(() -> new IllegalStateException(SEM_CONFIGURACAO));
	}

	private CopiaAssinatura copiaAssinatura() {
		return assinaturaRepositorio.atual().orElseThrow(() -> new IllegalStateException(SEM_ASSINATURA)).copiar();
	}

	/** RN008: os códigos são numerados por ano, na ordem de emissão. */
	private CodigoCertificado proximoCodigo(LocalDate hoje) {
		return CodigoCertificado.de(hoje.getYear(), repositorio.contarCodigosDoAno(hoje.getYear()) + 1);
	}

	private Certificado buscarAutorizado(CertificadoIdentificador identificador,
			java.util.function.Predicate<CertificadoAutorizacoes> autorizacao) {
		Objects.requireNonNull(identificador);
		validarAutorizacao(Optional.of(identificador), autorizacao);
		validarExistencia(identificador);
		return repositorio.buscarPorIdentificador(identificador);
	}

	private String nomeMateria(Certificado certificado) {
		var materia = materiaRepositorio.buscarPorIdentificador(certificado.getMateria());
		return materia.getCodigo() + " · " + materia.getNome();
	}

	/** RN007: as horas que o certificado vai receber e quantas monitorias com horas o aluno já usou. */
	public PreviaAval previaAval(CertificadoIdentificador identificador) {
		var certificado = buscarAutorizado(identificador, CertificadoAutorizacoes::getBuscar);
		var configuracao = configuracao();
		var usadas = repositorio.contarComHoras(certificado.getMonitor());
		return new PreviaAval(configuracao.horasPara(usadas), usadas, configuracao.getMonitoriasComHoras());
	}

	/** RN004, RN005, RN008 e RN017. */
	public void aprovar(CertificadoIdentificador identificador, Optional<String> observacao) {
		Objects.requireNonNull(observacao);
		var certificado = buscarAutorizado(identificador, CertificadoAutorizacoes::getAprovar);
		var copia = copiaAssinatura();
		var horas = configuracao().horasPara(repositorio.contarComHoras(certificado.getMonitor()));
		var agora = LocalDateTime.now();
		var aprovado = certificado.aprovar(proximoCodigo(agora.toLocalDate()), horas, copia, usuario(), observacao,
				agora);
		repositorio.alterar(aprovado);
		publicador.publicar(new CertificadoAprovado(identificador, aprovado.getMonitor(), nomeMateria(aprovado),
				aprovado.getSemestre().toString(), aprovado.getCodigo().orElseThrow().toString()));
	}

	/** RN009 e RN017: a recusa exige justificativa. */
	public void recusar(CertificadoIdentificador identificador, String justificativa) {
		var certificado = buscarAutorizado(identificador, CertificadoAutorizacoes::getRecusar);
		var recusado = certificado.recusar(justificativa, usuario(), LocalDateTime.now());
		repositorio.alterar(recusado);
		publicador.publicar(new CertificadoRecusado(identificador, recusado.getMonitor(), nomeMateria(recusado),
				recusado.getSemestre().toString(), recusado.getJustificativaRecusa().orElseThrow()));
	}

	/** RN009 e RN010: o recusado volta a aguardar o aval, se não há outro ativo. */
	public void reabrir(CertificadoIdentificador identificador) {
		var certificado = buscarAutorizado(identificador, CertificadoAutorizacoes::getReabrir);
		Validate.validState(!repositorio.existeAtivo(certificado.getMonitor(), certificado.getMateria(),
				certificado.getSemestre()), JA_ATIVO);
		repositorio.alterar(certificado.reabrir(usuario(), LocalDateTime.now()));
	}

	/** RN011 e RN017: cancela a versão atual e emite a nova. Devolve o identificador da nova versão. */
	public CertificadoIdentificador reemitir(CertificadoIdentificador identificador) {
		var certificado = buscarAutorizado(identificador, CertificadoAutorizacoes::getReemitir);
		var copia = copiaAssinatura();
		var horasAtuais = configuracao().getHorasPorMonitoria();
		var agora = LocalDateTime.now();
		var eu = usuario();
		repositorio.alterar(certificado.substituir(eu, agora));
		var nova = repositorio.incluir(
				certificado.reemitida(proximoCodigo(agora.toLocalDate()), horasAtuais, copia, eu, agora));
		var novoIdentificador = nova.getIdentificador().orElseThrow();
		publicador.publicar(new CertificadoReemitido(novoIdentificador, nova.getMonitor(), nomeMateria(nova),
				nova.getSemestre().toString(), nova.getCodigo().orElseThrow().toString()));
		return novoIdentificador;
	}

	/** RN012 e RN017: o download fica bloqueado e a vaga de horas é liberada. */
	public void cancelar(CertificadoIdentificador identificador) {
		var certificado = buscarAutorizado(identificador, CertificadoAutorizacoes::getCancelar);
		var cancelado = certificado.cancelar(usuario(), LocalDateTime.now());
		repositorio.alterar(cancelado);
		publicador.publicar(new CertificadoCancelado(identificador, cancelado.getMonitor(), nomeMateria(cancelado),
				cancelado.getSemestre().toString()));
	}

	/** RN013: o resumo de horas de quem está logado. */
	public ResumoHoras resumo() {
		validarAutorizacao(Optional.empty(), CertificadoAutorizacoes::getBuscar);
		var eu = usuario();
		return new ResumoHoras(repositorio.contarComHoras(eu), configuracao().getMonitoriasComHoras(),
				repositorio.somarHoras(eu));
	}

	/** RN015: qualquer pessoa, sem login, consulta o certificado pelo código público. */
	public Optional<Certificado> verificar(CodigoCertificado codigo) {
		Objects.requireNonNull(codigo);
		return repositorio.buscarPorCodigo(codigo);
	}
}
