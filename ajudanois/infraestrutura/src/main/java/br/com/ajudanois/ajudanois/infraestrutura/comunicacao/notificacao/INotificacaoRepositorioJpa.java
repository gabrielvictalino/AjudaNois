package br.com.ajudanois.ajudanois.infraestrutura.comunicacao.notificacao;

import org.jspecify.annotations.Nullable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import br.com.ajudanois.ajudanois.aplicacao.comunicacao.notificacao.NotificacaoProjecao;

public interface INotificacaoRepositorioJpa extends JpaRepository<NotificacaoJpa, Long> {
	@Query("""
			select new br.com.ajudanois.ajudanois.aplicacao.comunicacao.notificacao.NotificacaoProjecao(n.identificador, n.destinatario, n.assunto, n.link, n.enviadaEm)
			  from NotificacaoJpa n
			 where (:termo is null or n.destinatario like :termo escape '\\' or lower(n.assunto) like :termo escape '\\')
			""")
	Page<NotificacaoProjecao> pesquisar(@Nullable String termo, Pageable pageable);
}
