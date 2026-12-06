package br.com.ajudanois.ajudanois.infraestrutura.administrativo.materia;

import java.util.List;
import java.util.Optional;

import org.jspecify.annotations.Nullable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import br.com.ajudanois.ajudanois.aplicacao.administrativo.materia.MateriaProjecao;
import br.com.ajudanois.ajudanois.dominio.Autorizacao;
import br.com.ajudanois.ajudanois.dominio.administrativo.usuario.SituacaoUsuario;

public interface IMateriaRepositorioJpa extends JpaRepository<MateriaJpa, Long> {
	@Query("""
			select count(m) > 0
			  from MateriaJpa m
			 where m.codigo = :codigo
			   and (:ignorado is null or m.identificador <> :ignorado)
			""")
	boolean existePorCodigo(String codigo, @Nullable Long ignorado);

	/** F04: a matéria está em uso quando alguma sala, de qualquer situação, pertence a ela. */
	@Query("select count(s) > 0 from SalaJpa s where s.materia = :materia")
	boolean usadaPorSala(Long materia);

	/** F02: a matéria está em uso quando algum processo seletivo, de qualquer situação, é dela. */
	@Query("select count(p) > 0 from ProcessoSeletivoJpa p where p.materia = :materia")
	boolean usadaPorProcessoSeletivo(Long materia);

	/** F04: nomes das salas ativas (nem arquivadas nem excluídas) da matéria em que o professor está. */
	@Query("""
			select s.nome
			  from SalaJpa s
			 where s.materia = :materia
			   and :professor member of s.professores
			   and s.arquivada = false
			   and s.excluidaEm is null
			 order by s.nome
			""")
	List<String> salasAtivasDoProfessor(Long materia, String professor);

	@Query("select m from MateriaJpa m where m.codigo = :codigo")
	Optional<MateriaJpa> buscarPorCodigo(String codigo);

	/** F09: as matérias que o professor leciona, ativas ou arquivadas. */
	@Query("select m from MateriaJpa m where :professor member of m.professores order by m.codigo")
	List<MateriaJpa> lecionadasPor(String professor);

	@Query("""
			select count(u) > 0
			  from UsuarioJpa u
			 where u.email = :email
			   and u.papel = :papel
			   and u.situacao <> :removido
			""")
	boolean existeUsuario(String email, Autorizacao papel, SituacaoUsuario removido);

	@Query("""
			select new br.com.ajudanois.ajudanois.aplicacao.administrativo.materia.MateriaProjecao(
			       m.identificador, m.codigo, m.nome, m.arquivada, size(m.professores),
			       (select count(s) from SalaJpa s where s.materia = m.identificador),
			       (select count(p) from ProcessoSeletivoJpa p where p.materia = m.identificador))
			  from MateriaJpa m
			 where (:termo is null or lower(m.nome) like :termo escape '\\' or m.codigo like :termo escape '\\')
			   and (:arquivada is null or m.arquivada = :arquivada)
			""")
	Page<MateriaProjecao> pesquisar(@Nullable String termo, @Nullable Boolean arquivada, Pageable pageable);
}
