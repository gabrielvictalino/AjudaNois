package br.com.ajudanois.ajudanois.aplicacao.comunicacao.conversa;

import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

import br.com.ajudanois.ajudanois.aplicacao.administrativo.sala.Pessoa;
import br.com.ajudanois.ajudanois.aplicacao.comunicacao.conversa.spi.IConversaAplicacaoRepositorio;
import br.com.ajudanois.ajudanois.aplicacao.comunicacao.mensagem.LeituraDetalhe;
import br.com.ajudanois.ajudanois.aplicacao.comunicacao.mensagem.MensagemDetalhe;
import br.com.ajudanois.ajudanois.aplicacao.comunicacao.mensagem.MensagemProjecao;
import br.com.ajudanois.ajudanois.aplicacao.comunicacao.mensagem.RespostaResumo;
import br.com.ajudanois.ajudanois.aplicacao.comunicacao.mensagem.spi.IMensagemAplicacaoRepositorio;
import br.com.ajudanois.ajudanois.dominio.Email;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.SalaIdentificador;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.spi.ISalaRepositorio;
import br.com.ajudanois.ajudanois.dominio.comunicacao.conversa.Conversa;
import br.com.ajudanois.ajudanois.dominio.comunicacao.conversa.ConversaAutorizacoes;
import br.com.ajudanois.ajudanois.dominio.comunicacao.conversa.ConversaIdentificador;
import br.com.ajudanois.ajudanois.dominio.comunicacao.conversa.ConversaServico;
import br.com.ajudanois.ajudanois.dominio.comunicacao.conversa.PostagemReferencia;
import br.com.ajudanois.ajudanois.dominio.comunicacao.mensagem.MensagemIdentificador;
import br.com.ajudanois.ajudanois.dominio.comunicacao.mensagem.SituacaoMensagem;
import dev.sauloaraujo.d5.framework.aplicacao.IConsultaResultado;
import dev.sauloaraujo.d5.framework.aplicacao.impl.AgregadoAplicacaoServicoAbstrato;
import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;

/** Consultas da F07 para as telas: a lista de Mensagens, a página "Nova conversa" e a conversa. */
public final class ConversaAplicacaoServico extends AgregadoAplicacaoServicoAbstrato<ConversaIdentificador, Conversa,
		ConversaAutorizacoes, ConversaProjecao, ConversaConsulta> {
	private final IConversaAplicacaoRepositorio repositorio;
	private final IMensagemAplicacaoRepositorio mensagemRepositorio;
	private final ConversaServico servico;
	private final ISalaRepositorio salaRepositorio;
	private final ISegurancaServico segurancaServico;

	public ConversaAplicacaoServico(IConversaAplicacaoRepositorio repositorio,
			IMensagemAplicacaoRepositorio mensagemRepositorio, ConversaServico servico,
			ISalaRepositorio salaRepositorio, ISegurancaServico segurancaServico) {
		super(repositorio, servico);
		this.repositorio = Objects.requireNonNull(repositorio);
		this.mensagemRepositorio = Objects.requireNonNull(mensagemRepositorio);
		this.servico = Objects.requireNonNull(servico);
		this.salaRepositorio = Objects.requireNonNull(salaRepositorio);
		this.segurancaServico = Objects.requireNonNull(segurancaServico);
	}

	private Email usuario() {
		return new Email(segurancaServico.getUsuario());
	}

	/** Cada pessoa vê só as próprias conversas, inclusive o coordenador. */
	@Override
	public IConsultaResultado<ConversaProjecao> pesquisar(ConversaConsulta consulta) {
		Objects.requireNonNull(consulta);
		return super.pesquisar(consulta.comParticipante(usuario().toString()));
	}

	private Map<String, String> nomes(Collection<Email> emails) {
		if (emails.isEmpty()) {
			return Map.of();
		}
		return repositorio.nomes(emails.stream().map(Email::toString).collect(Collectors.toSet()));
	}

	private static Pessoa pessoa(Email email, Map<String, String> nomes) {
		return new Pessoa(email.toString(), nomes.getOrDefault(email.toString(), email.toString()));
	}

	private static List<Pessoa> pessoas(Collection<Email> emails, Email eu, Map<String, String> nomes) {
		return emails.stream().filter(email -> !email.equals(eu)).map(email -> pessoa(email, nomes)).sorted().toList();
	}

	/** RN001: as pessoas de cada sala ativa de quem está logado, menos ele mesmo. */
	public List<SalaParticipantes> participantes() {
		var eu = usuario();
		var salas = repositorio.salasAtivas(eu.toString()).stream().map(salaRepositorio::buscarPorIdentificador)
				.toList();
		var todos = new HashSet<Email>();
		salas.forEach(sala -> {
			todos.addAll(sala.getProfessores());
			todos.addAll(sala.getMonitores());
			todos.addAll(sala.getAlunos());
		});
		var nomes = nomes(todos);
		return salas.stream()
				.map(sala -> new SalaParticipantes(sala.getIdentificador().orElseThrow(), sala.getNome(),
						pessoas(sala.getProfessores(), eu, nomes), pessoas(sala.getMonitores(), eu, nomes),
						pessoas(sala.getAlunos(), eu, nomes)))
				.toList();
	}

	/** RN001 e RN002. */
	public ConversaIniciada iniciar(Email pessoa) {
		return new ConversaIniciada(servico.iniciarIndividual(pessoa).getIdentificador().orElseThrow());
	}

	/** A conversa, com as mensagens em ordem (RN015) e o que cada pessoa pode fazer com elas. */
	public ConversaDetalhes visualizar(ConversaIdentificador identificador) {
		Objects.requireNonNull(identificador);
		return detalhar(servico.buscar(identificador));
	}

	/** RN004: o chat da sala, criado na primeira visita. */
	public ConversaDetalhes chatDaSala(SalaIdentificador sala) {
		Objects.requireNonNull(sala);
		return detalhar(servico.abrirChatDaSala(sala));
	}

	/** RN003: os comentários de uma postagem do mural (F06), criados na primeira visita. */
	public ConversaDetalhes comentariosDaPostagem(SalaIdentificador sala, PostagemReferencia postagem) {
		Objects.requireNonNull(sala);
		Objects.requireNonNull(postagem);
		return detalhar(servico.abrirComentarios(sala, postagem));
	}

	private ConversaDetalhes detalhar(Conversa conversa) {
		var identificador = conversa.getIdentificador().orElseThrow();
		var eu = usuario();
		var acesso = servico.acesso(conversa);
		var autorizacoes = servico.criarAutorizacoes(Optional.of(identificador));
		var projecoes = mensagemRepositorio.daConversa(identificador);
		var leituras = mensagemRepositorio.leiturasDaConversa(identificador);

		var emails = new HashSet<Email>(conversa.getPessoas());
		projecoes.forEach(mensagem -> emails.add(mensagem.getAutor()));
		leituras.forEach(leitura -> emails.add(new Email(leitura.leitor())));
		var nomes = nomes(emails);

		var porMensagem = new HashMap<String, List<LeituraDetalhe>>();
		leituras.forEach(leitura -> porMensagem.computeIfAbsent(leitura.mensagem().toString(), chave -> new java.util.ArrayList<>())
				.add(new LeituraDetalhe(pessoa(new Email(leitura.leitor()), nomes), leitura.lidaEm())));
		var porIdentificador = projecoes.stream()
				.collect(Collectors.toMap(MensagemProjecao::getIdentificador, mensagem -> mensagem));

		var moderavel = !conversa.individual();
		var detalhes = projecoes.stream().map(mensagem -> {
			var minha = mensagem.getAutor().equals(eu);
			var visivel = mensagem.getSituacao() == SituacaoMensagem.VISIVEL;
			var resposta = mensagem.getRespostaA().map(porIdentificador::get).filter(Objects::nonNull)
					.map(original -> new RespostaResumo(original.getIdentificador(), pessoa(original.getAutor(), nomes),
							original.trecho(), original.getSituacao()));
			return new MensagemDetalhe(mensagem.getIdentificador(), pessoa(mensagem.getAutor(), nomes), minha,
					mensagem.getTexto(), mensagem.getAnexo(), resposta, mensagem.getEnviadaEm(), mensagem.getEditadaEm(),
					mensagem.getSituacao(),
					porMensagem.getOrDefault(mensagem.getIdentificador().toString(), List.of()),
					acesso.escrever() && visivel, acesso.escrever() && visivel && minha,
					acesso.escrever() && visivel && minha, acesso.moderar() && moderavel && visivel);
		}).toList();

		// RN015: a conversa abre na primeira mensagem visível dos outros que eu ainda não li.
		Optional<MensagemIdentificador> primeiraNaoLida = detalhes.stream()
				.filter(mensagem -> !mensagem.minha() && mensagem.situacao() == SituacaoMensagem.VISIVEL
						&& mensagem.leituras().stream().noneMatch(leitura -> leitura.leitor().email().equals(eu.toString())))
				.map(MensagemDetalhe::identificador).findFirst();

		var outra = conversa.individual() ? Optional.of(pessoa(conversa.outraPessoa(eu), nomes))
				: Optional.<Pessoa>empty();
		var sala = conversa.getSala().filter(salaRepositorio::existePorIdentificador)
				.map(salaRepositorio::buscarPorIdentificador);
		return new ConversaDetalhes(identificador, conversa.getTipo(), outra, conversa.getSala(),
				sala.map(valor -> valor.getNome()), sala.map(valor -> valor.getSituacao()), detalhes, primeiraNaoLida,
				autorizacoes);
	}
}
