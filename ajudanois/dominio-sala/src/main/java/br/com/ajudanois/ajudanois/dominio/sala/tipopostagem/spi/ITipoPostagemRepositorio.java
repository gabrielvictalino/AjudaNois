package br.com.ajudanois.ajudanois.dominio.sala.tipopostagem.spi;

import java.util.Optional;

import br.com.ajudanois.ajudanois.dominio.sala.tipopostagem.Cor;
import br.com.ajudanois.ajudanois.dominio.sala.tipopostagem.TipoPostagem;
import br.com.ajudanois.ajudanois.dominio.sala.tipopostagem.TipoPostagemIdentificador;
import br.com.ajudanois.ajudanois.dominio.sala.tipopostagem.TipoPostagemSistema;

import dev.sauloaraujo.d5.framework.dominio.spi.IAgregadoRepositorio;

/**
 * Repositório dos tipos de postagem. A exclusão guarda o tipo como excluído (RN006): ele deixa de
 * existir para a busca e a pesquisa, mas o nome continua reservado e as postagens antigas continuam
 * com o último nome e a última cor dele.
 */
public interface ITipoPostagemRepositorio extends IAgregadoRepositorio<TipoPostagemIdentificador, TipoPostagem> {
	/**
	 * Se algum tipo, inclusive excluído, tem o nome normalizado informado (ver
	 * {@link TipoPostagem#normalizarNome(String)}), ignorando o tipo informado.
	 */
	boolean existePorNome(String nomeNormalizado, Optional<TipoPostagemIdentificador> identificadorIgnorado);

	/** Se algum tipo não excluído, ativo ou desativado, tem a cor, ignorando o tipo informado (RN003). */
	boolean existePorCor(Cor cor, Optional<TipoPostagemIdentificador> identificadorIgnorado);

	boolean existePorSistema(TipoPostagemSistema sistema);

	/** Quantidade de postagens do mural (F06) que usam o tipo. */
	long contarPostagens(TipoPostagemIdentificador identificador);
}
