package br.com.ajudanois.ajudanois.infraestrutura.selecao.inscricao;

import java.util.List;
import java.util.Optional;

import org.jspecify.annotations.Nullable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import br.com.ajudanois.ajudanois.aplicacao.selecao.inscricao.InscricaoProjecao;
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

	Optional<InscricaoJpa> findByProcessoAndAluno(Long processo, String aluno);

	List<InscricaoJpa> findByAlunoOrderByInscritaEmDescIdentificadorDesc(String aluno);

	/** F03, RN013: as inscrições do aluno, buscadas pelo título do processo ou pela matéria. */
	@Query("""
			select new br.com.ajudanois.ajudanois.aplicacao.selecao.inscricao.InscricaoProjecao(
			       i.identificador, p.identificador, p.titulo, m.codigo, m.nome, i.inscritaEm, i.situacao)
			  from InscricaoJpa i
			  join ProcessoSeletivoJpa p on p.identificador = i.processo
			  join MateriaJpa m on m.identificador = p.materia
			 where i.aluno = :aluno
			   and (:termo is null
			        or lower(p.titulo) like :termo escape '\\'
			        or lower(m.nome) like :termo escape '\\'
			        or m.codigo like :termo escape '\\')
			""")
	Page<InscricaoProjecao> pesquisar(String aluno, @Nullable String termo, Pageable pageable);
}
