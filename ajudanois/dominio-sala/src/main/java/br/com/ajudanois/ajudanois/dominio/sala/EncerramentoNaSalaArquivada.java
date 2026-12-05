package br.com.ajudanois.ajudanois.dominio.sala;

import java.util.Objects;

import br.com.ajudanois.ajudanois.dominio.administrativo.sala.SalaArquivada;
import br.com.ajudanois.ajudanois.dominio.evento.IOuvinteEvento;
import br.com.ajudanois.ajudanois.dominio.sala.avaliacaopostada.spi.IAvaliacaoPostadaRepositorio;
import br.com.ajudanois.ajudanois.dominio.sala.chamada.spi.IChamadaRepositorio;

/**
 * Observer do arquivamento da sala (F04, RN011). A chamada aberta (F11, RN012) e a avaliação postada
 * aberta (F13, RN012) se encerram no momento do arquivamento, e o encerramento fica gravado: se a sala
 * for desarquivada, elas continuam encerradas.
 */
public final class EncerramentoNaSalaArquivada implements IOuvinteEvento<SalaArquivada> {
	private final IChamadaRepositorio chamadas;
	private final IAvaliacaoPostadaRepositorio avaliacoes;

	public EncerramentoNaSalaArquivada(IChamadaRepositorio chamadas, IAvaliacaoPostadaRepositorio avaliacoes) {
		this.chamadas = Objects.requireNonNull(chamadas);
		this.avaliacoes = Objects.requireNonNull(avaliacoes);
	}

	@Override
	public Class<SalaArquivada> getTipoEvento() {
		return SalaArquivada.class;
	}

	@Override
	public void receber(SalaArquivada evento) {
		Objects.requireNonNull(evento);
		var agora = evento.arquivadaEm();
		for (var chamada : chamadas.listarPorSala(evento.sala())) {
			if (chamada.abertaEm(agora)) {
				chamadas.alterar(chamada.encerrar(agora));
			}
		}
		if (avaliacoes.existePorSala(evento.sala())) {
			var avaliacao = avaliacoes.buscarPorSala(evento.sala());
			var encerrada = avaliacao.encerrarPeloArquivamento(agora);
			if (encerrada != avaliacao) {
				avaliacoes.alterar(encerrada);
			}
		}
	}
}
