package br.com.ajudanois.ajudanois.infraestrutura.certificacao.certificado;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

import org.jspecify.annotations.Nullable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import br.com.ajudanois.ajudanois.aplicacao.certificacao.certificado.CertificadoProjecao;
import br.com.ajudanois.ajudanois.dominio.certificacao.certificado.SituacaoCertificado;
import br.com.ajudanois.ajudanois.dominio.selecao.inscricao.SituacaoInscricao;

public interface ICertificadoRepositorioJpa extends JpaRepository<CertificadoJpa, Long> {
	boolean existsByMonitorAndMateriaAndSemestre(String monitor, Long materia, String semestre);

	boolean existsByMonitorAndMateriaAndSemestreAndSituacaoIn(String monitor, Long materia, String semestre,
			Collection<SituacaoCertificado> situacoes);

	boolean existsByMonitor(String monitor);

	Optional<CertificadoJpa> findByCodigo(String codigo);

	long countByCodigoStartingWith(String prefixo);

	/** RN005: certificados disponíveis com horas. */
	@Query("""
			select count(c)
			  from CertificadoJpa c
			 where c.monitor = :monitor
			   and c.situacao = :disponivel
			   and c.horas > 0
			""")
	long contarComHoras(String monitor, SituacaoCertificado disponivel);

	@Query("""
			select coalesce(sum(c.horas), 0)
			  from CertificadoJpa c
			 where c.monitor = :monitor
			   and c.situacao = :disponivel
			""")
	long somarHoras(String monitor, SituacaoCertificado disponivel);

	/**
	 * RN006: aluno, matéria, sala e horas na inscrição (RN004) de cada alocação de aprovados em processos
	 * não cancelados do semestre (F02), da inscrição mais antiga para a mais nova.
	 */
	@Query("""
			select i.aluno, p.materia, s, i.horasMonitoria
			  from InscricaoJpa i
			  join i.salasAlocadas s, ProcessoSeletivoJpa p
			 where p.identificador = i.processo
			   and p.semestre = :semestre
			   and p.cancelado = false
			   and i.situacao = :aprovada
			 order by i.aluno, p.materia, i.inscritaEm, p.identificador
			""")
	List<Object[]> alocacoesDoSemestre(String semestre, SituacaoInscricao aprovada);

	/** RN013: monitor de alguma sala (F04) ou aprovado em algum processo seletivo (F02). */
	@Query("""
			select count(s) > 0
			  from SalaJpa s
			 where :aluno member of s.monitores
			""")
	boolean monitorDeSala(String aluno);

	@Query("""
			select count(i) > 0
			  from InscricaoJpa i
			 where i.aluno = :aluno
			   and i.situacao = :aprovada
			""")
	boolean aprovadoEmProcesso(String aluno, SituacaoInscricao aprovada);

	@Query("""
			select u.nome
			  from UsuarioJpa u
			 where u.email = :email
			""")
	Optional<String> nomeDoUsuario(String email);

	@Query("""
			select concat(m.codigo, ' · ', m.nome)
			  from MateriaJpa m
			 where m.identificador = :materia
			""")
	Optional<String> nomeDaMateria(Long materia);

	@Query("""
			select s.identificador, s.nome
			  from SalaJpa s
			 where s.identificador in :salas
			""")
	List<Object[]> nomesDasSalas(Collection<Long> salas);

	/**
	 * RN007 e RN013: quem vê todos, todos; os demais, os próprios e os das matérias que lecionam (F10).
	 */
	@Query("""
			select new br.com.ajudanois.ajudanois.aplicacao.certificacao.certificado.CertificadoProjecao(
			       c.identificador, c.codigo, c.monitor, u.nome, m.codigo, m.nome, c.semestre, c.situacao,
			       c.horas, c.emitidoEm, c.versao)
			  from CertificadoJpa c
			  join MateriaJpa m on m.identificador = c.materia
			  left join UsuarioJpa u on u.email = c.monitor
			 where (:situacao is null or c.situacao = :situacao)
			   and (:semestre is null or c.semestre = :semestre)
			   and (:monitor is null or lower(c.monitor) like :monitor escape '\\' or lower(u.nome) like :monitor escape '\\')
			   and (:todos = true or c.monitor = :leitor or :leitor member of m.professores)
			""")
	Page<CertificadoProjecao> pesquisar(@Nullable SituacaoCertificado situacao, @Nullable String semestre,
			@Nullable String monitor, String leitor, boolean todos, Pageable pageable);
}
