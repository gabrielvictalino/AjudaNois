package br.com.ajudanois.ajudanois.infraestrutura.sala.relatoriomonitoria;

import java.util.List;
import java.util.Optional;

import org.jspecify.annotations.Nullable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import br.com.ajudanois.ajudanois.aplicacao.sala.relatoriomonitoria.RelatorioMonitoriaProjecao;
import br.com.ajudanois.ajudanois.aplicacao.sala.relatoriomonitoria.SalaDoMonitor;
import br.com.ajudanois.ajudanois.dominio.sala.relatoriomonitoria.SituacaoRelatorio;

public interface IRelatorioMonitoriaRepositorioJpa extends JpaRepository<RelatorioMonitoriaJpa, Long> {
	boolean existsByMonitor(String monitor);

	/** RN001 e RN009: monitor de alguma sala ativa (nem arquivada nem excluída). */
	@Query("""
			select count(s) > 0
			  from SalaJpa s
			 where :monitor member of s.monitores
			   and s.arquivada = false
			   and s.excluidaEm is null
			""")
	boolean existeSalaAtivaComMonitor(String monitor);

	@Query("""
			select new br.com.ajudanois.ajudanois.aplicacao.sala.relatoriomonitoria.SalaDoMonitor(s.identificador, s.nome)
			  from SalaJpa s
			 where :monitor member of s.monitores
			   and s.arquivada = false
			   and s.excluidaEm is null
			 order by s.nome
			""")
	List<SalaDoMonitor> salasAtivasDoMonitor(String monitor);

	@Query("""
			select u.nome
			  from UsuarioJpa u
			 where u.email = :email
			""")
	Optional<String> nomeDoUsuario(String email);

	/**
	 * RN002 e RN006: o leitor vê os próprios relatórios e, depois do envio, os das salas em que
	 * leciona ou, se lê todas as salas, os de todas.
	 */
	@Query("""
			select new br.com.ajudanois.ajudanois.aplicacao.sala.relatoriomonitoria.RelatorioMonitoriaProjecao(
			       r.identificador, s.identificador, s.nome, r.monitor, u.nome, r.titulo, r.inicio, r.fim, r.situacao,
			       r.enviadoEm, r.excluidoEm)
			  from RelatorioMonitoriaJpa r
			  join r.sala s
			  left join UsuarioJpa u on u.email = r.monitor
			 where (:sala is null or s.identificador = :sala)
			   and (:monitor is null or lower(r.monitor) like :monitor escape '\\' or lower(u.nome) like :monitor escape '\\')
			   and (:situacao is null or r.situacao = :situacao)
			   and (r.monitor = :leitor
			        or (r.situacao <> :rascunho and (:todasAsSalas = true or :leitor member of s.professores)))
			""")
	Page<RelatorioMonitoriaProjecao> pesquisar(@Nullable Long sala, @Nullable String monitor,
			@Nullable SituacaoRelatorio situacao, String leitor, boolean todasAsSalas, SituacaoRelatorio rascunho,
			Pageable pageable);
}
