package br.com.ajudanois.ajudanois.dominio.comunicacao.conversa;

import java.util.Objects;
import java.util.Optional;
import java.util.Set;

import org.apache.commons.lang3.Validate;

import br.com.ajudanois.ajudanois.dominio.Email;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.SalaIdentificador;
import dev.sauloaraujo.d5.framework.dominio.IAgregado;

/**
 * Conversa de um dos três canais da F07. A individual tem exatamente duas pessoas (RN002); o chat
 * da sala tem a sala (RN004); os comentários têm a sala e a postagem (RN003). Quem participa do chat
 * e dos comentários vem da sala, que muda com o tempo, então a conversa não guarda essa lista.
 */
public final class Conversa implements IAgregado<ConversaIdentificador> {
	public static final String CONSIGO_MESMO = "Ninguém conversa individualmente consigo mesmo";
	public static final String PESSOAS_INVALIDAS = "A conversa individual tem exatamente duas pessoas";
	public static final String SEM_SALA = "O chat e os comentários pertencem a uma sala";
	public static final String SEM_POSTAGEM = "Os comentários pertencem a uma postagem";
	public static final String DADOS_INDEVIDOS = "Só a conversa individual tem pessoas, e só os comentários têm postagem";

	private final Optional<ConversaIdentificador> identificador;
	private final TipoConversa tipo;
	private final Set<Email> pessoas;
	private final Optional<SalaIdentificador> sala;
	private final Optional<PostagemReferencia> postagem;

	public Conversa(Optional<ConversaIdentificador> identificador, TipoConversa tipo, Set<Email> pessoas,
			Optional<SalaIdentificador> sala, Optional<PostagemReferencia> postagem) {
		this.identificador = Objects.requireNonNull(identificador);
		this.tipo = Objects.requireNonNull(tipo);
		this.pessoas = Set.copyOf(Objects.requireNonNull(pessoas));
		this.sala = Objects.requireNonNull(sala);
		this.postagem = Objects.requireNonNull(postagem);
		switch (tipo) {
		case INDIVIDUAL -> {
			Validate.isTrue(this.pessoas.size() == 2, PESSOAS_INVALIDAS);
			Validate.isTrue(sala.isEmpty() && postagem.isEmpty(), DADOS_INDEVIDOS);
		}
		case CHAT_DA_SALA -> {
			Validate.isTrue(sala.isPresent(), SEM_SALA);
			Validate.isTrue(this.pessoas.isEmpty() && postagem.isEmpty(), DADOS_INDEVIDOS);
		}
		case COMENTARIOS -> {
			Validate.isTrue(sala.isPresent(), SEM_SALA);
			Validate.isTrue(postagem.isPresent(), SEM_POSTAGEM);
			Validate.isTrue(this.pessoas.isEmpty(), DADOS_INDEVIDOS);
		}
		}
	}

	/** RN002: conversa entre duas pessoas diferentes. */
	public static Conversa individual(Email pessoa, Email outra) {
		Objects.requireNonNull(pessoa);
		Objects.requireNonNull(outra);
		Validate.isTrue(!pessoa.equals(outra), CONSIGO_MESMO);
		return new Conversa(Optional.empty(), TipoConversa.INDIVIDUAL, Set.of(pessoa, outra), Optional.empty(),
				Optional.empty());
	}

	/** RN004. */
	public static Conversa chatDaSala(SalaIdentificador sala) {
		return new Conversa(Optional.empty(), TipoConversa.CHAT_DA_SALA, Set.of(), Optional.of(sala),
				Optional.empty());
	}

	/** RN003. */
	public static Conversa comentarios(SalaIdentificador sala, PostagemReferencia postagem) {
		return new Conversa(Optional.empty(), TipoConversa.COMENTARIOS, Set.of(), Optional.of(sala),
				Optional.of(postagem));
	}

	public boolean individual() {
		return tipo == TipoConversa.INDIVIDUAL;
	}

	/** Na conversa individual, se a pessoa é uma das duas. */
	public boolean envolve(Email pessoa) {
		return pessoas.contains(Objects.requireNonNull(pessoa));
	}

	/** Na conversa individual, a outra pessoa. */
	public Email outraPessoa(Email pessoa) {
		Validate.validState(individual() && envolve(pessoa), "A pessoa não está nesta conversa individual");
		return pessoas.stream().filter(outra -> !outra.equals(pessoa)).findFirst().orElseThrow();
	}

	@Override
	public Optional<ConversaIdentificador> getIdentificador() {
		return identificador;
	}

	public TipoConversa getTipo() {
		return tipo;
	}

	public Set<Email> getPessoas() {
		return pessoas;
	}

	public Optional<SalaIdentificador> getSala() {
		return sala;
	}

	public Optional<PostagemReferencia> getPostagem() {
		return postagem;
	}
}
