package br.com.ajudanois.ajudanois.aplicacao.sala.tipopostagem;

import java.util.Objects;
import java.util.Optional;

import org.jspecify.annotations.Nullable;

import br.com.ajudanois.ajudanois.dominio.sala.tipopostagem.Cor;
import br.com.ajudanois.ajudanois.dominio.sala.tipopostagem.TipoPostagem;
import br.com.ajudanois.ajudanois.dominio.sala.tipopostagem.TipoPostagemIdentificador;
import br.com.ajudanois.ajudanois.dominio.sala.tipopostagem.TipoPostagemSistema;

import dev.sauloaraujo.d5.framework.aplicacao.IProjecao;

/** Linha da lista de tipos de postagem, já com a cor do texto da etiqueta (RN004). */
public final class TipoPostagemProjecao implements IProjecao<TipoPostagem> {
	private final TipoPostagemIdentificador identificador;
	private final String nome;
	private final Cor cor;
	private final Optional<String> descricao;
	private final boolean ativo;
	private final Optional<TipoPostagemSistema> sistema;

	public TipoPostagemProjecao(TipoPostagemIdentificador identificador, String nome, Cor cor,
			Optional<String> descricao, boolean ativo, Optional<TipoPostagemSistema> sistema) {
		this.identificador = Objects.requireNonNull(identificador);
		this.nome = Objects.requireNonNull(nome);
		this.cor = Objects.requireNonNull(cor);
		this.descricao = Objects.requireNonNull(descricao);
		this.ativo = ativo;
		this.sistema = Objects.requireNonNull(sistema);
	}

	public TipoPostagemProjecao(Long identificador, String nome, String cor, @Nullable String descricao,
			boolean ativo, @Nullable TipoPostagemSistema sistema) {
		this(new TipoPostagemIdentificador(identificador.toString()), nome, new Cor(cor),
				Optional.ofNullable(descricao), ativo, Optional.ofNullable(sistema));
	}

	public TipoPostagemIdentificador getIdentificador() {
		return identificador;
	}

	public String getNome() {
		return nome;
	}

	public Cor getCor() {
		return cor;
	}

	public String getCorTexto() {
		return cor.corDoTexto();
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

	public boolean isDoSistema() {
		return sistema.isPresent();
	}
}
