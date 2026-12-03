package br.com.ajudanois.ajudanois.aplicacao.sala.postagem;

import java.util.Objects;
import java.util.Optional;

import br.com.ajudanois.ajudanois.dominio.administrativo.sala.SalaIdentificador;
import br.com.ajudanois.ajudanois.dominio.sala.tipopostagem.TipoPostagemIdentificador;
import dev.sauloaraujo.d5.framework.aplicacao.impl.Consulta;

/**
 * Pesquisa do mural de uma sala, com o filtro por tipo (RN013). O leitor e se ele é da equipe da sala
 * são preenchidos pelo serviço de aplicação com quem está logado: a equipe vê todos os comunicados;
 * os alunos, só os destinados a eles (RN005).
 */
public final class PostagemConsulta extends Consulta<PostagemOrdenacao> {
	private final Optional<SalaIdentificador> sala;
	private final Optional<TipoPostagemIdentificador> tipo;
	private final Optional<String> leitor;
	private final Optional<Boolean> equipe;

	public PostagemConsulta(Optional<PostagemOrdenacao> ordenacao, Optional<Boolean> descendente,
			Optional<Integer> indicePagina, Optional<Integer> tamanhoPagina, Optional<SalaIdentificador> sala,
			Optional<TipoPostagemIdentificador> tipo, Optional<String> leitor, Optional<Boolean> equipe) {
		super(ordenacao, descendente, indicePagina, tamanhoPagina);
		this.sala = Objects.requireNonNull(sala);
		this.tipo = Objects.requireNonNull(tipo);
		this.leitor = Objects.requireNonNull(leitor);
		this.equipe = Objects.requireNonNull(equipe);
	}

	PostagemConsulta comLeitor(String novoLeitor, boolean novaEquipe) {
		return new PostagemConsulta(getOrdenacao(), Optional.of(isDescendente()), Optional.of(getIndicePagina()),
				Optional.of(getTamanhoPagina()), sala, tipo, Optional.of(novoLeitor), Optional.of(novaEquipe));
	}

	public Optional<SalaIdentificador> getSala() {
		return sala;
	}

	public Optional<TipoPostagemIdentificador> getTipo() {
		return tipo;
	}

	public Optional<String> getLeitor() {
		return leitor;
	}

	public Optional<Boolean> getEquipe() {
		return equipe;
	}
}
