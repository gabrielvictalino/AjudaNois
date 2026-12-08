package br.com.ajudanois.ajudanois.aplicacao.sala.postagem;

import java.util.Objects;
import java.util.Optional;

import br.com.ajudanois.ajudanois.dominio.administrativo.sala.SalaIdentificador;
import br.com.ajudanois.ajudanois.dominio.sala.tipopostagem.TipoPostagemIdentificador;
import dev.sauloaraujo.d5.framework.aplicacao.impl.Consulta;

/** Pesquisa do mural de uma sala, com o filtro por tipo (RN013). */
public final class PostagemConsulta extends Consulta<PostagemOrdenacao> {
	private final Optional<SalaIdentificador> sala;
	private final Optional<TipoPostagemIdentificador> tipo;

	public PostagemConsulta(Optional<PostagemOrdenacao> ordenacao, Optional<Boolean> descendente,
			Optional<Integer> indicePagina, Optional<Integer> tamanhoPagina, Optional<SalaIdentificador> sala,
			Optional<TipoPostagemIdentificador> tipo) {
		super(ordenacao, descendente, indicePagina, tamanhoPagina);
		this.sala = Objects.requireNonNull(sala);
		this.tipo = Objects.requireNonNull(tipo);
	}

	public Optional<SalaIdentificador> getSala() {
		return sala;
	}

	public Optional<TipoPostagemIdentificador> getTipo() {
		return tipo;
	}
}
