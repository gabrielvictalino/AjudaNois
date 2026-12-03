package br.com.ajudanois.ajudanois.infraestrutura.selecao.historico;

import java.util.Optional;

import org.jspecify.annotations.Nullable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import br.com.ajudanois.ajudanois.aplicacao.selecao.historico.HistoricoAcademicoProjecao;

public interface IHistoricoAcademicoRepositorioJpa extends JpaRepository<HistoricoAcademicoJpa, String> {
	@Query("select u.matricula from UsuarioJpa u where u.email = :email")
	Optional<String> buscarMatricula(String email);

	@Query("""
			select new br.com.ajudanois.ajudanois.aplicacao.selecao.historico.HistoricoAcademicoProjecao(h.aluno, h.confirmadoSemestre, h.confirmadoEnviadoEm, size(h.confirmadoDisciplinas))
			  from HistoricoAcademicoJpa h
			 where h.confirmadoSemestre is not null
			   and (:semestre is null or h.confirmadoSemestre = :semestre)
			""")
	Page<HistoricoAcademicoProjecao> pesquisar(@Nullable String semestre, Pageable pageable);
}
