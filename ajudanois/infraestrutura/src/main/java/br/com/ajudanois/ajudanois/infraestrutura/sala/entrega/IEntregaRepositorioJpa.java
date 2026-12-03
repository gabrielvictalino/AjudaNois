package br.com.ajudanois.ajudanois.infraestrutura.sala.entrega;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import br.com.ajudanois.ajudanois.aplicacao.sala.entrega.EntregaProjecao;

public interface IEntregaRepositorioJpa extends JpaRepository<EntregaJpa, Long> {
	boolean existsByAtividade(Long atividade);

	boolean existsByAtividadeAndAluno(Long atividade, String aluno);

	Optional<EntregaJpa> findByAtividadeAndAluno(Long atividade, String aluno);

	List<EntregaJpa> findByAtividadeOrderByEntregueEm(Long atividade);

	@Query("""
			select new br.com.ajudanois.ajudanois.aplicacao.sala.entrega.EntregaProjecao(
			       e.identificador, e.aluno, e.entregueEm, e.corrigidaEm)
			  from EntregaJpa e
			 where e.atividade = :atividade
			""")
	Page<EntregaProjecao> pesquisar(Long atividade, Pageable pageable);
}
