package br.com.ajudanois.ajudanois.aplicacao.comunicacao.mensagem;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import br.com.ajudanois.ajudanois.aplicacao.administrativo.sala.Pessoa;
import br.com.ajudanois.ajudanois.dominio.comunicacao.mensagem.MensagemIdentificador;
import br.com.ajudanois.ajudanois.dominio.comunicacao.mensagem.SituacaoMensagem;

/**
 * Uma mensagem como aparece na conversa. A apagada e a ocultada não têm texto nem anexo (RN008,
 * RN011). As ações dizem o que quem está logado pode fazer com ela.
 */
public record MensagemDetalhe(MensagemIdentificador identificador, Pessoa autor, boolean minha,
		Optional<String> texto, Optional<AnexoResumo> anexo, Optional<RespostaResumo> resposta,
		LocalDateTime enviadaEm, Optional<LocalDateTime> editadaEm, SituacaoMensagem situacao,
		List<LeituraDetalhe> leituras, boolean podeResponder, boolean podeEditar, boolean podeExcluir,
		boolean podeOcultar) {
}
