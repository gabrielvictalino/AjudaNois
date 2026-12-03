package br.com.ajudanois.ajudanois.infraestrutura.comunicacao.conversa;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

import org.jspecify.annotations.Nullable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import br.com.ajudanois.ajudanois.aplicacao.comunicacao.conversa.ConversaProjecao;
import br.com.ajudanois.ajudanois.dominio.comunicacao.conversa.TipoConversa;
import br.com.ajudanois.ajudanois.dominio.comunicacao.mensagem.SituacaoMensagem;

public interface IConversaRepositorioJpa extends JpaRepository<ConversaJpa, Long> {
	boolean existsByChave(String chave);

	Optional<ConversaJpa> findByChave(String chave);

	/** RN002 e RN012: uma sala ativa (nem arquivada nem excluída) com as duas pessoas. */
	@Query("""
			select count(s) > 0
			  from SalaJpa s
			 where s.arquivada = false
			   and s.excluidaEm is null
			   and (:pessoa member of s.professores or :pessoa member of s.monitores or :pessoa member of s.alunos)
			   and (:outra member of s.professores or :outra member of s.monitores or :outra member of s.alunos)
			""")
	boolean compartilhamSalaAtiva(String pessoa, String outra);

	/**
	 * RN010: as conversas da pessoa (as individuais dela e os chats das salas não excluídas de que
	 * participa), com a outra pessoa ou a sala, as não lidas e a última mensagem.
	 */
	@Query("""
			select new br.com.ajudanois.ajudanois.aplicacao.comunicacao.conversa.ConversaProjecao(
			       c.identificador, c.tipo, s.identificador, s.nome, p, u.nome,
			       (select count(m)
			          from MensagemJpa m
			         where m.conversa = c
			           and m.situacao = :visivel
			           and m.autor <> :participante
			           and not exists (select l from MensagemJpa lida join lida.leituras l
			                            where lida = m and l.leitor = :participante)),
			       (select max(m.enviadaEm) from MensagemJpa m where m.conversa = c))
			  from ConversaJpa c
			  left join c.sala s
			  left join c.pessoas p on p <> :participante
			  left join UsuarioJpa u on u.email = p
			 where c.tipo <> :comentarios
			   and (:tipo is null or c.tipo = :tipo)
			   and (:participante member of c.pessoas
			        or (c.tipo = :chat
			            and s.excluidaEm is null
			            and (:participante member of s.professores
			                 or :participante member of s.monitores
			                 or :participante member of s.alunos)))
			""")
	List<ConversaProjecao> pesquisar(String participante, @Nullable TipoConversa tipo, TipoConversa comentarios,
			TipoConversa chat, SituacaoMensagem visivel);

	@Query("""
			select s.identificador
			  from SalaJpa s
			 where s.arquivada = false
			   and s.excluidaEm is null
			   and (:participante member of s.professores
			        or :participante member of s.monitores
			        or :participante member of s.alunos)
			 order by s.nome
			""")
	List<Long> salasAtivas(String participante);

	@Query("""
			select u.email, u.nome
			  from UsuarioJpa u
			 where u.email in :emails
			   and u.nome is not null
			""")
	List<Object[]> nomes(Collection<String> emails);
}
