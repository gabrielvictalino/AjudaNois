package br.com.ajudanois.ajudanois.infraestrutura.comunicacao.notificacao;

import org.springframework.data.jpa.repository.JpaRepository;

public interface IAceiteNotificacaoRepositorioJpa extends JpaRepository<AceiteNotificacaoJpa, String> {
}
