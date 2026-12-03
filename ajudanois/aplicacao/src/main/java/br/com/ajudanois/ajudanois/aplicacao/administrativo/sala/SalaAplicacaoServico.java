package br.com.ajudanois.ajudanois.aplicacao.administrativo.sala;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

import br.com.ajudanois.ajudanois.aplicacao.administrativo.sala.spi.ISalaAplicacaoRepositorio;
import br.com.ajudanois.ajudanois.dominio.Autorizacao;
import br.com.ajudanois.ajudanois.dominio.Email;
import br.com.ajudanois.ajudanois.dominio.administrativo.materia.spi.IMateriaRepositorio;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.ConviteSala;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.Sala;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.SalaAutorizacoes;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.SalaIdentificador;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.SalaServico;
import dev.sauloaraujo.d5.framework.aplicacao.IConsultaResultado;
import dev.sauloaraujo.d5.framework.aplicacao.impl.AgregadoAplicacaoServicoAbstrato;
import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;

/** Consultas da F04 para as telas: a lista de cada pessoa, a página da sala e os convites do aluno. */
public final class SalaAplicacaoServico extends
		AgregadoAplicacaoServicoAbstrato<SalaIdentificador, Sala, SalaAutorizacoes, SalaProjecao, SalaConsulta> {
	private final ISalaAplicacaoRepositorio repositorio;
	private final SalaServico servico;
	private final IMateriaRepositorio materiaRepositorio;
	private final ISegurancaServico segurancaServico;

	public SalaAplicacaoServico(ISalaAplicacaoRepositorio repositorio, SalaServico servico,
			IMateriaRepositorio materiaRepositorio, ISegurancaServico segurancaServico) {
		super(repositorio, servico);
		this.repositorio = Objects.requireNonNull(repositorio);
		this.servico = Objects.requireNonNull(servico);
		this.materiaRepositorio = Objects.requireNonNull(materiaRepositorio);
		this.segurancaServico = Objects.requireNonNull(segurancaServico);
	}

	private boolean coordenador() {
		return segurancaServico.possuiAutorizacao(Autorizacao.COORDENADOR.name());
	}

	/** RN014: o coordenador vê todas as salas; os outros, só as de que participam, nunca as excluídas. */
	@Override
	public IConsultaResultado<SalaProjecao> pesquisar(SalaConsulta consulta) {
		Objects.requireNonNull(consulta);
		var participante = coordenador() ? Optional.<String>empty() : Optional.of(segurancaServico.getUsuario());
		return super.pesquisar(consulta.comParticipante(participante));
	}

	private Map<String, String> nomes(Collection<Email> emails) {
		return repositorio.nomes(emails.stream().map(Email::toString).toList());
	}

	private static Pessoa pessoa(Email email, Map<String, String> nomes) {
		return new Pessoa(email.toString(), nomes.getOrDefault(email.toString(), email.toString()));
	}

	private static List<Pessoa> pessoas(Collection<Email> emails, Map<String, String> nomes) {
		return emails.stream().map(email -> pessoa(email, nomes)).sorted().toList();
	}

	/** Página da sala (e de participantes), conferindo se quem pede pode vê-la (RN001, RN012). */
	public SalaDetalhes visualizar(SalaIdentificador identificador) {
		Objects.requireNonNull(identificador);
		var sala = servico.buscar(identificador);
		var autorizacoes = servico.criarAutorizacoes(Optional.of(identificador));
		var materia = materiaRepositorio.buscarPorIdentificador(sala.getMateria());
		var gerencia = autorizacoes.getGerenciar() || coordenador();

		var todos = new java.util.HashSet<Email>();
		todos.addAll(sala.getProfessores());
		todos.addAll(sala.getMonitores());
		todos.addAll(sala.getAlunos());
		todos.add(sala.getCriadaPor());
		sala.getConvites().forEach(convite -> todos.add(convite.aluno()));
		var nomes = nomes(todos);

		var hoje = LocalDate.now();
		var convites = gerencia ? sala.getConvites().stream()
				.sorted((um, outro) -> outro.enviadoEm().compareTo(um.enviadoEm()))
				.map((ConviteSala convite) -> new ConviteDetalhe(pessoa(convite.aluno(), nomes), convite.enviadoEm(),
						convite.validade(), convite.situacaoEm(hoje)))
				.toList() : List.<ConviteDetalhe>of();

		var eu = new Email(segurancaServico.getUsuario());
		PapelNaSala papel;
		if (sala.ehProfessor(eu)) {
			papel = PapelNaSala.PROFESSOR;
		} else if (sala.getMonitores().contains(eu)) {
			papel = PapelNaSala.MONITOR;
		} else if (sala.ehAluno(eu)) {
			papel = PapelNaSala.ALUNO;
		} else {
			papel = PapelNaSala.COORDENACAO;
		}

		return new SalaDetalhes(identificador, sala.getNome(), sala.getDescricao(), sala.getMateria(),
				materia.getCodigo().toString(), materia.getNome(), materia.isArquivada(),
				pessoas(sala.getProfessores(), nomes), pessoas(sala.getMonitores(), nomes),
				pessoas(sala.getAlunos(), nomes),
				gerencia ? Optional.of(sala.getMaximoMonitores()) : Optional.empty(),
				gerencia ? Optional.of(sala.getCodigoConvite().toString()) : Optional.empty(), convites,
				pessoa(sala.getCriadaPor(), nomes), sala.getSituacao(), sala.getExcluidaEm(),
				sala.getPrazoRestauracao(), papel, autorizacoes);
	}

	/** Convites pendentes de quem está logado (RN008). */
	public List<ConvitePendente> meusConvites() {
		return repositorio.convitesPendentes(segurancaServico.getUsuario(),
				LocalDate.now().minusDays(ConviteSala.DIAS_VALIDADE));
	}

	/**
	 * Matérias que quem está logado pode escolher para a sala (RN003): todas as ativas para o
	 * coordenador e, para o professor, as ativas que ele leciona.
	 */
	public List<MateriaOpcao> materiasParaSala() {
		var coordenador = coordenador();
		var eu = new Email(segurancaServico.getUsuario());
		var materias = repositorio.materiasAtivas().stream()
				.filter(materia -> coordenador || materia.lecionadaPor(eu)).toList();
		var professores = new java.util.HashSet<Email>();
		materias.forEach(materia -> professores.addAll(materia.getProfessores()));
		var nomes = nomes(professores);
		return materias.stream().map(materia -> new MateriaOpcao(materia.getIdentificador().orElseThrow(),
				materia.getCodigo().toString(), materia.getNome(), pessoas(materia.getProfessores(), nomes))).toList();
	}
}
