package br.com.ajudanois.ajudanois.dominio.comunicacao;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import br.com.ajudanois.ajudanois.dominio.Email;
import br.com.ajudanois.ajudanois.dominio.administrativo.materia.MateriaIdentificador;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.CodigoConvite;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.Sala;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.SalaIdentificador;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.SituacaoSala;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.spi.ISalaRepositorio;
import br.com.ajudanois.ajudanois.dominio.comunicacao.conversa.Conversa;
import br.com.ajudanois.ajudanois.dominio.comunicacao.conversa.ConversaIdentificador;
import br.com.ajudanois.ajudanois.dominio.comunicacao.conversa.ConversaServico;
import br.com.ajudanois.ajudanois.dominio.comunicacao.conversa.PostagemDoMural;
import br.com.ajudanois.ajudanois.dominio.comunicacao.conversa.PostagemReferencia;
import br.com.ajudanois.ajudanois.dominio.comunicacao.conversa.TipoConversa;
import br.com.ajudanois.ajudanois.dominio.comunicacao.conversa.spi.IConversaRepositorio;
import br.com.ajudanois.ajudanois.dominio.comunicacao.conversa.spi.IPostagensDoMural;
import br.com.ajudanois.ajudanois.dominio.comunicacao.mensagem.Mensagem;
import br.com.ajudanois.ajudanois.dominio.comunicacao.mensagem.MensagemIdentificador;
import br.com.ajudanois.ajudanois.dominio.comunicacao.mensagem.MensagemServico;
import br.com.ajudanois.ajudanois.dominio.comunicacao.mensagem.spi.IMensagemRepositorio;
import dev.sauloaraujo.d5.framework.dominio.AgregadoInexistenteExcecao;
import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;

/**
 * Salas, conversas e mensagens guardadas em mapas, por trás dos repositórios em mock, para os
 * cenários da F07. Cada classe de step definitions tem o seu.
 */
public final class MundoComunicacao {
	public final Map<SalaIdentificador, Sala> salas = new LinkedHashMap<>();
	public final Map<ConversaIdentificador, Conversa> conversas = new LinkedHashMap<>();
	public final Map<MensagemIdentificador, Mensagem> mensagens = new LinkedHashMap<>();
	public final Map<PostagemReferencia, PostagemDoMural> postagens = new HashMap<>();

	public final ISegurancaServico seguranca = mock(ISegurancaServico.class);
	public final ISalaRepositorio salaRepositorio = mock(ISalaRepositorio.class);
	public final IConversaRepositorio conversaRepositorio = mock(IConversaRepositorio.class);
	public final IMensagemRepositorio mensagemRepositorio = mock(IMensagemRepositorio.class);
	public final IPostagensDoMural postagensDoMural = referencia -> Optional.ofNullable(postagens.get(referencia));
	public final ConversaServico conversaServico = new ConversaServico(seguranca, conversaRepositorio,
			salaRepositorio, postagensDoMural);
	public final MensagemServico mensagemServico = new MensagemServico(seguranca, mensagemRepositorio,
			conversaRepositorio, conversaServico);

	private int proximaConversa = 1;
	private int proximaMensagem = 1;

	public MundoComunicacao() {
		when(salaRepositorio.existePorIdentificador(any())).thenAnswer(inv -> salas.containsKey(inv.getArgument(0)));
		when(salaRepositorio.buscarPorIdentificador(any())).thenAnswer(inv -> salas.get(inv.getArgument(0)));

		when(conversaRepositorio.existePorIdentificador(any()))
				.thenAnswer(inv -> conversas.containsKey(inv.getArgument(0)));
		when(conversaRepositorio.buscarPorIdentificador(any())).thenAnswer(inv -> {
			var conversa = conversas.get(inv.getArgument(0));
			if (conversa == null) {
				throw new AgregadoInexistenteExcecao("Conversa inexistente");
			}
			return conversa;
		});
		when(conversaRepositorio.incluir(any())).thenAnswer(inv -> {
			Conversa nova = inv.getArgument(0);
			var identificador = new ConversaIdentificador(String.valueOf(proximaConversa++));
			var gravada = new Conversa(Optional.of(identificador), nova.getTipo(), nova.getPessoas(), nova.getSala(),
					nova.getPostagem());
			conversas.put(identificador, gravada);
			return gravada;
		});
		when(conversaRepositorio.existeIndividual(any(), any()))
				.thenAnswer(inv -> individual(inv.getArgument(0), inv.getArgument(1)).isPresent());
		when(conversaRepositorio.buscarIndividual(any(), any()))
				.thenAnswer(inv -> individual(inv.getArgument(0), inv.getArgument(1)).orElseThrow());
		when(conversaRepositorio.existeChatDaSala(any())).thenAnswer(inv -> chat(inv.getArgument(0)).isPresent());
		when(conversaRepositorio.buscarChatDaSala(any())).thenAnswer(inv -> chat(inv.getArgument(0)).orElseThrow());
		when(conversaRepositorio.existeComentarios(any()))
				.thenAnswer(inv -> comentarios(inv.getArgument(0)).isPresent());
		when(conversaRepositorio.buscarComentarios(any()))
				.thenAnswer(inv -> comentarios(inv.getArgument(0)).orElseThrow());
		when(conversaRepositorio.compartilhamSalaAtiva(any(), any())).thenAnswer(inv -> salas.values().stream()
				.anyMatch(sala -> sala.getSituacao() == SituacaoSala.ATIVA && sala.participa(inv.getArgument(0))
						&& sala.participa(inv.getArgument(1))));

		when(mensagemRepositorio.existePorIdentificador(any()))
				.thenAnswer(inv -> mensagens.containsKey(inv.getArgument(0)));
		when(mensagemRepositorio.buscarPorIdentificador(any())).thenAnswer(inv -> {
			var mensagem = mensagens.get(inv.getArgument(0));
			if (mensagem == null) {
				throw new NoSuchElementException("Mensagem inexistente");
			}
			return mensagem;
		});
		when(mensagemRepositorio.incluir(any())).thenAnswer(inv -> {
			Mensagem nova = inv.getArgument(0);
			var identificador = new MensagemIdentificador(String.valueOf(proximaMensagem++));
			var gravada = new Mensagem(Optional.of(identificador), nova.getConversa(), nova.getAutor(), nova.getTexto(),
					nova.getAnexo(), nova.getRespostaA(), nova.getEnviadaEm(), nova.getEditadaEm(), nova.getSituacao(),
					nova.getLeituras());
			mensagens.put(identificador, gravada);
			return gravada;
		});
		doAnswer(inv -> {
			Mensagem alterada = inv.getArgument(0);
			mensagens.put(alterada.getIdentificador().orElseThrow(), alterada);
			return null;
		}).when(mensagemRepositorio).alterar(any());
		when(mensagemRepositorio.naoLidas(any(), any())).thenAnswer(inv -> mensagens.values().stream()
				.filter(mensagem -> mensagem.getConversa().equals(inv.getArgument(0)) && mensagem.isVisivel()
						&& !mensagem.getAutor().equals(inv.getArgument(1)) && !mensagem.lidaPor(inv.getArgument(1)))
				.map(mensagem -> mensagem.getIdentificador().orElseThrow()).toList());

	}

	private Optional<Conversa> individual(Email pessoa, Email outra) {
		return conversas.values().stream()
				.filter(conversa -> conversa.individual() && conversa.envolve(pessoa) && conversa.envolve(outra))
				.findFirst();
	}

	private Optional<Conversa> chat(SalaIdentificador sala) {
		return conversas.values().stream()
				.filter(conversa -> conversa.getTipo() == TipoConversa.CHAT_DA_SALA
						&& conversa.getSala().equals(Optional.of(sala)))
				.findFirst();
	}

	private Optional<Conversa> comentarios(PostagemReferencia postagem) {
		return conversas.values().stream().filter(conversa -> conversa.getPostagem().equals(Optional.of(postagem)))
				.findFirst();
	}

	public static Set<Email> emails(String lista) {
		return Arrays.stream(lista.split(",")).map(String::strip).filter(texto -> !texto.isEmpty()).map(Email::new)
				.collect(Collectors.toSet());
	}

	public void criarSala(int numero, Set<Email> professores, Set<Email> monitores, Set<Email> alunos) {
		var identificador = new SalaIdentificador(String.valueOf(numero));
		salas.put(identificador, new Sala(Optional.of(identificador), "Sala " + numero, new MateriaIdentificador("1"),
				Optional.empty(), professores, monitores, alunos, 2, CodigoConvite.gerar(), Set.of(),
				professores.iterator().next(), false, Optional.empty(), List.of()));
	}

	public SalaIdentificador sala(int numero) {
		return new SalaIdentificador(String.valueOf(numero));
	}

	public void arquivarSala(int numero) {
		salas.put(sala(numero), salas.get(sala(numero)).arquivar());
	}

	public void excluirSala(int numero) {
		salas.put(sala(numero), salas.get(sala(numero)).excluir(LocalDate.now()));
	}

	public void sairDaSala(int numero, Email aluno) {
		salas.put(sala(numero), salas.get(sala(numero)).retirarAluno(aluno));
	}

	public void logar(String email, String papel) {
		when(seguranca.getUsuario()).thenReturn(email);
		when(seguranca.possuiAutorizacao(anyString())).thenAnswer(inv -> papel.equals(inv.getArgument(0)));
	}

	public Mensagem ultimaMensagem() {
		return mensagens.values().stream().reduce((primeira, segunda) -> segunda).orElseThrow();
	}
}
