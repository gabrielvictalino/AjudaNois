package br.com.ajudanois.ajudanois.dominio.sala.atividade;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Comparator;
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
import br.com.ajudanois.ajudanois.dominio.evento.IPublicadorEventos;
import br.com.ajudanois.ajudanois.dominio.sala.atividade.spi.IAtividadeRepositorio;
import dev.sauloaraujo.d5.framework.dominio.impl.AgregadoServicoAbstrato;
import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;

/**
 * Regras da F05 - Atividades, do lado da atividade: publicação, edição e exclusão (RN001, RN002,
 * RN003, RN009, RN011, RN017 e RN018). Quem "gerencia" é o monitor alocado na sala, um professor da
 * sala ou o coordenador.
 */
public final class AtividadeServico
		extends AgregadoServicoAbstrato<AtividadeIdentificador, Atividade, AtividadeAutorizacoes> {
	public static final String IDENTIFICADOR_INEXISTENTE_MODELO = "Não existe atividade com o identificador %s";
	public static final String IDENTIFICADOR_EXISTENTE_MODELO = "Já existe uma atividade com o identificador %s";
	public static final String SALA_INEXISTENTE_MODELO = "Não existe sala com o identificador %s";
	public static final String SOMENTE_QUEM_GERENCIA = "Só o monitor, o professor da sala e a coordenação publicam atividades";
	public static final String SALA_EXCLUIDA = "A sala foi excluída";
	public static final String SALA_ARQUIVADA = "A sala está arquivada: não é possível publicar, editar nem excluir atividades";
	public static final String INCLUSAO_INDEVIDA = "A atividade nova é publicada agora, por quem está logado";
	public static final String PRAZO_PASSADO = "O prazo da atividade precisa ser depois de agora";
	public static final String PRAZO_MINIMO = "O novo prazo precisa ser pelo menos 1 hora depois de agora";
	public static final String IMUTAVEIS = "A sala, o autor e a publicação da atividade não mudam";
	public static final String QUESTOES_BLOQUEADAS = "Depois da primeira entrega, as questões, os pontos e o gabarito não mudam";
	public static final String REGRAS_BLOQUEADAS = "As regras de atraso não mudam depois da primeira entrega atrasada";
	public static final String PRAZO_FINAL_BLOQUEADO = "Depois da primeira entrega atrasada, o prazo final para atrasos só pode ser prorrogado";
	public static final String COM_ENTREGAS = "A atividade já tem entregas e não pode ser excluída";

	private final IAtividadeRepositorio repositorio;
	private final ISalaRepositorio salaRepositorio;
	private final IPublicadorEventos publicador;
	private final Clock relogio;

	public AtividadeServico(ISegurancaServico segurancaServico, IAtividadeRepositorio repositorio,
			ISalaRepositorio salaRepositorio, IPublicadorEventos publicador) {
		this(segurancaServico, repositorio, salaRepositorio, publicador, Clock.systemDefaultZone());
	}

	/** Com o relógio dado, para os testes avançarem o tempo (RN005 e RN018). */
	public AtividadeServico(ISegurancaServico segurancaServico, IAtividadeRepositorio repositorio,
			ISalaRepositorio salaRepositorio, IPublicadorEventos publicador, Clock relogio) {
		super(segurancaServico, repositorio, IDENTIFICADOR_EXISTENTE_MODELO, IDENTIFICADOR_INEXISTENTE_MODELO);
		this.repositorio = Objects.requireNonNull(repositorio);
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

	/** RN001: monitor alocado, professor da sala ou coordenador. */
	public boolean gerencia(Sala sala) {
		Objects.requireNonNull(sala);
		var eu = usuario();
		return possui(Autorizacao.COORDENADOR) || sala.ehProfessor(eu) || sala.getMonitores().contains(eu);
	}

	private Sala sala(SalaIdentificador identificador) {
		validarExistencia(salaRepositorio::existePorIdentificador, identificador, SALA_INEXISTENTE_MODELO);
		return salaRepositorio.buscarPorIdentificador(identificador);
	}

	private Optional<Sala> salaSeExistir(SalaIdentificador identificador) {
		return Optional.of(identificador).filter(salaRepositorio::existePorIdentificador)
				.map(salaRepositorio::buscarPorIdentificador);
	}

	@Override
	public AtividadeAutorizacoes criarAutorizacoes(Optional<AtividadeIdentificador> identificador) {
		Objects.requireNonNull(identificador);
		var logado = possui(Autorizacao.COORDENADOR) || possui(Autorizacao.PROFESSOR) || possui(Autorizacao.ALUNO);
		var atividade = identificador.filter(repositorio::existePorIdentificador)
				.map(repositorio::buscarPorIdentificador);
		if (atividade.isEmpty()) {
			// Sem atividade: publicar depende da sala, conferida na publicação.
			return new AtividadeAutorizacoes(logado, logado, false, false, false, false);
		}
		var atual = atividade.get();
		var id = atual.getIdentificador().orElseThrow();
		var sala = salaSeExistir(atual.getSala());
		var eu = usuario();
		var gerencia = sala.map(this::gerencia).orElse(possui(Autorizacao.COORDENADOR));
		var ativa = sala.filter(registro -> registro.getSituacao() == SituacaoSala.ATIVA).isPresent();
		var aluno = sala.filter(registro -> registro.ehAluno(eu)).isPresent();
		var buscar = gerencia || aluno || repositorio.possuiEntregaDe(id, eu);
		var entregar = aluno && ativa && atual.aceitaEntregaEm(agora()) && !repositorio.possuiEntregaDe(id, eu);
		// Excluir com entregas é recusado com a mensagem própria (RN011).
		return new AtividadeAutorizacoes(logado, buscar, gerencia && ativa, gerencia && ativa, gerencia, entregar);
	}

	/** RN001 a RN003, RN005, RN015 e RN016: publica agora, por quem está logado, e avisa os alunos. */
	public Atividade publicar(SalaIdentificador sala, String titulo, Optional<String> instrucoes, LocalDateTime prazo,
			List<Questao> questoes, RegraAtraso atraso) {
		Objects.requireNonNull(sala);
		var publicada = incluir(Atividade.publicar(sala, titulo, instrucoes, prazo, questoes, atraso, usuario(),
				agora()));
		avisarAlunos(publicada);
		return publicada;
	}

	/** EX01: o aviso da atividade nova vai por e-mail aos alunos da sala. */
	private void avisarAlunos(Atividade atividade) {
		var sala = salaRepositorio.buscarPorIdentificador(atividade.getSala());
		var alunos = sala.getAlunos().stream().sorted(Comparator.comparing(Email::toString)).toList();
		if (!alunos.isEmpty()) {
			publicador.publicar(new AtividadePublicada(atividade.getIdentificador().orElseThrow(), sala.getNome(),
					atividade.getTitulo(), atividade.getPrazo(), alunos));
		}
	}

	/** RN009, RN017 e RN018: o que pode mudar é conferido em {@link #validarAlteracao(Atividade)}. */
	public void editar(AtividadeIdentificador identificador, String titulo, Optional<String> instrucoes,
			LocalDateTime prazo, List<Questao> questoes, RegraAtraso atraso) {
		Objects.requireNonNull(identificador);
		validarAutorizacao(Optional.of(identificador), AtividadeAutorizacoes::getAlterar);
		validarExistencia(identificador);
		alterar(repositorio.buscarPorIdentificador(identificador).editada(titulo, instrucoes, prazo, questoes, atraso,
				agora()));
	}

	private void validarSalaAtiva(Sala sala) {
		Validate.validState(sala.getSituacao() != SituacaoSala.EXCLUIDA, SALA_EXCLUIDA);
		Validate.validState(sala.getSituacao() == SituacaoSala.ATIVA, SALA_ARQUIVADA);
	}

	/** RN001 e RN018. */
	@Override
	protected void validarInclusao(Atividade agregado) {
		Objects.requireNonNull(agregado);
		var agora = agora();
		var nova = agregado.getIdentificador().isEmpty() && agregado.getEditadaEm().isEmpty()
				&& agregado.getAutor().equals(usuario()) && !agregado.getPublicadaEm().isAfter(agora)
				&& agregado.getPublicadaEm().isAfter(agora.minusMinutes(1));
		Validate.isTrue(nova, INCLUSAO_INDEVIDA);
		var sala = sala(agregado.getSala());
		Validate.validState(gerencia(sala), SOMENTE_QUEM_GERENCIA);
		validarSalaAtiva(sala);
		Validate.isTrue(agregado.getPrazo().isAfter(agora), PRAZO_PASSADO);
	}

	/** RN001, RN009, RN017 e RN018. */
	@Override
	protected void validarAlteracao(Atividade agregado) {
		Objects.requireNonNull(agregado);
		var identificador = agregado.getIdentificador().orElseThrow();
		var atual = repositorio.buscarPorIdentificador(identificador);
		Validate.isTrue(agregado.getSala().equals(atual.getSala()) && agregado.getAutor().equals(atual.getAutor())
				&& agregado.getPublicadaEm().equals(atual.getPublicadaEm()), IMUTAVEIS);
		validarSalaAtiva(sala(atual.getSala()));
		if (!agregado.getPrazo().equals(atual.getPrazo())) {
			Validate.isTrue(!agregado.getPrazo().isBefore(agora().plusHours(1)), PRAZO_MINIMO);
		}
		if (!agregado.getQuestoes().equals(atual.getQuestoes())) {
			Validate.validState(!repositorio.possuiEntrega(identificador), QUESTOES_BLOQUEADAS);
		}
		var regraAtual = atual.getAtraso();
		var regraNova = agregado.getAtraso();
		var mudouRegras = !regraNova.mesmasRegras(regraAtual);
		var antecipouPrazoFinal = !regraAtual.prorrogaOuMantemPrazoFinal(regraNova);
		if ((mudouRegras || antecipouPrazoFinal) && repositorio.possuiEntregaAtrasada(identificador)) {
			Validate.validState(!mudouRegras, REGRAS_BLOQUEADAS);
			throw new IllegalStateException(PRAZO_FINAL_BLOQUEADO);
		}
	}

	/** RN001 e RN011. */
	@Override
	protected void validarExclusao(AtividadeIdentificador identificador) {
		Objects.requireNonNull(identificador);
		validarSalaAtiva(sala(repositorio.buscarPorIdentificador(identificador).getSala()));
		Validate.validState(!repositorio.possuiEntrega(identificador), COM_ENTREGAS);
	}
}
