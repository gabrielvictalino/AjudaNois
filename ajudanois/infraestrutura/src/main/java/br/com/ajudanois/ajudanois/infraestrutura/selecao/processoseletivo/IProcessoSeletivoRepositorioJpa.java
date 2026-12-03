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
	 * RN016: busca por título, nome ou código da matéria; a situação (RN003) vira condições sobre as
	 * datas e os indicadores de cancelado e finalizado. RN001: o professor só vê as matérias que leciona.
	 */
	@Query("""
			select new br.com.ajudanois.ajudanois.aplicacao.selecao.processoseletivo.ProcessoSeletivoProjecao(
			       p.identificador, p.titulo, m.codigo, m.nome, p.semestre, p.vagas, p.inicio, p.fim,
			       p.cancelado, p.finalizado,
			       (select count(i) from InscricaoJpa i where i.processo = p.identificador and i.situacao <> :cancelada),
			       (select count(i) from InscricaoJpa i where i.processo = p.identificador and i.situacao = :aprovada))
			  from ProcessoSeletivoJpa p
			  join MateriaJpa m on m.identificador = p.materia
			 where (:termo is null
			        or lower(p.titulo) like :termo escape '\\'
			        or lower(m.nome) like :termo escape '\\'
			        or m.codigo like :termo escape '\\')
			   and (:professor is null or :professor member of m.professores)
			   and (:cancelado is null or p.cancelado = :cancelado)
			   and (:finalizado is null or p.finalizado = :finalizado)
			   and (:inicioDepoisDe is null or p.inicio > :inicioDepoisDe)
			   and (:inicioAte is null or p.inicio <= :inicioAte)
			   and (:fimDesde is null or p.fim >= :fimDesde)
			   and (:fimAntesDe is null or p.fim < :fimAntesDe)
			""")
	Page<ProcessoSeletivoProjecao> pesquisar(@Nullable String termo, @Nullable String professor,
			@Nullable Boolean cancelado, @Nullable Boolean finalizado, @Nullable LocalDate inicioDepoisDe,
			@Nullable LocalDate inicioAte, @Nullable LocalDate fimDesde, @Nullable LocalDate fimAntesDe,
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
