package br.com.ajudanois.ajudanois.infraestrutura.sala.atividade;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import br.com.ajudanois.ajudanois.aplicacao.sala.atividade.AtividadeProjecao;

public interface IAtividadeRepositorioJpa extends JpaRepository<AtividadeJpa, Long> {
	List<AtividadeJpa> findBySalaOrderByPrazoDesc(Long sala);

	/** RN017: entrega feita depois do prazo atual. */
	@Query("""
			select count(e) > 0
			  from EntregaJpa e, AtividadeJpa a
			 where a.identificador = :atividade and e.atividade = a.identificador and e.entregueEm > a.prazo
			""")
	boolean possuiEntregaAtrasada(Long atividade);

	@Query("""
			select new br.com.ajudanois.ajudanois.aplicacao.sala.atividade.AtividadeProjecao(
			       a.identificador, a.titulo, a.prazo, a.publicadaEm,
			       (select count(e) from EntregaJpa e where e.atividade = a.identificador))
			  from AtividadeJpa a
			 where a.sala = :sala
			""")
	Page<AtividadeProjecao> pesquisar(Long sala, Pageable pageable);
}
