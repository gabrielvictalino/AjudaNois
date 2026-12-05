package br.com.ajudanois.ajudanois.infraestrutura.administrativo.usuario;

import java.util.List;

import org.jspecify.annotations.Nullable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import br.com.ajudanois.ajudanois.aplicacao.administrativo.usuario.UsuarioProjecao;
import br.com.ajudanois.ajudanois.dominio.Autorizacao;
import br.com.ajudanois.ajudanois.dominio.administrativo.usuario.SituacaoUsuario;

public interface IUsuarioRepositorioJpa extends JpaRepository<UsuarioJpa, String> {
	@Query("""
			select count(u)
			  from UsuarioJpa u
			 where u.papel = :papel
			   and u.situacao = :situacao
			""")
	long contar(Autorizacao papel, SituacaoUsuario situacao);

	/** F09 e F10: os códigos das matérias ativas que o professor leciona, guardadas só na matéria. */
	@Query("""
			select m.codigo
			  from MateriaJpa m
			 where :professor member of m.professores
			   and m.arquivada = false
			 order by m.codigo
			""")
	List<String> materiasAtivasDoProfessor(String professor);

	@Query("""
			select count(u) > 0
			  from UsuarioJpa u
			 where u.matricula = :matricula
			   and u.email <> :ignorado
			""")
	boolean existePorMatricula(String matricula, String ignorado);

	@Query("""
			select new br.com.ajudanois.ajudanois.aplicacao.administrativo.usuario.UsuarioProjecao(u.email, u.nome, u.papel, u.situacao, u.matricula)
			  from UsuarioJpa u
			 where (:termo is null
			        or lower(u.email) like :termo escape '\\'
			        or lower(u.nome) like :termo escape '\\'
			        or u.matricula like :termo escape '\\')
			   and (:papel is null or u.papel = :papel)
			   and (:situacao is null or u.situacao = :situacao)
			""")
	Page<UsuarioProjecao> pesquisar(@Nullable String termo, @Nullable Autorizacao papel,
			@Nullable SituacaoUsuario situacao, Pageable pageable);
}
