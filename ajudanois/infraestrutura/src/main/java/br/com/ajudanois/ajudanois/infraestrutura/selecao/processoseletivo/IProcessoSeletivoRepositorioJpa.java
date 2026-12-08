package br.com.ajudanois.ajudanois.infraestrutura.selecao.processoseletivo;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;

import org.jspecify.annotations.Nullable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import br.com.ajudanois.ajudanois.aplicacao.selecao.processoseletivo.ProcessoSeletivoProjecao;
import br.com.ajudanois.ajudanois.dominio.selecao.inscricao.SituacaoInscricao;

public interface IProcessoSeletivoRepositorioJpa extends JpaRepository<ProcessoSeletivoJpa, Long> {
	/**
	 * RN016: busca por título, nome ou código da matéria; a situação (RN003) vira condições sobre o fim
	 * das inscrições e os indicadores de cancelado, finalizado e inscrições finalizadas. RN001: o professor só vê as matérias que leciona.
	 */
	@Query("""
			select new br.com.ajudanois.ajudanois.aplicacao.selecao.processoseletivo.ProcessoSeletivoProjecao(
			       p.identificador, p.titulo, m.codigo, m.nome, p.semestre, p.vagas, p.inicio, p.fim,
			       p.cancelado, p.finalizado, p.inscricoesFinalizadas,
			       (select count(i) from InscricaoJpa i where i.processo = p.identificador and i.situacao <> :cancelada),
			       (select count(s) from InscricaoJpa i join i.salasAlocadas s where i.processo = p.identificador and i.situacao = :aprovada))
			  from ProcessoSeletivoJpa p
			  join MateriaJpa m on m.identificador = p.materia
			 where (:termo is null
			        or lower(p.titulo) like :termo escape '\\'
			        or lower(m.nome) like :termo escape '\\'
			        or m.codigo like :termo escape '\\')
			   and (:professor is null or :professor member of m.professores)
			   and (:cancelado is null or p.cancelado = :cancelado)
			   and (:finalizado is null or p.finalizado = :finalizado)
			   and (:abertas is null
			        or (:abertas = true and p.inscricoesFinalizadas = false and p.fim >= :hoje)
			        or (:abertas = false and (p.inscricoesFinalizadas = true or p.fim < :hoje)))
			""")
	Page<ProcessoSeletivoProjecao> pesquisar(@Nullable String termo, @Nullable String professor,
			@Nullable Boolean cancelado, @Nullable Boolean finalizado, @Nullable Boolean abertas, LocalDate hoje,
			SituacaoInscricao cancelada, SituacaoInscricao aprovada, Pageable pageable);

	@Query("""
			select u.email, u.nome
			  from UsuarioJpa u
			 where u.email in :emails
			   and u.nome is not null
			""")
	List<Object[]> nomes(Collection<String> emails);

	@Query("select m.identificador from MateriaJpa m where m.arquivada = false order by m.codigo")
	List<Long> materiasAtivas();

	@Query("select s.identificador from SalaJpa s where s.arquivada = false and s.excluidaEm is null order by s.nome")
	List<Long> salasAtivas();
}
