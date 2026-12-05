package br.com.ajudanois.ajudanois.infraestrutura.comunicacao.conversa;

import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.function.Supplier;

import org.springframework.stereotype.Component;

import br.com.ajudanois.ajudanois.dominio.comunicacao.conversa.PostagemDoMural;
import br.com.ajudanois.ajudanois.dominio.comunicacao.conversa.PostagemReferencia;
import br.com.ajudanois.ajudanois.dominio.comunicacao.conversa.spi.IPostagensDoMural;
import br.com.ajudanois.ajudanois.dominio.sala.atividade.AtividadeIdentificador;
import br.com.ajudanois.ajudanois.dominio.sala.atividade.spi.IAtividadeRepositorio;
import br.com.ajudanois.ajudanois.dominio.sala.avaliacaopostada.AvaliacaoPostadaIdentificador;
import br.com.ajudanois.ajudanois.dominio.sala.avaliacaopostada.spi.IAvaliacaoPostadaRepositorio;
import br.com.ajudanois.ajudanois.dominio.sala.chamada.ChamadaIdentificador;
import br.com.ajudanois.ajudanois.dominio.sala.chamada.spi.IChamadaRepositorio;
import br.com.ajudanois.ajudanois.dominio.sala.postagem.PostagemIdentificador;
import br.com.ajudanois.ajudanois.dominio.sala.postagem.spi.IPostagemRepositorio;
import dev.sauloaraujo.d5.framework.dominio.AgregadoInexistenteExcecao;

/**
 * Acha o cartão do mural pela referência dos comentários (F07, RN003): uma postagem da F06, ou a
 * atividade, a chamada ou a avaliação postada, pelos seus prefixos.
 */
@Component
public class PostagensDoMural implements IPostagensDoMural {
	private final IPostagemRepositorio postagens;
	private final IAtividadeRepositorio atividades;
	private final IChamadaRepositorio chamadas;
	private final IAvaliacaoPostadaRepositorio avaliacoes;

	public PostagensDoMural(IPostagemRepositorio postagens, IAtividadeRepositorio atividades,
			IChamadaRepositorio chamadas, IAvaliacaoPostadaRepositorio avaliacoes) {
		this.postagens = Objects.requireNonNull(postagens);
		this.atividades = Objects.requireNonNull(atividades);
		this.chamadas = Objects.requireNonNull(chamadas);
		this.avaliacoes = Objects.requireNonNull(avaliacoes);
	}

	@Override
	public Optional<PostagemDoMural> buscar(PostagemReferencia referencia) {
		var valor = Objects.requireNonNull(referencia).toString();
		try {
			if (valor.startsWith(PostagemReferencia.PREFIXO_ATIVIDADE)) {
				var id = new AtividadeIdentificador(valor.substring(PostagemReferencia.PREFIXO_ATIVIDADE.length()));
				return achar(atividades.existePorIdentificador(id), () -> atividades.buscarPorIdentificador(id),
						atividade -> new PostagemDoMural(atividade.getSala(), Set.of()));
			}
			if (valor.startsWith(PostagemReferencia.PREFIXO_CHAMADA)) {
				var id = new ChamadaIdentificador(valor.substring(PostagemReferencia.PREFIXO_CHAMADA.length()));
				return achar(chamadas.existePorIdentificador(id), () -> chamadas.buscarPorIdentificador(id),
						chamada -> new PostagemDoMural(chamada.getSala(), Set.of()));
			}
			if (valor.startsWith(PostagemReferencia.PREFIXO_AVALIACAO)) {
				var id = new AvaliacaoPostadaIdentificador(
						valor.substring(PostagemReferencia.PREFIXO_AVALIACAO.length()));
				return achar(avaliacoes.existePorIdentificador(id), () -> avaliacoes.buscarPorIdentificador(id),
						avaliacao -> new PostagemDoMural(avaliacao.getSala(), Set.of()));
			}
			var id = new PostagemIdentificador(valor);
			return achar(postagens.existePorIdentificador(id), () -> postagens.buscarPorIdentificador(id),
					postagem -> new PostagemDoMural(postagem.getSala(), postagem.destinatariosEscolhidos()));
		} catch (AgregadoInexistenteExcecao | IllegalArgumentException referenciaInvalida) {
			// Identificador que não é de nenhum registro: a referência não aponta para nada.
			return Optional.empty();
		}
	}

	private static <T> Optional<PostagemDoMural> achar(boolean existe, Supplier<T> buscar,
			Function<T, PostagemDoMural> converter) {
		return existe ? Optional.of(converter.apply(buscar.get())) : Optional.empty();
	}
}
