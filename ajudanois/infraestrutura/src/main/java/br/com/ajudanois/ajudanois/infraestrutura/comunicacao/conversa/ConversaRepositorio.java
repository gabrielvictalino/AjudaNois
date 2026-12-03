package br.com.ajudanois.ajudanois.infraestrutura.comunicacao.conversa;

import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import br.com.ajudanois.ajudanois.dominio.Email;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.SalaIdentificador;
import br.com.ajudanois.ajudanois.dominio.comunicacao.conversa.Conversa;
import br.com.ajudanois.ajudanois.dominio.comunicacao.conversa.ConversaIdentificador;
import br.com.ajudanois.ajudanois.dominio.comunicacao.conversa.ConversaServico;
import br.com.ajudanois.ajudanois.dominio.comunicacao.conversa.PostagemReferencia;
import br.com.ajudanois.ajudanois.dominio.comunicacao.conversa.spi.IConversaRepositorio;
import br.com.ajudanois.ajudanois.infraestrutura.administrativo.sala.ISalaRepositorioJpa;
import dev.sauloaraujo.d5.framework.dominio.AgregadoInexistenteExcecao;
import dev.sauloaraujo.d5.framework.infraestrutura.AgregadoRepositorioAbstrato;

public class ConversaRepositorio extends AgregadoRepositorioAbstrato<ConversaIdentificador, Conversa, Long, ConversaJpa>
		implements IConversaRepositorio {
	private final IConversaRepositorioJpa repositorioJpa;
	private final ISalaRepositorioJpa salaRepositorioJpa;

	public ConversaRepositorio(IConversaRepositorioJpa repositorioJpa, ISalaRepositorioJpa salaRepositorioJpa) {
		super(repositorioJpa, ConversaServico.IDENTIFICADOR_INEXISTENTE_MODELO);
		this.repositorioJpa = Objects.requireNonNull(repositorioJpa);
		this.salaRepositorioJpa = Objects.requireNonNull(salaRepositorioJpa);
	}

	private static Optional<Long> converter(String identificador) {
		try {
			return Optional.of(Long.valueOf(identificador));
		} catch (NumberFormatException excecao) {
			return Optional.empty();
		}
	}

	@Override
	protected ConversaJpa paraJpa(Conversa agregado) {
		Objects.requireNonNull(agregado);
		var identificador = agregado.getIdentificador().map(this::paraIdentificadorJpa).orElse(null);
		var sala = agregado.getSala()
				.map(valor -> salaRepositorioJpa.getReferenceById(converter(valor.toString()).orElseThrow(
						() -> new AgregadoInexistenteExcecao(ConversaServico.SALA_INEXISTENTE_MODELO.formatted(valor)))))
				.orElse(null);
		return new ConversaJpa(identificador, agregado.getTipo(), ConversaJpa.chave(agregado), sala,
				agregado.getPostagem().map(PostagemReferencia::toString).orElse(null),
				agregado.getPessoas().stream().map(Email::toString).collect(Collectors.toSet()));
	}

	@Override
	protected Conversa paraAgregado(ConversaJpa jpa) {
		Objects.requireNonNull(jpa);
		var identificador = new ConversaIdentificador(Objects.requireNonNull(jpa.getIdentificador()).toString());
		var sala = Optional.ofNullable(jpa.getSala())
				.map(valor -> new SalaIdentificador(Objects.requireNonNull(valor.getIdentificador()).toString()));
		return new Conversa(Optional.of(identificador), jpa.getTipo(),
				jpa.getPessoas().stream().map(Email::new).collect(Collectors.toSet()), sala,
				Optional.ofNullable(jpa.getPostagem()).map(PostagemReferencia::new));
	}

	@Override
	protected Long paraIdentificadorJpa(ConversaIdentificador identificador) {
		Objects.requireNonNull(identificador);
		return converter(identificador.toString()).orElseThrow(() -> new AgregadoInexistenteExcecao(
				ConversaServico.IDENTIFICADOR_INEXISTENTE_MODELO.formatted(identificador)));
	}

	@Override
	public boolean existePorIdentificador(ConversaIdentificador identificador) {
		Objects.requireNonNull(identificador);
		return converter(identificador.toString()).map(repositorioJpa::existsById).orElse(false);
	}

	private static String chaveIndividual(Email pessoa, Email outra) {
		return ConversaJpa.chaveIndividual(Stream.of(pessoa, outra).map(Email::toString).sorted().toList());
	}

	private Conversa buscarPorChave(String chave) {
		return repositorioJpa.findByChave(chave).map(this::paraAgregado)
				.orElseThrow(() -> new NoSuchElementException("Não existe a conversa " + chave));
	}

	@Override
	public boolean existeIndividual(Email pessoa, Email outra) {
		return repositorioJpa.existsByChave(chaveIndividual(Objects.requireNonNull(pessoa), Objects.requireNonNull(outra)));
	}

	@Override
	public Conversa buscarIndividual(Email pessoa, Email outra) {
		return buscarPorChave(chaveIndividual(Objects.requireNonNull(pessoa), Objects.requireNonNull(outra)));
	}

	@Override
	public boolean existeChatDaSala(SalaIdentificador sala) {
		return repositorioJpa.existsByChave(ConversaJpa.chave(Conversa.chatDaSala(sala)));
	}

	@Override
	public Conversa buscarChatDaSala(SalaIdentificador sala) {
		return buscarPorChave(ConversaJpa.chave(Conversa.chatDaSala(sala)));
	}

	@Override
	public boolean existeComentarios(PostagemReferencia postagem) {
		return repositorioJpa.existsByChave("comentarios:" + Objects.requireNonNull(postagem));
	}

	@Override
	public Conversa buscarComentarios(PostagemReferencia postagem) {
		return buscarPorChave("comentarios:" + Objects.requireNonNull(postagem));
	}

	@Override
	public boolean compartilhamSalaAtiva(Email pessoa, Email outra) {
		return repositorioJpa.compartilhamSalaAtiva(Objects.requireNonNull(pessoa).toString(),
				Objects.requireNonNull(outra).toString());
	}
}
