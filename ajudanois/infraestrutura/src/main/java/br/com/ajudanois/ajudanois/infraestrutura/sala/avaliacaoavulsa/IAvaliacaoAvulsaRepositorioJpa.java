package br.com.ajudanois.ajudanois.infraestrutura.sala.avaliacaoavulsa;

import java.time.LocalDateTime;
import java.util.List;

import org.jspecify.annotations.Nullable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import br.com.ajudanois.ajudanois.aplicacao.sala.avaliacaoavulsa.AvaliacaoAvulsaProjecao;

public interface IAvaliacaoAvulsaRepositorioJpa extends JpaRepository<AvaliacaoAvulsaJpa, Long> {
	@Query("""
			select count(a) > 0
			  from AvaliacaoAvulsaJpa a
			 where a.autor = :autor
			   and a.sala.identificador = :sala
			   and a.enviadaEm >= :desde
			""")
	boolean existeDoAutorNaSalaDesde(String autor, Long sala, LocalDateTime desde);

	@Query("select a from AvaliacaoAvulsaJpa a where a.sala.identificador = :sala order by a.enviadaEm desc")
	List<AvaliacaoAvulsaJpa> daSala(Long sala);

	@Query("select distinct a.sala.identificador from AvaliacaoAvulsaJpa a")
	List<Long> salasAvaliadas();

	@Query("""
			select a
			  from AvaliacaoAvulsaJpa a
			 where a.autor = :autor
			   and a.ocultaDoAutor = false
			 order by a.enviadaEm desc
			""")
	List<AvaliacaoAvulsaJpa> visiveisAoAutor(String autor);

	/** Sem o autor: a pesquisa é anônima (RN008). */
	@Query("""
			select new br.com.ajudanois.ajudanois.aplicacao.sala.avaliacaoavulsa.AvaliacaoAvulsaProjecao(
			       a.identificador, s.identificador, a.monitor, a.texto, a.enviadaEm, a.editadaEm, a.excluidaEm)
			  from AvaliacaoAvulsaJpa a
			  join a.sala s
			 where (:sala is null or s.identificador = :sala)
			   and (:professor is null or :professor member of s.professores)
			""")
	Page<AvaliacaoAvulsaProjecao> pesquisar(@Nullable Long sala, @Nullable String professor, Pageable pageable);
}
