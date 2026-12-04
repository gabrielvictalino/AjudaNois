package br.com.ajudanois.ajudanois.infraestrutura.comunicacao.notificacao;

import org.springframework.data.jpa.repository.JpaRepository;

/** Registro dos e-mails enviados, gravado pelo notificador; não há tela que o consulte. */
public interface INotificacaoRepositorioJpa extends JpaRepository<NotificacaoJpa, Long> {
}
