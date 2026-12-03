package br.com.ajudanois.ajudanois.infraestrutura.selecao.inscricao;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import br.com.ajudanois.ajudanois.dominio.selecao.inscricao.SituacaoInscricao;

public interface IInscricaoRepositorioJpa extends JpaRepository<InscricaoJpa, Long> {
	boolean existsByProcesso(Long processo);

	boolean existsByProcessoAndSituacaoNot(Long processo, SituacaoInscricao situacao);

	@Query("""
			select i
			  from InscricaoJpa i
			 where i.processo = :processo
			   and i.situacao <> :cancelada
			 order by i.inscritaEm, i.identificador
			""")
	List<InscricaoJpa> candidatos(Long processo, SituacaoInscricao cancelada);
}
