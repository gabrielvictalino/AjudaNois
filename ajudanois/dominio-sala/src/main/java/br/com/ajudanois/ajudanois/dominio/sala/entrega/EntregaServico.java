package br.com.ajudanois.ajudanois.dominio.sala.entrega;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

import org.apache.commons.lang3.Validate;

import br.com.ajudanois.ajudanois.dominio.Autorizacao;
import br.com.ajudanois.ajudanois.dominio.Email;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.Sala;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.SalaIdentificador;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.SituacaoSala;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.spi.ISalaRepositorio;
import br.com.ajudanois.ajudanois.dominio.evento.IPublicadorEventos;
import br.com.ajudanois.ajudanois.dominio.sala.atividade.Atividade;
import br.com.ajudanois.ajudanois.dominio.sala.atividade.AtividadeIdentificador;
import br.com.ajudanois.ajudanois.dominio.sala.atividade.AtividadeServico;
import br.com.ajudanois.ajudanois.dominio.sala.atividade.Nota;
import br.com.ajudanois.ajudanois.dominio.sala.atividade.spi.IAtividadeRepositorio;
import br.com.ajudanois.ajudanois.dominio.sala.entrega.spi.IEntregaRepositorio;
import dev.sauloaraujo.d5.framework.dominio.impl.AgregadoServicoAbstrato;
import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;

/**
 * Regras da F05 - Atividades, do lado da entrega: a entrega única do aluno (RN004, RN005 e RN016), a
 * correção manual e a revisão (RN007 e RN008) e a situação de cada aluno (RN010).
 */
public final class EntregaServico extends AgregadoServicoAbstrato<EntregaIdentificador, Entrega, EntregaAutorizacoes> {
	public static final String IDENTIFICADOR_INEXISTENTE_MODELO = "Não existe entrega com o identificador %s";
	public static final String IDENTIFICADOR_EXISTENTE_MODELO = "Já existe uma entrega com o identificador %s";
	public static final String SOMENTE_ALUNOS = "Somente os alunos da sala entregam a atividade";
	public static final String SALA_ARQUIVADA = "A sala está arquivada: não recebe entregas";
	public static final String JA_ENTREGUE = "Você já entregou esta atividade";
	public static final String INCLUSAO_INDEVIDA = "A entrega é feita agora, pelo próprio aluno, sem correção";
	public static final String SOMENTE_PELA_CORRECAO = "As respostas não mudam depois da entrega; os pontos mudam pela correção";
	public static final String NAO_EXCLUIDA = "A entrega não é excluída";

	private final IEntregaRepositorio repositorio;
	private final IAtividadeRepositorio atividadeRepositorio;
	private final ISalaRepositorio salaRepositorio;
	private final IPublicadorEventos publicador;
	private final Clock relogio;

	public EntregaServico(ISegurancaServico segurancaServico, IEntregaRepositorio repositorio,
			IAtividadeRepositorio atividadeRepositorio, ISalaRepositorio salaRepositorio,
			IPublicadorEventos publicador) {
		this(segurancaServico, repositorio, atividadeRepositorio, salaRepositorio, publicador,
				Clock.systemDefaultZone());
	}

	/** Com o relógio dado, para os testes avançarem o tempo (RN005 e RN015). */
	public EntregaServico(ISegurancaServico segurancaServico, IEntregaRepositorio repositorio,
			IAtividadeRepositorio atividadeRepositorio, ISalaRepositorio salaRepositorio,
			IPublicadorEventos publicador, Clock relogio) {
		super(segurancaServico, repositorio, IDENTIFICADOR_EXISTENTE_MODELO, IDENTIFICADOR_INEXISTENTE_MODELO);
		this.repositorio = Objects.requireNonNull(repositorio);
		this.atividadeRepositorio = Objects.requireNonNull(atividadeRepositorio);
		this.salaRepositorio = Objects.requireNonNull(salaRepositorio);
		this.publicador = Objects.requireNonNull(publicador);
		this.relogio = Objects.requireNonNull(relogio);
	}

	public LocalDateTime agora() {
		return LocalDateTime.now(relogio).withNano(0);
	}

	private boolean possui(Autorizacao autorizacao) {
		return getSegurancaServico().possuiAutorizacao(autorizacao.name());
	}

	private Email usuario() {
		return new Email(getSegurancaServico().getUsuario());
	}

	private Atividade atividade(AtividadeIdentificador identificador) {
		validarExistencia(atividadeRepositorio::existePorIdentificador, identificador,
				AtividadeServico.IDENTIFICADOR_INEXISTENTE_MODELO);
		return atividadeRepositorio.buscarPorIdentificador(identificador);
	}

	private Optional<Sala> sala(SalaIdentificador identificador) {
		return Optional.of(identificador).filter(salaRepositorio::existePorIdentificador)
				.map(salaRepositorio::buscarPorIdentificador);
	}

	/** RN001: monitor alocado, professor da sala ou coordenador. */
	private boolean gerencia(Optional<Sala> sala) {
		var eu = usuario();
		return possui(Autorizacao.COORDENADOR)
				|| sala.filter(registro -> registro.ehProfessor(eu) || registro.getMonitores().contains(eu)).isPresent();
	}

	@Override
	public EntregaAutorizacoes criarAutorizacoes(Optional<EntregaIdentificador> identificador) {
		Objects.requireNonNull(identificador);
		var logado = possui(Autorizacao.COORDENADOR) || possui(Autorizacao.PROFESSOR) || possui(Autorizacao.ALUNO);
		var entrega = identificador.filter(repositorio::existePorIdentificador).map(repositorio::buscarPorIdentificador);
		if (entrega.isEmpty()) {
			// Sem entrega: entregar depende da atividade e da sala, conferidas na entrega.
			return new EntregaAutorizacoes(logado, logado, false);
		}
		var atual = entrega.get();
		var sala = Optional.of(atual.getAtividade()).filter(atividadeRepositorio::existePorIdentificador)
				.map(atividadeRepositorio::buscarPorIdentificador).flatMap(atividade -> sala(atividade.getSala()));
		var gerencia = gerencia(sala);
		// RN013: cada aluno vê só a própria entrega.
		return new EntregaAutorizacoes(logado, gerencia || atual.getAluno().equals(usuario()), gerencia);
	}

	/** RN004, RN005 e RN016: a entrega única do aluno logado, agora. */
	public Entrega entregar(AtividadeIdentificador identificador, List<RespostaQuestao> respostas) {
		Objects.requireNonNull(identificador);
		Objects.requireNonNull(respostas);
		var atividade = atividade(identificador);
		return incluir(Entrega.entregar(atividade, usuario(), respostas, agora()));
	}

	@Override
	protected void validarInclusao(Entrega agregado) {
		Objects.requireNonNull(agregado);
		var agora = agora();
		var eu = usuario();
		var nova = agregado.getIdentificador().isEmpty() && agregado.getAluno().equals(eu)
				&& agregado.getComentario().isEmpty() && !agregado.getEntregueEm().isAfter(agora)
				&& agregado.getEntregueEm().isAfter(agora.minusMinutes(1));
		Validate.isTrue(nova, INCLUSAO_INDEVIDA);
		var atividade = atividade(agregado.getAtividade());
		var sala = sala(atividade.getSala());
		Validate.validState(sala.filter(registro -> registro.ehAluno(eu)).isPresent(), SOMENTE_ALUNOS);
		Validate.validState(sala.get().getSituacao() == SituacaoSala.ATIVA, SALA_ARQUIVADA);
		Validate.validState(repositorio.buscarPorAtividadeEAluno(agregado.getAtividade(), eu).isEmpty(), JA_ENTREGUE);
		atividade.validarEntregaEm(agora);
	}

	@Override
	protected void validarAlteracao(Entrega agregado) {
		throw new IllegalStateException(SOMENTE_PELA_CORRECAO);
	}

	@Override
	protected void validarExclusao(EntregaIdentificador identificador) {
		throw new IllegalStateException(NAO_EXCLUIDA);
	}

	/**
	 * RN007 e RN008: os pontos das questões escritas e de PDF (pela posição da questão, começando em 0) e
	 * o comentário. Na revisão que muda a nota, o aluno é avisado por e-mail.
	 */
	public Entrega corrigir(EntregaIdentificador identificador, Map<Integer, BigDecimal> pontos,
			Optional<String> comentario) {
		Objects.requireNonNull(identificador);
		validarAutorizacao(Optional.of(identificador), EntregaAutorizacoes::getCorrigir);
		validarExistencia(identificador);
		var entrega = repositorio.buscarPorIdentificador(identificador);
		var atividade = atividade(entrega.getAtividade());
		var antes = entrega.nota(atividade).map(Nota::valor);
		var corrigida = entrega.corrigir(atividade, pontos, comentario, agora());
		repositorio.alterar(corrigida);
		var depois = corrigida.nota(atividade).map(Nota::valor);
		if (antes.isPresent() && depois.isPresent() && antes.get().compareTo(depois.get()) != 0) {
			var nomeSala = sala(atividade.getSala()).map(Sala::getNome).orElse("excluída");
			publicador.publicar(new NotaRevisada(identificador, entrega.getAluno(), nomeSala, atividade.getTitulo(),
					antes.get(), depois.get()));
		}
		return corrigida;
	}

	/** RN010: a situação do aluno na atividade, com ou sem entrega. */
	public SituacaoEntrega situacao(Atividade atividade, Optional<Entrega> entrega) {
		Objects.requireNonNull(atividade);
		Objects.requireNonNull(entrega);
		return entrega.map(Entrega::situacao).orElse(
				atividade.prazoTerminou(agora()) ? SituacaoEntrega.NAO_ENTREGUE : SituacaoEntrega.PENDENTE);
	}
}
