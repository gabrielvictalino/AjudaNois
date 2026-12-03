package br.com.ajudanois.ajudanois.dominio.sala.avaliacaoavulsa;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import org.apache.commons.lang3.Validate;

import br.com.ajudanois.ajudanois.dominio.Autorizacao;
import br.com.ajudanois.ajudanois.dominio.Email;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.Sala;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.SalaIdentificador;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.SituacaoSala;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.spi.ISalaRepositorio;
import br.com.ajudanois.ajudanois.dominio.sala.avaliacao.AvaliacaoAnonima;
import br.com.ajudanois.ajudanois.dominio.sala.avaliacao.IAvaliacao;
import br.com.ajudanois.ajudanois.dominio.sala.avaliacao.SituacaoAvaliacao;
import br.com.ajudanois.ajudanois.dominio.sala.avaliacaoavulsa.spi.IAvaliacaoAvulsaRepositorio;
import dev.sauloaraujo.d5.framework.dominio.impl.AgregadoServicoAbstrato;
import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;
import dev.sauloaraujo.d5.framework.dominio.spi.NaoAutorizadoExcecao;

/** Regras da avaliação avulsa da F13 - Avaliação. */
public final class AvaliacaoAvulsaServico
		extends AgregadoServicoAbstrato<AvaliacaoAvulsaIdentificador, AvaliacaoAvulsa, AvaliacaoAvulsaAutorizacoes> {
	public static final String IDENTIFICADOR_INEXISTENTE_MODELO = "Não existe avaliação avulsa com o identificador %s";
	public static final String IDENTIFICADOR_EXISTENTE_MODELO = "Já existe uma avaliação avulsa com o identificador %s";
	public static final String SALA_INEXISTENTE_MODELO = "Não existe sala com o identificador %s";
	public static final String AUTOR_INDEVIDO = "A avaliação é enviada em nome de quem está logado";
	public static final String ENVIO_INDEVIDO = "A avaliação é enviada agora, sem edição, exclusão nem ocultação";
	public static final String NAO_E_ALUNO_DA_SALA = "Só os alunos ativos da sala avaliam o monitor";
	public static final String NAO_E_MONITOR_DA_SALA = "Escolha um monitor da sala";
	public static final String SALA_NAO_ATIVA = "A sala não está ativa: as avaliações ficam só para leitura";
	public static final String LIMITE_MENSAL_MODELO = "Você já enviou uma avaliação avulsa nesta sala neste mês. "
			+ "Poderá enviar outra a partir de %s";
	public static final String ALTERACAO_INDEVIDA = "Na avaliação só o texto pode ser editado";
	public static final String LEITURA_INDEVIDA = "Só os professores da sala e a coordenação leem as avaliações";

	private static final DateTimeFormatter DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

	private final IAvaliacaoAvulsaRepositorio repositorio;
	private final ISalaRepositorio salaRepositorio;

	public AvaliacaoAvulsaServico(ISegurancaServico segurancaServico, IAvaliacaoAvulsaRepositorio repositorio,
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

	private static LocalDateTime agora() {
		return LocalDateTime.now();
	}

	/**
	 * RN001 e RN010: só alunos enviam; com uma avaliação, só o autor a busca (com o autor), edita,
	 * exclui e oculta. A leitura de quem não é o autor é pelo {@link #lerDaSala(SalaIdentificador)}.
	 */
	@Override
	public AvaliacaoAvulsaAutorizacoes criarAutorizacoes(Optional<AvaliacaoAvulsaIdentificador> identificador) {
		Objects.requireNonNull(identificador);
		var aluno = possui(Autorizacao.ALUNO);
		var avaliacao = identificador.filter(repositorio::existePorIdentificador)
				.map(repositorio::buscarPorIdentificador);
		if (avaliacao.isEmpty()) {
			var leitor = possui(Autorizacao.PROFESSOR) || possui(Autorizacao.COORDENADOR);
			return new AvaliacaoAvulsaAutorizacoes(aluno, aluno || leitor, aluno, aluno, aluno);
		}
		var atual = avaliacao.get();
		var autor = aluno && atual.enviadaPor(usuario());
		var ativa = atual.getSituacao() != SituacaoAvaliacao.EXCLUIDA;
		return new AvaliacaoAvulsaAutorizacoes(aluno, autor, autor && ativa && salaAtiva(atual.getSala()),
				autor && ativa, autor && !atual.isOcultaDoAutor());
	}

	private boolean salaAtiva(SalaIdentificador sala) {
		return salaRepositorio.existePorIdentificador(sala)
				&& salaRepositorio.buscarPorIdentificador(sala).getSituacao() == SituacaoSala.ATIVA;
	}

	private Sala sala(SalaIdentificador identificador) {
		validarExistencia(salaRepositorio::existePorIdentificador, identificador, SALA_INEXISTENTE_MODELO);
		return salaRepositorio.buscarPorIdentificador(identificador);
	}

	/** O aluno logado envia a avaliação avulsa do monitor da sala (RN002). */
	public AvaliacaoAvulsa enviar(SalaIdentificador sala, Email monitor, String texto) {
		Objects.requireNonNull(sala);
		Objects.requireNonNull(monitor);
		Objects.requireNonNull(texto);
		return incluir(AvaliacaoAvulsa.nova(sala, usuario(), monitor, texto, agora()));
	}

	/** RN002, RN003 e RN012. */
	@Override
	protected void validarInclusao(AvaliacaoAvulsa agregado) {
		Objects.requireNonNull(agregado);
		Validate.isTrue(agregado.enviadaPor(usuario()), AUTOR_INDEVIDO);
		Validate.isTrue(agregado.getSituacao() == SituacaoAvaliacao.ENVIADA && !agregado.isOcultaDoAutor()
				&& agregado.getEnviadaEm().toLocalDate().equals(LocalDate.now()), ENVIO_INDEVIDO);
		var sala = sala(agregado.getSala());
		Validate.validState(sala.getSituacao() == SituacaoSala.ATIVA, SALA_NAO_ATIVA);
		Validate.validState(sala.ehAluno(agregado.getAutor()), NAO_E_ALUNO_DA_SALA);
		Validate.isTrue(sala.getMonitores().contains(agregado.getMonitor()), NAO_E_MONITOR_DA_SALA);
		var inicioDoMes = agregado.getEnviadaEm().toLocalDate().withDayOfMonth(1);
		Validate.validState(
				!repositorio.existeDoAutorNaSalaDesde(agregado.getAutor(), agregado.getSala(),
						inicioDoMes.atStartOfDay()),
				LIMITE_MENSAL_MODELO, inicioDoMes.plusMonths(1).format(DATA));
	}

	/**
	 * RN003: se o aluno logado já avaliou na sala neste mês, o dia em que pode enviar outra avaliação
	 * avulsa.
	 */
	public Optional<LocalDate> proximoEnvio(SalaIdentificador sala) {
		Objects.requireNonNull(sala);
		var inicioDoMes = LocalDate.now().withDayOfMonth(1);
		return repositorio.existeDoAutorNaSalaDesde(usuario(), sala, inicioDoMes.atStartOfDay())
				? Optional.of(inicioDoMes.plusMonths(1))
				: Optional.empty();
	}

	/** RN010: na edição, só o texto muda; a sala arquivada não aceita edição (RN012). */
	@Override
	protected void validarAlteracao(AvaliacaoAvulsa agregado) {
		Objects.requireNonNull(agregado);
		var atual = repositorio.buscarPorIdentificador(agregado.getIdentificador().orElseThrow());
		Validate.isTrue(agregado.getSala().equals(atual.getSala()) && agregado.getAutor().equals(atual.getAutor())
				&& agregado.getMonitor().equals(atual.getMonitor())
				&& agregado.getEnviadaEm().equals(atual.getEnviadaEm())
				&& agregado.getExcluidaEm().equals(atual.getExcluidaEm())
				&& agregado.isOcultaDoAutor() == atual.isOcultaDoAutor() && agregado.getEditadaEm().isPresent(),
				ALTERACAO_INDEVIDA);
		Validate.validState(atual.getSituacao() != SituacaoAvaliacao.EXCLUIDA, AvaliacaoAvulsa.JA_EXCLUIDA);
		Validate.validState(sala(atual.getSala()).getSituacao() == SituacaoSala.ATIVA, SALA_NAO_ATIVA);
	}

	/** RN010: o aluno troca o texto da própria avaliação. */
	public void editar(AvaliacaoAvulsaIdentificador identificador, String texto) {
		Objects.requireNonNull(identificador);
		Objects.requireNonNull(texto);
		validarAutorizacao(Optional.of(identificador), AvaliacaoAvulsaAutorizacoes::getAlterar);
		validarExistencia(identificador);
		alterar(repositorio.buscarPorIdentificador(identificador).editar(texto, agora()));
	}

	/**
	 * RN010: a avaliação excluída continua para quem lê, só como "excluída pelo aluno", e não libera
	 * outra no mesmo mês (RN003).
	 */
	@Override
	public void excluir(AvaliacaoAvulsaIdentificador identificador) {
		Objects.requireNonNull(identificador);
		validarAutorizacao(Optional.of(identificador), AvaliacaoAvulsaAutorizacoes::getExcluir);
		validarExistencia(identificador);
		repositorio.alterar(repositorio.buscarPorIdentificador(identificador).excluir(agora()));
	}

	/** RN011: some da lista do aluno, sem mudar o que o professor e a coordenação veem. */
	public void ocultar(AvaliacaoAvulsaIdentificador identificador) {
		Objects.requireNonNull(identificador);
		validarAutorizacao(Optional.of(identificador), AvaliacaoAvulsaAutorizacoes::getOcultar);
		validarExistencia(identificador);
		repositorio.alterar(repositorio.buscarPorIdentificador(identificador).ocultar());
	}

	/** RN009: lê quem é professor da sala ou coordenador. */
	public boolean podeLer(SalaIdentificador sala) {
		Objects.requireNonNull(sala);
		if (possui(Autorizacao.COORDENADOR)) {
			return true;
		}
		return possui(Autorizacao.PROFESSOR) && salaRepositorio.existePorIdentificador(sala)
				&& salaRepositorio.buscarPorIdentificador(sala).ehProfessor(usuario());
	}

	/**
	 * RN008 e RN009: as avaliações avulsas da sala para quem lê, cada uma pelo proxy
	 * {@link AvaliacaoAnonima}, que não entrega o autor.
	 */
	public List<IAvaliacao> lerDaSala(SalaIdentificador sala) {
		Objects.requireNonNull(sala);
		sala(sala);
		if (!podeLer(sala)) {
			throw new NaoAutorizadoExcecao(LEITURA_INDEVIDA);
		}
		return repositorio.daSala(sala).stream().<IAvaliacao>map(AvaliacaoAnonima::new).toList();
	}

	/** RN009: as salas com avaliação avulsa, só para a coordenação, que lê as de todas as salas. */
	public List<SalaIdentificador> salasAvaliadas() {
		if (!possui(Autorizacao.COORDENADOR)) {
			throw new NaoAutorizadoExcecao(LEITURA_INDEVIDA);
		}
		return repositorio.salasAvaliadas();
	}

	/** RN011: as avaliações avulsas que o aluno logado enviou e não ocultou. */
	public List<AvaliacaoAvulsa> minhas() {
		return repositorio.visiveisAoAutor(usuario());
	}
}
