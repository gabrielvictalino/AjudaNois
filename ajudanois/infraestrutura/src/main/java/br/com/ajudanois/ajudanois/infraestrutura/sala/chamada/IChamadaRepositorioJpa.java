package br.com.ajudanois.ajudanois.infraestrutura.sala.chamada;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import br.com.ajudanois.ajudanois.aplicacao.sala.chamada.ChamadaProjecao;

public interface IChamadaRepositorioJpa extends JpaRepository<ChamadaJpa, Long> {
	boolean existsBySalaAndDiaAndCanceladaFalse(Long sala, LocalDate dia);

	boolean existsByCodigo(String codigo);

	Optional<ChamadaJpa> findByCodigo(String codigo);

	List<ChamadaJpa> findBySalaOrderByAbertaEmDesc(Long sala);

	@Query("select c from ChamadaJpa c where :aluno member of c.alunos order by c.abertaEm desc")
	List<ChamadaJpa> listarPorAluno(String aluno);

	@Query("""
			select new br.com.ajudanois.ajudanois.aplicacao.sala.chamada.ChamadaProjecao(
			       c.identificador, c.titulo, c.dia, c.forma, c.limiteHoras, c.abertaEm, c.encerradaEm,
			       c.cancelada,
			       case when s.identificador is null or s.arquivada = true or s.excluidaEm is not null
			            then true else false end,
			       size(c.alunos), size(c.presencas))
			  from ChamadaJpa c
			  left join SalaJpa s on s.identificador = c.sala
			 where c.sala = :sala
			""")
	Page<ChamadaProjecao> pesquisar(Long sala, Pageable pageable);
}
