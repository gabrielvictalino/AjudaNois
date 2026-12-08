package br.com.ajudanois.ajudanois.infraestrutura.sala.tipopostagem;

import java.util.Objects;
import java.util.Optional;

import br.com.ajudanois.ajudanois.dominio.sala.tipopostagem.Cor;
import br.com.ajudanois.ajudanois.dominio.sala.tipopostagem.TipoPostagem;
import br.com.ajudanois.ajudanois.dominio.sala.tipopostagem.TipoPostagemIdentificador;
import br.com.ajudanois.ajudanois.dominio.sala.tipopostagem.TipoPostagemServico;
import br.com.ajudanois.ajudanois.dominio.sala.tipopostagem.TipoPostagemSistema;
import br.com.ajudanois.ajudanois.dominio.sala.tipopostagem.spi.ITipoPostagemRepositorio;
import br.com.ajudanois.ajudanois.infraestrutura.sala.postagem.IPostagemRepositorioJpa;

import dev.sauloaraujo.d5.framework.dominio.AgregadoInexistenteExcecao;
import dev.sauloaraujo.d5.framework.infraestrutura.AgregadoRepositorioAbstrato;

/** Os tipos excluídos ficam guardados com a marca de excluído e não aparecem na busca (RN006). */
public class TipoPostagemRepositorio
		extends AgregadoRepositorioAbstrato<TipoPostagemIdentificador, TipoPostagem, Long, TipoPostagemJpa>
		implements ITipoPostagemRepositorio {
	private final ITipoPostagemRepositorioJpa repositorioJpa;
	private final IPostagemRepositorioJpa postagemRepositorioJpa;

	public TipoPostagemRepositorio(ITipoPostagemRepositorioJpa repositorioJpa,
			IPostagemRepositorioJpa postagemRepositorioJpa) {
		super(repositorioJpa, TipoPostagemServico.IDENTIFICADOR_INEXISTENTE_MODELO);
		this.repositorioJpa = Objects.requireNonNull(repositorioJpa);
		this.postagemRepositorioJpa = Objects.requireNonNull(postagemRepositorioJpa);
	}

	@Override
	protected TipoPostagemJpa paraJpa(TipoPostagem agregado) {
		Objects.requireNonNull(agregado);
		var identificador = agregado.getIdentificador().map(this::paraIdentificadorJpa).orElse(null);
		return new TipoPostagemJpa(identificador, agregado.getNome(), TipoPostagem.normalizarNome(agregado.getNome()),
				agregado.getCor().toString(), agregado.getDescricao().orElse(null), agregado.isAtivo(),
				agregado.getSistema().orElse(null));
	}

	@Override
	protected TipoPostagem paraAgregado(TipoPostagemJpa agregadoJpa) {
		Objects.requireNonNull(agregadoJpa);
		var identificador = new TipoPostagemIdentificador(
				Objects.requireNonNull(agregadoJpa.getIdentificador()).toString());
		return new TipoPostagem(Optional.of(identificador), agregadoJpa.getNome(), new Cor(agregadoJpa.getCor()),
				Optional.ofNullable(agregadoJpa.getDescricao()), Optional.of(agregadoJpa.isAtivo()),
				Optional.ofNullable(agregadoJpa.getSistema()));
	}

	@Override
	protected Long paraIdentificadorJpa(TipoPostagemIdentificador identificador) {
		Objects.requireNonNull(identificador);
		return converter(identificador).orElseThrow(() -> inexistente(identificador));
	}

	private static AgregadoInexistenteExcecao inexistente(TipoPostagemIdentificador identificador) {
		return new AgregadoInexistenteExcecao(
				TipoPostagemServico.IDENTIFICADOR_INEXISTENTE_MODELO.formatted(identificador));
	}

	private static Optional<Long> converter(TipoPostagemIdentificador identificador) {
		try {
			return Optional.of(Long.valueOf(identificador.toString()));
		} catch (NumberFormatException excecao) {
			return Optional.empty();
		}
	}

	private Optional<TipoPostagemJpa> buscarNaoExcluido(TipoPostagemIdentificador identificador) {
		return converter(identificador).flatMap(repositorioJpa::findById).filter(jpa -> !jpa.isExcluido());
	}

	@Override
	public TipoPostagem buscarPorIdentificador(TipoPostagemIdentificador identificador) {
		Objects.requireNonNull(identificador);
		return buscarNaoExcluido(identificador).map(this::paraAgregado)
				.orElseThrow(() -> inexistente(identificador));
	}

	@Override
	public boolean existePorIdentificador(TipoPostagemIdentificador identificador) {
		Objects.requireNonNull(identificador);
		return converter(identificador).map(repositorioJpa::existeNaoExcluido).orElse(false);
	}

	/** Marca o tipo como excluído, em vez de apagá-lo (RN006). */
	@Override
	public void excluir(TipoPostagemIdentificador identificador) {
		Objects.requireNonNull(identificador);
		var jpa = buscarNaoExcluido(identificador).orElseThrow(() -> inexistente(identificador));
		jpa.excluir();
		repositorioJpa.save(jpa);
	}

	@Override
	public boolean existePorNome(String nomeNormalizado,
			Optional<TipoPostagemIdentificador> identificadorIgnorado) {
		Objects.requireNonNull(nomeNormalizado);
		Objects.requireNonNull(identificadorIgnorado);
		var identificadorIgnoradoJpa = identificadorIgnorado.flatMap(TipoPostagemRepositorio::converter).orElse(null);
		return repositorioJpa.existePorNome(nomeNormalizado, identificadorIgnoradoJpa);
	}

	@Override
	public boolean existePorCor(Cor cor, Optional<TipoPostagemIdentificador> identificadorIgnorado) {
		Objects.requireNonNull(cor);
		Objects.requireNonNull(identificadorIgnorado);
		var identificadorIgnoradoJpa = identificadorIgnorado.flatMap(TipoPostagemRepositorio::converter).orElse(null);
		return repositorioJpa.existePorCor(cor.toString(), identificadorIgnoradoJpa);
	}

	@Override
	public boolean existePorSistema(TipoPostagemSistema sistema) {
		Objects.requireNonNull(sistema);
		return repositorioJpa.existePorSistema(sistema);
	}

	/** Quantas postagens do mural (F06) usam o tipo, para a confirmação da exclusão (RN006). */
	@Override
	public long contarPostagens(TipoPostagemIdentificador identificador) {
		Objects.requireNonNull(identificador);
		return converter(identificador).map(postagemRepositorioJpa::contarPorTipo).orElse(0L);
	}
}
