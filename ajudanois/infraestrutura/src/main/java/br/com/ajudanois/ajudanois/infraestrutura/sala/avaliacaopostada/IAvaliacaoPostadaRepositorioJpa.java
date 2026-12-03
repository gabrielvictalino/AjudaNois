package br.com.ajudanois.ajudanois.infraestrutura.sala.avaliacaopostada;

import java.util.List;
import java.util.Optional;

import org.jspecify.annotations.Nullable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import br.com.ajudanois.ajudanois.aplicacao.sala.avaliacaopostada.AvaliacaoPostadaProjecao;

public interface IAvaliacaoPostadaRepositorioJpa extends JpaRepository<AvaliacaoPostadaJpa, Long> {
	@Query("select count(a) > 0 from AvaliacaoPostadaJpa a where a.sala.identificador = :sala")
	boolean existePorSala(Long sala);

	@Query("select a from AvaliacaoPostadaJpa a where a.sala.identificador = :sala")
	Optional<AvaliacaoPostadaJpa> buscarPorSala(Long sala);

	@Query("select a.sala.identificador from AvaliacaoPostadaJpa a")
	List<Long> salasComAvaliacao();

	@Query("""
			select distinct a
			  from AvaliacaoPostadaJpa a
			  join a.respostas r
			 where r.autor = :aluno
			""")
	List<AvaliacaoPostadaJpa> respondidasPor(String aluno);

	@Query("""
			select new br.com.ajudanois.ajudanois.aplicacao.sala.avaliacaopostada.AvaliacaoPostadaProjecao(
			       a.identificador, s.identificador, a.titulo, a.prazo, a.postadaEm)
			  from AvaliacaoPostadaJpa a
			  join a.sala s
			 where (:sala is null or s.identificador = :sala)
			   and (:professor is null or :professor member of s.professores)
			""")
	Page<AvaliacaoPostadaProjecao> pesquisar(@Nullable Long sala, @Nullable String professor, Pageable pageable);
}
