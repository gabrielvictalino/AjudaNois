package br.com.ajudanois.ajudanois.dominio.sala.relatoriomonitoria;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.Optional;

import org.apache.commons.lang3.Validate;

import br.com.ajudanois.ajudanois.dominio.Autorizacao;
import br.com.ajudanois.ajudanois.dominio.Email;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.SalaIdentificador;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.SituacaoSala;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.spi.ISalaRepositorio;
import br.com.ajudanois.ajudanois.dominio.sala.relatoriomonitoria.spi.IRelatorioMonitoriaRepositorio;
import dev.sauloaraujo.d5.framework.dominio.impl.AgregadoServicoAbstrato;
import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;

/**
 * Regras da F12 - Relatório de monitoria. Os monitores e os professores de cada sala são os que a
 * F04 guarda na sala.
 */
public final class RelatorioMonitoriaServico extends
		AgregadoServicoAbstrato<RelatorioMonitoriaIdentificador, RelatorioMonitoria, RelatorioMonitoriaAutorizacoes> {
	public static final String IDENTIFICADOR_INEXISTENTE_MODELO = "Não existe relatório de monitoria com o identificador %s";
	public static final String IDENTIFICADOR_EXISTENTE_MODELO = "Já existe um relatório de monitoria com o identificador %s";
	public static final String SALA_INEXISTENTE_MODELO = "Não existe sala com o identificador %s";
	public static final String NAO_E_MONITOR = "Você só escreve relatórios das salas ativas em que é monitor";
	public static final String NAO_ENVIA = "Você não é mais monitor desta sala ativa: o rascunho não pode ser enviado";
	public static final String AUTOR_INDEVIDO = "O relatório é sempre de quem o escreve";
	public static final String SALA_NAO_MUDA = "A sala do relatório não pode ser trocada";
	public static final String FIM_NO_FUTURO = "A data de fim do período não pode estar no futuro";
	public static final String ENVIADO_NAO_EDITA = "Um relatório enviado não pode mais ser editado";
	public static final String SITUACAO_INDEVIDA = "O relatório é salvo como rascunho: ele só muda de situação ao ser enviado ou excluído";

	private final IRelatorioMonitoriaRepositorio repositorio;
	private final ISalaRepositorio salaRepositorio;

	public RelatorioMonitoriaServico(ISegurancaServico segurancaServico, IRelatorioMonitoriaRepositorio repositorio,
			ISalaRepositorio salaRepositorio) {
		super(segurancaServico, repositorio, IDENTIFICADOR_EXISTENTE_MODELO, IDENTIFICADOR_INEXISTENTE_MODELO);
		this.repositorio = Objects.requireNonNull(repositorio);
		this.salaRepositorio = Objects.requireNonNull(salaRepositorio);
	}

	private boolean possui(Autorizacao autorizacao) {
		return getSegurancaServico().possuiAutorizacao(autorizacao.name());
	}

	private Email usuario() {
		return new Email(getSegurancaServico().getUsuario());
	}

	/** RN001 e RN009: monitor da sala, que está ativa. */
	private boolean monitorDaSalaAtiva(SalaIdentificador identificador, Email pessoa) {
		if (!salaRepositorio.existePorIdentificador(identificador)) {
			return false;
		}
		var sala = salaRepositorio.buscarPorIdentificador(identificador);
		return sala.getSituacao() == SituacaoSala.ATIVA && sala.getMonitores().contains(pessoa);
	}

	/** RN002: o coordenador lê todas as salas; o professor, só as em que leciona. */
	private boolean leitorDaSala(SalaIdentificador identificador, Email pessoa) {
		if (possui(Autorizacao.COORDENADOR)) {
			return true;
		}
		return possui(Autorizacao.PROFESSOR) && salaRepositorio.existePorIdentificador(identificador)
				&& salaRepositorio.buscarPorIdentificador(identificador).ehProfessor(pessoa);
	}

	/** RN001, RN002 e RN006 a RN009. */
	@Override
	public RelatorioMonitoriaAutorizacoes criarAutorizacoes(Optional<RelatorioMonitoriaIdentificador> identificador) {
		Objects.requireNonNull(identificador);
		var aluno = possui(Autorizacao.ALUNO);
		var eu = usuario();
		// Escreve quem é monitor de alguma sala ativa; lê quem lê salas ou já escreveu relatórios.
		var escreve = aluno && repositorio.existeSalaAtivaComMonitor(eu);
		var relatorio = identificador.filter(repositorio::existePorIdentificador).map(repositorio::buscarPorIdentificador);
		if (relatorio.isEmpty()) {
			// Sem relatório: vale o papel; a existência é conferida depois, com a mensagem própria.
			var le = possui(Autorizacao.COORDENADOR) || possui(Autorizacao.PROFESSOR) || escreve
					|| (aluno && repositorio.existePorMonitor(eu));
			return new RelatorioMonitoriaAutorizacoes(escreve, le, aluno, aluno, le, aluno);
		}

		var atual = relatorio.get();
		var autor = atual.escritoPor(eu);
		var visualiza = atual.legivelPor(eu, leitorDaSala(atual.getSala(), eu));
		var buscar = visualiza && atual.getSituacao() != SituacaoRelatorio.EXCLUIDO;
		var editavel = autor && atual.rascunho();
		return new RelatorioMonitoriaAutorizacoes(escreve, buscar, editavel,
				autor && atual.getSituacao() != SituacaoRelatorio.EXCLUIDO, visualiza, editavel);
	}

	private static boolean semEnvio(RelatorioMonitoria agregado) {
		return agregado.rascunho() && agregado.getEnviadoEm().isEmpty() && agregado.getExcluidoEm().isEmpty();
	}

	/** RN004: o fim do período não está no futuro. */
	private static void validarPeriodo(RelatorioMonitoria agregado) {
		Validate.isTrue(agregado.getPeriodo().terminaAte(LocalDate.now()), FIM_NO_FUTURO);
	}

	/** RN001, RN004 e RN006: o rascunho é de quem o escreve, na sala ativa em que é monitor. */
	@Override
	protected void validarInclusao(RelatorioMonitoria agregado) {
		Objects.requireNonNull(agregado);
		Validate.isTrue(semEnvio(agregado), SITUACAO_INDEVIDA);
		Validate.isTrue(agregado.escritoPor(usuario()), AUTOR_INDEVIDO);
		validarPeriodo(agregado);
		validarExistencia(salaRepositorio::existePorIdentificador, agregado.getSala(), SALA_INEXISTENTE_MODELO);
		Validate.validState(monitorDaSalaAtiva(agregado.getSala(), usuario()), NAO_E_MONITOR);
	}

	/** RN001, RN004, RN006 e RN007: só o rascunho muda, e a sala e o autor continuam os mesmos. */
	@Override
	protected void validarAlteracao(RelatorioMonitoria agregado) {
		Objects.requireNonNull(agregado);
		var atual = repositorio.buscarPorIdentificador(agregado.getIdentificador().orElseThrow());
		Validate.isTrue(semEnvio(agregado), SITUACAO_INDEVIDA);
		Validate.isTrue(agregado.getSala().equals(atual.getSala()), SALA_NAO_MUDA);
		Validate.isTrue(agregado.getMonitor().equals(atual.getMonitor()), AUTOR_INDEVIDO);
		validarPeriodo(agregado);
		Validate.validState(atual.rascunho(), ENVIADO_NAO_EDITA);
	}

	/**
	 * RN006 e RN008: o rascunho excluído é apagado; o enviado passa a excluído e continua na lista,
	 * sem o conteúdo.
	 */
	@Override
	public void excluir(RelatorioMonitoriaIdentificador identificador) {
		Objects.requireNonNull(identificador);
		validarAutorizacao(Optional.of(identificador), RelatorioMonitoriaAutorizacoes::getExcluir);
		validarExistencia(identificador);
		var relatorio = repositorio.buscarPorIdentificador(identificador);
		if (relatorio.rascunho()) {
			repositorio.excluir(identificador);
		} else {
			repositorio.alterar(relatorio.marcarExcluido(LocalDateTime.now()));
		}
	}

	/** RN007 e RN009: o autor envia o rascunho, se ainda é monitor da sala ativa. */
	public void enviar(RelatorioMonitoriaIdentificador identificador) {
		Objects.requireNonNull(identificador);
		validarAutorizacao(Optional.of(identificador), RelatorioMonitoriaAutorizacoes::getEnviar);
		validarExistencia(identificador);
		var relatorio = repositorio.buscarPorIdentificador(identificador);
		Validate.validState(monitorDaSalaAtiva(relatorio.getSala(), usuario()), NAO_ENVIA);
		repositorio.alterar(relatorio.enviar(LocalDateTime.now()));
	}
}
