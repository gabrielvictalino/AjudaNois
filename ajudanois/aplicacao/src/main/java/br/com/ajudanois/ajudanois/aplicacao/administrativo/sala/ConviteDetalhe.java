package br.com.ajudanois.ajudanois.aplicacao.administrativo.sala;

import java.time.LocalDate;

import br.com.ajudanois.ajudanois.dominio.administrativo.sala.SituacaoConvite;

/** Convite por e-mail mostrado ao professor na página de participantes (RN008). */
public record ConviteDetalhe(Pessoa aluno, LocalDate enviadoEm, LocalDate validade, SituacaoConvite situacao) {
}
