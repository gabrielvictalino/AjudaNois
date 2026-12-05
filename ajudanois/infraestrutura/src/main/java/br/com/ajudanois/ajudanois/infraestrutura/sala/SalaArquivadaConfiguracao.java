package br.com.ajudanois.ajudanois.infraestrutura.sala;

import org.jspecify.annotations.NullMarked;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import br.com.ajudanois.ajudanois.dominio.sala.EncerramentoNaSalaArquivada;
import br.com.ajudanois.ajudanois.dominio.sala.avaliacaopostada.spi.IAvaliacaoPostadaRepositorio;
import br.com.ajudanois.ajudanois.dominio.sala.chamada.spi.IChamadaRepositorio;

/** Registra o ouvinte que encerra a chamada e a avaliação quando a sala é arquivada (F11 e F13, RN012). */
@NullMarked
@Configuration
public class SalaArquivadaConfiguracao {
	@Bean
	EncerramentoNaSalaArquivada encerramentoNaSalaArquivada(IChamadaRepositorio chamadas,
			IAvaliacaoPostadaRepositorio avaliacoes) {
		return new EncerramentoNaSalaArquivada(chamadas, avaliacoes);
	}
}
