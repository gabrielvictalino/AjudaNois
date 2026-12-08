package br.com.ajudanois.ajudanois.dominio.sala.chamada;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

import org.apache.commons.lang3.Validate;

import br.com.ajudanois.ajudanois.dominio.Autorizacao;
import br.com.ajudanois.ajudanois.dominio.Email;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.Sala;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.SalaIdentificador;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.SituacaoSala;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.spi.ISalaRepositorio;
import br.com.ajudanois.ajudanois.dominio.sala.chamada.spi.IChamadaRepositorio;
import br.com.ajudanois.ajudanois.dominio.sala.postagem.Postagem;
import br.com.ajudanois.ajudanois.dominio.sala.postagem.PostagemIdentificador;
import br.com.ajudanois.ajudanois.dominio.sala.postagem.spi.IPostagemRepositorio;
import br.com.ajudanois.ajudanois.dominio.sala.tipopostagem.TipoPostagemSistema;
import dev.sauloaraujo.d5.framework.dominio.impl.AgregadoServicoAbstrato;
import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;

/**
 * Regras da F11 - Registro de presença. Quem "gerencia" a chamada é o monitor alocado na sala, um
 * professor da sala ou o coordenador (RN001).
 *
 * <p>Não há tarefa agendada para encerrar chamadas: a chamada aberta conta como encerrada quando o
 * prazo termina (RN006) ou quando a sala está arquivada (RN012). O serviço aplica isso ao ler a
 * chamada ({@link #atualizar(Chamada)}), e a próxima ação que grava a chamada grava também o
 * encerramento.
 */
public final class ChamadaServico extends AgregadoServicoAbstrato<ChamadaIdentificador, Chamada, ChamadaAutorizacoes> {
	public static final String IDENTIFICADOR_INEXISTENTE_MODELO = "Não existe chamada com o identificador %s";
	public static final String IDENTIFICADOR_EXISTENTE_MODELO = "Já existe uma chamada com o identificador %s";
	public static final String SALA_INEXISTENTE_MODELO = "Não existe sala com o identificador %s";
	public static final String SOMENTE_QUEM_GERENCIA = "Só o monitor, o professor da sala e a coordenação abrem chamadas";
	public static final String SALA_ARQUIVADA = "A sala está arquivada: não é possível abrir chamadas";
	public static final String SALA_EXCLUIDA = "A sala foi excluída";
	public static final String UMA_POR_DIA = "A sala já tem uma chamada hoje";
	public static final String INCLUSAO_INDEVIDA = "A chamada nova começa aberta agora, por quem está logado, sem presenças";
	public static final String ALTERACAO_INDEVIDA = "Na chamada, só o título muda";
	public static final String FORA_DA_SALA = "Você não faz parte desta sala";
	public static final String NAO_E_ALUNO_MODELO = "%s não é aluno da sala";
	public static final String LINK_INVALIDO = "Link de presença inválido: confira o endereço";
	public static final String AULA_NAO_COMECOU = "A chamada desta aula só pode ser aberta depois que a aula começar";
	public static final String AULA_INVALIDA = "Escolha uma aula publicada no mural desta sala";

	private static final int TENTATIVAS_CODIGO = 20;

	private final IChamadaRepositorio repositorio;
	private final ISalaRepositorio salaRepositorio;
	private final IPostagemRepositorio postagemRepositorio;
	private final Clock relogio;

	public ChamadaServico(ISegurancaServico segurancaServico, IChamadaRepositorio repositorio,
			ISalaRepositorio salaRepositorio, IPostagemRepositorio postagemRepositorio) {
		this(segurancaServico, repositorio, salaRepositorio, postagemRepositorio, Clock.systemDefaultZone());
	}

	/** Com o relógio dado, para os testes avançarem o tempo (RN006). */
	ChamadaServico(ISegurancaServico segurancaServico, IChamadaRepositorio repositorio,
			ISalaRepositorio salaRepositorio, IPostagemRepositorio postagemRepositorio, Clock relogio) {
		super(segurancaServico, repositorio, IDENTIFICADOR_EXISTENTE_MODELO, IDENTIFICADOR_INEXISTENTE_MODELO);
		this.repositorio = Objects.requireNonNull(repositorio);
		this.salaRepositorio = Objects.requireNonNull(salaRepositorio);
		this.postagemRepositorio = Objects.requireNonNull(postagemRepositorio);
		this.relogio = Objects.requireNonNull(relogio);
	}

	public LocalDateTime agora() {
		return LocalDateTime.now(relogio).withSecond(0).withNano(0);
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

	@Override
	public ChamadaAutorizacoes criarAutorizacoes(Optional<ChamadaIdentificador> identificador) {
		Objects.requireNonNull(identificador);
		var logado = possui(Autorizacao.COORDENADOR) || possui(Autorizacao.PROFESSOR) || possui(Autorizacao.ALUNO);
		var chamada = identificador.filter(repositorio::existePorIdentificador)
				.map(repositorio::buscarPorIdentificador);
		if (chamada.isEmpty()) {
			// Sem chamada: abrir depende da sala, conferida ao abrir; buscar é o painel do aluno.
			return new ChamadaAutorizacoes(logado, possui(Autorizacao.ALUNO), logado, false, logado, logado);
		}
		var atual = atualizar(chamada.get());
		// A sala apagada de vez (F04, RN012) deixa a chamada só para a coordenação.
		var sala = Optional.of(atual.getSala()).filter(salaRepositorio::existePorIdentificador)
				.map(salaRepositorio::buscarPorIdentificador);
		var eu = usuario();
		var gerencia = sala.map(this::gerencia).orElse(possui(Autorizacao.COORDENADOR));
		var aluno = sala.filter(registro -> registro.ehAluno(eu)).isPresent();
		var marcarPresenca = aluno && atual.alunoMarcaPresenca(agora()) && !atual.presente(eu);
		return new ChamadaAutorizacoes(gerencia, gerencia || aluno || atual.getAlunos().contains(eu), gerencia, false,
				gerencia, marcarPresenca);
	}

	/**
	 * A chamada como está agora: a aberta de uma sala arquivada fica encerrada (RN012). O fim do
	 * prazo (RN006) já é calculado pela própria chamada.
	 */
	public Chamada atualizar(Chamada chamada) {
		Objects.requireNonNull(chamada);
		var agora = agora();
		if (chamada.abertaEm(agora) && salaRepositorio.existePorIdentificador(chamada.getSala())
				&& salaRepositorio.buscarPorIdentificador(chamada.getSala()).getSituacao() != SituacaoSala.ATIVA) {
			return chamada.encerrar(agora);
		}
		return chamada;
	}

	public SituacaoChamada situacao(Chamada chamada) {
		return atualizar(chamada).situacaoEm(agora());
	}

	private Chamada carregar(ChamadaIdentificador identificador) {
		validarExistencia(identificador);
		return atualizar(repositorio.buscarPorIdentificador(identificador));
	}

	@Override
	public Chamada buscar(ChamadaIdentificador identificador) {
		return atualizar(super.buscar(identificador));
	}

	/** RN001, RN002 e RN012. */
	@Override
	protected void validarInclusao(Chamada agregado) {
		Objects.requireNonNull(agregado);
		var agora = agora();
		var nova = agregado.getIdentificador().isEmpty() && !agregado.isCancelada()
				&& agregado.getEncerradaEm().isEmpty() && agregado.getPresencas().isEmpty()
				&& agregado.getAbertaPor().equals(usuario()) && !agregado.getAbertaEm().isAfter(agora)
				&& agregado.getAbertaEm().isAfter(agora.minusMinutes(1));
		Validate.isTrue(nova, INCLUSAO_INDEVIDA);
		agregado.getCodigo().ifPresent(codigo -> Validate.validState(!repositorio.existeCodigo(codigo),
				"O link de presença já foi usado por outra chamada"));
		var sala = sala(agregado.getSala());
		Validate.validState(gerencia(sala), SOMENTE_QUEM_GERENCIA);
		Validate.validState(sala.getSituacao() != SituacaoSala.EXCLUIDA, SALA_EXCLUIDA);
		Validate.validState(sala.getSituacao() == SituacaoSala.ATIVA, SALA_ARQUIVADA);
		Validate.validState(!repositorio.existeNaoCanceladaNoDia(agregado.getSala(), agregado.getDia()), UMA_POR_DIA);
	}

	/** RN001 e RN014: sala, forma, link, abertura e presenças mudam só pelas ações próprias. */
	@Override
	protected void validarAlteracao(Chamada agregado) {
		Objects.requireNonNull(agregado);
		var atual = repositorio.buscarPorIdentificador(agregado.getIdentificador().orElseThrow());
		var soTitulo = agregado.getSala().equals(atual.getSala()) && agregado.getDia().equals(atual.getDia())
				&& agregado.getForma() == atual.getForma() && agregado.getLimiteHoras().equals(atual.getLimiteHoras())
				&& agregado.getCodigo().equals(atual.getCodigo()) && agregado.getAbertaPor().equals(atual.getAbertaPor())
				&& agregado.getAbertaEm().equals(atual.getAbertaEm())
				&& agregado.getEncerradaEm().equals(atual.getEncerradaEm())
				&& agregado.isCancelada() == atual.isCancelada() && agregado.getAlunos().equals(atual.getAlunos())
				&& agregado.getPresencas().equals(atual.getPresencas());
		Validate.isTrue(soTitulo, ALTERACAO_INDEVIDA);
		Validate.validState(!atual.isCancelada(), Chamada.CANCELADA);
	}

	/** A chamada não é excluída: a aberta por engano é cancelada (RN008). */
	@Override
	protected void validarExclusao(ChamadaIdentificador identificador) {
		throw new IllegalStateException("A chamada não é excluída: cancele a chamada aberta por engano");
	}

	private CodigoPresenca gerarCodigoUnico() {
		for (var tentativa = 0; tentativa < TENTATIVAS_CODIGO; tentativa++) {
			var codigo = CodigoPresenca.gerar();
			if (!repositorio.existeCodigo(codigo)) {
				return codigo;
			}
		}
		throw new IllegalStateException("Não foi possível gerar um link de presença novo. Tente novamente.");
	}

	/**
	 * Abre a chamada na sala, agora, com os alunos atuais da sala (RN001 a RN003, RN006, RN010 e
	 * RN014). Sem tempo limite, ela fica aberta até alguém encerrar, por no máximo 24 horas. A aula
	 * ligada, se houver, é uma postagem do modelo Aula da mesma sala (RN003).
	 */
	public Chamada abrir(SalaIdentificador sala, String titulo, FormaRegistro forma, Optional<Integer> limiteHoras,
			Optional<PostagemIdentificador> aula) {
		Objects.requireNonNull(sala);
		Objects.requireNonNull(forma);
		Objects.requireNonNull(aula);
		aula.ifPresent(identificador -> validarAula(identificador, sala));
		var alunos = salaRepositorio.existePorIdentificador(sala) ? salaRepositorio.buscarPorIdentificador(sala).getAlunos()
				: Set.<Email>of();
		return incluir(Chamada.abrir(sala, titulo, forma, limiteHoras, alunos, usuario(), agora(),
				this::gerarCodigoUnico, aula));
	}

	/** RN003: a aula ligada é da sala e já começou. */
	private void validarAula(PostagemIdentificador identificador, SalaIdentificador sala) {
		Validate.isTrue(postagemRepositorio.existePorIdentificador(identificador)
				&& aulaDaSala(postagemRepositorio.buscarPorIdentificador(identificador), sala), AULA_INVALIDA);
		postagemRepositorio.buscarPorIdentificador(identificador).getAula()
				.ifPresent(dados -> Validate.validState(!agora().isBefore(dados.inicio()), AULA_NAO_COMECOU));
	}

	private static boolean aulaDaSala(Postagem postagem, SalaIdentificador sala) {
		return postagem.getSala().equals(sala) && postagem.getModelo() == TipoPostagemSistema.AULA;
	}

	/** Edita o título (RN001). */
	public void editar(ChamadaIdentificador identificador, String titulo) {
		Objects.requireNonNull(identificador);
		validarAutorizacao(Optional.of(identificador), ChamadaAutorizacoes::getAlterar);
		validarExistencia(identificador);
		alterar(repositorio.buscarPorIdentificador(identificador).comTitulo(titulo));
	}

	/** Presença pelo link (RN003 a RN005): o código vem do link aberto pelo aluno. */
	public void marcarPeloLink(String codigo) {
		Objects.requireNonNull(codigo);
		CodigoPresenca codigoPresenca;
		try {
			codigoPresenca = new CodigoPresenca(codigo);
		} catch (IllegalArgumentException excecao) {
			throw new IllegalArgumentException(LINK_INVALIDO, excecao);
		}
		var chamada = repositorio.buscarPorCodigo(codigoPresenca)
				.orElseThrow(() -> new IllegalArgumentException(LINK_INVALIDO));
		marcarMinhaPresenca(chamada.getIdentificador().orElseThrow());
	}

	/**
	 * O aluno marca a própria presença (RN004, RN005 e RN014), pelo link ou pelo botão "Estou presente"
	 * do mural. Só alunos ativos da sala marcam; a chamada confere a forma, o prazo e a repetição.
	 */
	public void marcarMinhaPresenca(ChamadaIdentificador identificador) {
		Objects.requireNonNull(identificador);
		var chamada = carregar(identificador);
		var eu = usuario();
		var sala = sala(chamada.getSala());
		Validate.validState(sala.ehAluno(eu), FORA_DA_SALA);
		repositorio.alterar(chamada.marcarPeloLink(eu, agora()));
	}

	/** RN007: o aluno é da sala agora ou já fazia parte da chamada. */
	public void marcarManualmente(ChamadaIdentificador identificador, Email aluno) {
		Objects.requireNonNull(identificador);
		Objects.requireNonNull(aluno);
		validarAutorizacao(Optional.of(identificador), ChamadaAutorizacoes::getGerenciar);
		var chamada = carregar(identificador);
		var sala = sala(chamada.getSala());
		Validate.validState(sala.ehAluno(aluno) || chamada.getAlunos().contains(aluno), NAO_E_ALUNO_MODELO, aluno);
		repositorio.alterar(chamada.marcarManualmente(aluno, usuario(), agora()));
	}

	/** RN007. */
	public void retirarPresenca(ChamadaIdentificador identificador, Email aluno) {
		Objects.requireNonNull(identificador);
		Objects.requireNonNull(aluno);
		validarAutorizacao(Optional.of(identificador), ChamadaAutorizacoes::getGerenciar);
		repositorio.alterar(carregar(identificador).retirarPresenca(aluno));
	}

	/** RN006. */
	public void encerrar(ChamadaIdentificador identificador) {
		Objects.requireNonNull(identificador);
		validarAutorizacao(Optional.of(identificador), ChamadaAutorizacoes::getGerenciar);
		repositorio.alterar(carregar(identificador).encerrar(agora()));
	}

	/** RN008. */
	public void cancelar(ChamadaIdentificador identificador) {
		Objects.requireNonNull(identificador);
		validarAutorizacao(Optional.of(identificador), ChamadaAutorizacoes::getGerenciar);
		repositorio.alterar(carregar(identificador).cancelar());
	}

	/**
	 * Presença do aluno na sala (RN009, RN010 e RN012): contam só as chamadas encerradas de que ele faz
	 * parte, que são as abertas depois de ele entrar na sala. Quem já saiu da sala continua com o
	 * histórico.
	 */
	public Frequencia calcularFrequencia(SalaIdentificador sala, Email aluno) {
		Objects.requireNonNull(sala);
		Objects.requireNonNull(aluno);
		var presencas = 0;
		var chamadas = 0;
		for (var chamada : repositorio.listarPorSala(sala)) {
			if (chamada.getAlunos().contains(aluno) && situacao(chamada) == SituacaoChamada.ENCERRADA) {
				chamadas++;
				if (chamada.presente(aluno)) {
					presencas++;
				}
			}
		}
		return new Frequencia(aluno, presencas, chamadas);
	}
}
