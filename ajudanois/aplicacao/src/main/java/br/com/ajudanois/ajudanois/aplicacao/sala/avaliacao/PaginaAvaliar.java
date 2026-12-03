package br.com.ajudanois.ajudanois.aplicacao.sala.avaliacao;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import br.com.ajudanois.ajudanois.aplicacao.administrativo.sala.Pessoa;

/**
 * Aba "Avaliar" da sala (RN002, RN003 e RN005): os monitores que o aluno pode avaliar, se ele pode
 * enviar a avaliação avulsa agora ou a partir de que dia, e a avaliação postada da sala, se houver.
 */
public record PaginaAvaliar(String sala, String salaNome, boolean salaAtiva, boolean alunoDaSala,
		List<Pessoa> monitores, Optional<LocalDate> proximoEnvio, Optional<PostadaParaAluno> postada) {
}
