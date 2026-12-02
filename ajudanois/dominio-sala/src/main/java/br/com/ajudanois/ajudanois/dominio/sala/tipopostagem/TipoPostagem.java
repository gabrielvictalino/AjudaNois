package br.com.ajudanois.ajudanois.dominio.sala.tipopostagem;

import java.text.Normalizer;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;

import org.apache.commons.lang3.Validate;

import dev.sauloaraujo.d5.framework.dominio.IAgregado;

/**
 * Tipo de postagem do mural das salas (F01), com nome e cor. Os tipos do sistema (RN005) têm
 * {@link #getSistema()} preenchido; os personalizados, criados pelo coordenador, não.
 */
public final class TipoPostagem implements IAgregado<TipoPostagemIdentificador> {
	public static final int NOME_TAMANHO = 40;
	public static final int DESCRICAO_TAMANHO = 200;

	public static final String NOME_EM_BRANCO = "O nome do tipo de postagem é obrigatório";
	public static final String NOME_LONGO = "O nome do tipo de postagem tem no máximo " + NOME_TAMANHO
			+ " caracteres";
	public static final String COR_EM_BRANCO = "A cor do tipo de postagem é obrigatória";
	public static final String DESCRICAO_LONGA = "A descrição do tipo de postagem tem no máximo "
			+ DESCRICAO_TAMANHO + " caracteres";
	public static final String SISTEMA_NAO_DESATIVA = "Os tipos de postagem do sistema não podem ser desativados";
	public static final String JA_INATIVO_MODELO = "O tipo de postagem %s já está desativado";
	public static final String JA_ATIVO_MODELO = "O tipo de postagem %s já está ativo";

	private final Optional<TipoPostagemIdentificador> identificador;
	private final String nome;
	private final Cor cor;
	private final Optional<String> descricao;
	private final boolean ativo;
	private final Optional<TipoPostagemSistema> sistema;

	public TipoPostagem(Optional<TipoPostagemIdentificador> identificador, String nome, Cor cor,
			Optional<String> descricao, Optional<Boolean> ativo, Optional<TipoPostagemSistema> sistema) {
		this.identificador = Objects.requireNonNull(identificador);
		this.nome = Validate.notBlank(nome, NOME_EM_BRANCO).strip();
		Validate.isTrue(this.nome.length() <= NOME_TAMANHO, NOME_LONGO);
		this.cor = Objects.requireNonNull(cor, COR_EM_BRANCO);
		this.descricao = Objects.requireNonNull(descricao).map(String::strip).filter(texto -> !texto.isEmpty());
		this.descricao.ifPresent(texto -> Validate.isTrue(texto.length() <= DESCRICAO_TAMANHO, DESCRICAO_LONGA));
		this.ativo = Objects.requireNonNull(ativo).orElse(true);
		this.sistema = Objects.requireNonNull(sistema);
	}

	/** Tipo do sistema com o nome, a cor e a descrição padrão, ainda sem identificador. */
	public static TipoPostagem doSistema(TipoPostagemSistema sistema) {
		Objects.requireNonNull(sistema);
		return new TipoPostagem(Optional.empty(), sistema.getNome(), sistema.getCor(),
				Optional.of(sistema.getDescricao()), Optional.of(true), Optional.of(sistema));
	}

	/**
	 * Forma do nome usada para comparar nomes (RN002): sem diferença de maiúsculas e minúsculas, de
	 * acentos nem de espaços nas pontas.
	 */
	public static String normalizarNome(String nome) {
		Objects.requireNonNull(nome);
		var semAcentos = Normalizer.normalize(nome.strip(), Normalizer.Form.NFD).replaceAll("\\p{M}", "");
		return semAcentos.toLowerCase(Locale.ROOT);
	}

	public TipoPostagem desativar() {
		Validate.validState(!doSistema(), SISTEMA_NAO_DESATIVA);
		Validate.validState(ativo, JA_INATIVO_MODELO, nome);
		return new TipoPostagem(identificador, nome, cor, descricao, Optional.of(false), sistema);
	}

	public TipoPostagem reativar() {
		Validate.validState(!ativo, JA_ATIVO_MODELO, nome);
		return new TipoPostagem(identificador, nome, cor, descricao, Optional.of(true), sistema);
	}

	@Override
	public Optional<TipoPostagemIdentificador> getIdentificador() {
		return identificador;
	}

	public String getNome() {
		return nome;
	}

	public Cor getCor() {
		return cor;
	}

	public Optional<String> getDescricao() {
		return descricao;
	}

	public boolean isAtivo() {
		return ativo;
	}

	public Optional<TipoPostagemSistema> getSistema() {
		return sistema;
	}

	/** Não é getter, para não entrar no JSON do agregado. */
	public boolean doSistema() {
		return sistema.isPresent();
	}
}
