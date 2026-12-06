package br.com.ajudanois.ajudanois.infraestrutura.administrativo.sala;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

import org.jspecify.annotations.Nullable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import br.com.ajudanois.ajudanois.aplicacao.administrativo.sala.ConvitePendente;
import br.com.ajudanois.ajudanois.aplicacao.administrativo.sala.SalaProjecao;
import br.com.ajudanois.ajudanois.dominio.Autorizacao;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.SituacaoConvite;
import br.com.ajudanois.ajudanois.dominio.administrativo.usuario.SituacaoUsuario;

public interface ISalaRepositorioJpa extends JpaRepository<SalaJpa, Long> {
	Optional<SalaJpa> findByCodigoConvite(String codigoConvite);

	boolean existsByCodigoConvite(String codigoConvite);

	@Query("select count(s) > 0 from SalaJpa s where :codigo member of s.codigosAnteriores")
	boolean existeCodigoAnterior(String codigo);

	@Query("""
			select count(u) > 0
			  from UsuarioJpa u
			 where u.email = :email
			   and u.papel = :papel
			   and u.situacao = :ativo
			""")
	boolean existeUsuario(String email, Autorizacao papel, SituacaoUsuario ativo);

	@Query("select m.identificador from MateriaJpa m where m.arquivada = false order by m.codigo")
	List<Long> materiasAtivas();

	/** F02: algum processo seletivo, em qualquer situação, usa a sala. */
	@Query("select count(p) > 0 from ProcessoSeletivoJpa p where :sala member of p.salas")
	boolean vinculadaAProcessoSeletivo(Long sala);

	/** F02: processo com inscrições abertas ou em avaliação (não foi cancelado nem finalizado). */
	@Query("""
			select count(p) > 0
			  from ProcessoSeletivoJpa p
			 where :sala member of p.salas
			   and p.cancelado = false
			   and p.finalizado = false
			""")
	boolean vinculadaAProcessoSeletivoEmAndamento(Long sala);

	/** F09 (RN006): salas em que a pessoa participa como professora, monitora ou aluna. */
	@Query("""
			select s
			  from SalaJpa s
			 where :pessoa member of s.professores
			    or :pessoa member of s.monitores
			    or :pessoa member of s.alunos
			""")
	List<SalaJpa> participadasPor(String pessoa);

	@Query("select s.identificador from SalaJpa s where s.excluidaEm < :data")
	List<Long> excluidasAntesDe(LocalDate data);

	@Query("""
			select new br.com.ajudanois.ajudanois.aplicacao.administrativo.sala.SalaProjecao(
			       s.identificador, s.nome, m.codigo, m.nome, s.arquivada, s.excluidaEm,
			       size(s.alunos), size(s.monitores), s.maximoMonitores)
			  from SalaJpa s
			  join MateriaJpa m on m.identificador = s.materia
			 where (:termo is null
			        or lower(s.nome) like :termo escape '\\'
			        or lower(m.nome) like :termo escape '\\'
			        or m.codigo like :termo escape '\\')
			   and (:excluidas = false or s.excluidaEm is not null)
			   and (:excluidas = true or s.excluidaEm is null)
			   and (:arquivada is null or s.arquivada = :arquivada)
			   and (:participante is null
			        or :participante member of s.professores
			        or :participante member of s.monitores
			        or :participante member of s.alunos)
			""")
	Page<SalaProjecao> pesquisar(@Nullable String termo, boolean excluidas, @Nullable Boolean arquivada,
			@Nullable String participante, Pageable pageable);

	@Query("""
			select u.email, u.nome
			  from UsuarioJpa u
			 where u.email in :emails
			   and u.nome is not null
			""")
	List<Object[]> nomes(Collection<String> emails);

	@Query("""
			select new br.com.ajudanois.ajudanois.aplicacao.administrativo.sala.ConvitePendente(
			       s.identificador, s.nome, m.codigo, m.nome, c.enviadoEm)
			  from SalaJpa s
			  join s.convites c
			  join MateriaJpa m on m.identificador = s.materia
			 where c.aluno = :aluno
			   and c.situacao = :pendente
			   and s.arquivada = false
			   and s.excluidaEm is null
			 order by c.enviadoEm desc
			""")
	List<ConvitePendente> convitesPendentes(String aluno, SituacaoConvite pendente);
}
